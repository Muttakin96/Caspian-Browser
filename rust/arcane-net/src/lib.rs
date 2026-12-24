//! Bounded, profile-correlated HTTP transport primitives for Arcane-owned work.
//!
//! This crate deliberately has no cookie jar, credential store, disk cache, or
//! Android dependency. Callers must not pass browser cookies or authorization
//! headers until a profile-scoped credential bridge has been explicitly designed.

use std::io::{self, Read};
use std::time::Duration;

use arcane_core::{CancellationToken, OperationRequest, ProfileId, OperationId};
use reqwest::blocking::{Client, Response};
use reqwest::header::{HeaderName, HeaderValue};
use reqwest::redirect::Policy;
use reqwest::Url;

const CONNECT_TIMEOUT: Duration = Duration::from_secs(15);
const READ_TIMEOUT: Duration = Duration::from_secs(30);
const MAX_REDIRECTS: usize = 10;
const MAX_URL_BYTES: usize = 8 * 1024;
const MAX_HEADERS: usize = 64;
const MAX_HEADER_NAME_BYTES: usize = 256;
const MAX_HEADER_VALUE_BYTES: usize = 8 * 1024;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum HttpMethod {
    Get,
    Head,
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct HttpHeader {
    pub name: String,
    pub value: String,
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct HttpRequestInput {
    pub url: String,
    pub method: HttpMethod,
    pub headers: Vec<HttpHeader>,
}

impl HttpRequestInput {
    pub fn get(url: impl Into<String>) -> Self {
        Self { url: url.into(), method: HttpMethod::Get, headers: Vec::new() }
    }

    pub fn head(url: impl Into<String>) -> Self {
        Self { url: url.into(), method: HttpMethod::Head, headers: Vec::new() }
    }

    pub fn with_header(mut self, name: impl Into<String>, value: impl Into<String>) -> Self {
        self.headers.push(HttpHeader { name: name.into(), value: value.into() });
        self
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum NetworkError {
    InvalidUrl,
    UnsupportedScheme,
    CredentialsInUrl,
    InvalidHeader,
    HeaderLimitExceeded,
    Cancelled,
    Transport,
}

impl std::fmt::Display for NetworkError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        let message = match self {
            Self::InvalidUrl => "invalid URL",
            Self::UnsupportedScheme => "only HTTP and HTTPS are supported",
            Self::CredentialsInUrl => "credentials in URLs are not supported",
            Self::InvalidHeader => "invalid or disallowed HTTP header",
            Self::HeaderLimitExceeded => "HTTP header limits exceeded",
            Self::Cancelled => "operation cancelled",
            Self::Transport => "HTTP transport failed",
        };
        formatter.write_str(message)
    }
}

impl std::error::Error for NetworkError {}

/// Reusable stateless HTTP client. It stores no cookies, credentials, or response cache.
pub struct HttpTransport {
    client: Client,
}

impl HttpTransport {
    pub fn new() -> Result<Self, NetworkError> {
        let client = Client::builder()
            .connect_timeout(CONNECT_TIMEOUT)
            .read_timeout(READ_TIMEOUT)
            .redirect(Policy::limited(MAX_REDIRECTS))
            .build()
            .map_err(|_| NetworkError::Transport)?;
        Ok(Self { client })
    }

    /// Executes one profile-correlated request. The response body checks cancellation
    /// before each blocking read; socket reads have a 30-second inactivity timeout.
    pub fn execute(
        &self,
        request: OperationRequest<HttpRequestInput>,
    ) -> Result<HttpResponse, NetworkError> {
        if request.is_cancelled() {
            return Err(NetworkError::Cancelled);
        }

        let url = validate_url(&request.input.url)?;
        let mut builder = match request.input.method {
            HttpMethod::Get => self.client.get(url),
            HttpMethod::Head => self.client.head(url),
        };

        validate_header_count(&request.input.headers)?;
        for header in &request.input.headers {
            let (name, value) = validate_header(header)?;
            builder = builder.header(name, value);
        }

        let response = builder.send().map_err(|error| {
            if request.is_cancelled() { NetworkError::Cancelled } else { let _ = error; NetworkError::Transport }
        })?;

        if request.is_cancelled() {
            return Err(NetworkError::Cancelled);
        }

        let final_url = response.url().as_str().to_owned();
        let status_code = response.status().as_u16();
        let headers = response.headers().iter()
            .filter(|(name, _)| !is_sensitive_response_header(name.as_str()))
            .filter_map(|(name, value)| {
                value.to_str().ok().map(|value| (name.as_str().to_owned(), value.to_owned()))
            })
            .collect();

        Ok(HttpResponse {
            profile_id: request.profile_id,
            operation_id: request.operation_id,
            status_code,
            final_url,
            headers,
            body: CancellableBody { inner: response, cancellation: request.cancellation },
        })
    }
}

pub struct HttpResponse {
    pub profile_id: ProfileId,
    pub operation_id: OperationId,
    pub status_code: u16,
    pub final_url: String,
    /// Response metadata only; cookie and authentication challenge headers are omitted.
    pub headers: Vec<(String, String)>,
    pub body: CancellableBody<Response>,
}

pub struct CancellableBody<R> {
    inner: R,
    cancellation: CancellationToken,
}

impl<R: Read> Read for CancellableBody<R> {
    fn read(&mut self, buffer: &mut [u8]) -> io::Result<usize> {
        if self.cancellation.is_cancelled() {
            return Err(io::Error::new(io::ErrorKind::Interrupted, "operation cancelled"));
        }
        self.inner.read(buffer)
    }
}

fn validate_url(value: &str) -> Result<Url, NetworkError> {
    if value.is_empty() || value.len() > MAX_URL_BYTES {
        return Err(NetworkError::InvalidUrl);
    }
    let url = Url::parse(value).map_err(|_| NetworkError::InvalidUrl)?;
    if !matches!(url.scheme(), "http" | "https") {
        return Err(NetworkError::UnsupportedScheme);
    }
    if url.host_str().is_none() {
        return Err(NetworkError::InvalidUrl);
    }
    if !url.username().is_empty() || url.password().is_some() {
        return Err(NetworkError::CredentialsInUrl);
    }
    Ok(url)
}

fn validate_header_count(headers: &[HttpHeader]) -> Result<(), NetworkError> {
    if headers.len() > MAX_HEADERS {
        return Err(NetworkError::HeaderLimitExceeded);
    }
    Ok(())
}

fn validate_header(header: &HttpHeader) -> Result<(HeaderName, HeaderValue), NetworkError> {
    if header.name.len() > MAX_HEADER_NAME_BYTES
        || header.value.len() > MAX_HEADER_VALUE_BYTES
    {
        return Err(NetworkError::HeaderLimitExceeded);
    }
    let name = HeaderName::from_bytes(header.name.as_bytes())
        .map_err(|_| NetworkError::InvalidHeader)?;
    if matches!(
        name.as_str(),
        "cookie" | "authorization" | "proxy-authorization" | "host"
            | "content-length" | "transfer-encoding" | "connection" | "upgrade"
    ) {
        return Err(NetworkError::InvalidHeader);
    }
    let value = HeaderValue::from_bytes(header.value.as_bytes())
        .map_err(|_| NetworkError::InvalidHeader)?;
    Ok((name, value))
}

fn is_sensitive_response_header(name: &str) -> bool {
    matches!(name, "set-cookie" | "www-authenticate" | "proxy-authenticate")
}
