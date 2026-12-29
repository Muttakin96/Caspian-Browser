//! Asynchronous, profile-correlated HTTP transport primitives for Caspian-owned work.
//!
//! This crate deliberately has no cookie jar, credential store, disk cache, or
//! Android dependency. A caller may supply one URL-scoped Cookie header for a
//! single request; redirects are returned to the caller and never followed here.

use std::time::Duration;

use caspian_core::{CancellationToken, OperationRequest, OperationId, ProfileId};
use bytes::Bytes;
use reqwest::header::{ACCEPT_ENCODING, COOKIE, IF_RANGE, RANGE, HeaderName, HeaderValue};
use reqwest::redirect::Policy;
use reqwest::{Client, Response, Url};

const CONNECT_TIMEOUT: Duration = Duration::from_secs(15);
const RESPONSE_HEADER_TIMEOUT: Duration = Duration::from_secs(60);
const BODY_IDLE_TIMEOUT: Duration = Duration::from_secs(30);
const CANCELLATION_POLL_INTERVAL: Duration = Duration::from_millis(100);
const MAX_URL_BYTES: usize = 8 * 1024;
const MAX_HEADERS: usize = 64;
const MAX_HEADER_NAME_BYTES: usize = 256;
const MAX_HEADER_VALUE_BYTES: usize = 8 * 1024;
const MAX_RANGE_HEADER_BYTES: usize = 64;
const MAX_IF_RANGE_BYTES: usize = 1024;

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

#[derive(Clone, PartialEq, Eq)]
pub struct HttpRequestInput {
    pub url: String,
    pub method: HttpMethod,
    pub headers: Vec<HttpHeader>,
    pub cookie_header: Option<String>,
    pub range_header: Option<String>,
    pub if_range: Option<String>,
}

impl std::fmt::Debug for HttpRequestInput {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        formatter.debug_struct("HttpRequestInput")
            .field("url", &self.url)
            .field("method", &self.method)
            .field("headers", &self.headers)
            .field("cookie_header_present", &self.cookie_header.is_some())
            .field("range_header", &self.range_header)
            .field("if_range", &self.if_range)
            .finish()
    }
}

impl HttpRequestInput {
    pub fn get(url: impl Into<String>) -> Self {
        Self { url: url.into(), method: HttpMethod::Get, headers: Vec::new(), cookie_header: None, range_header: None, if_range: None }
    }

    pub fn head(url: impl Into<String>) -> Self {
        Self {
            url: url.into(),
            method: HttpMethod::Head,
            headers: Vec::new(),
            cookie_header: None,
            range_header: None,
            if_range: None,
        }
    }

    pub fn with_header(mut self, name: impl Into<String>, value: impl Into<String>) -> Self {
        self.headers.push(HttpHeader { name: name.into(), value: value.into() });
        self
    }

    pub fn with_cookie_header(mut self, value: impl Into<String>) -> Self {
        self.cookie_header = Some(value.into());
        self
    }

    pub fn with_range(
        mut self,
        range_header: impl Into<String>,
        if_range: Option<String>,
    ) -> Self {
        self.range_header = Some(range_header.into());
        self.if_range = if_range;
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
    Timeout,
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
            Self::Timeout => "HTTP operation timed out",
            Self::Transport => "HTTP transport failed",
        };
        formatter.write_str(message)
    }
}

impl std::error::Error for NetworkError {}

/// Reusable asynchronous HTTP client. It stores no cookies, credentials, or response cache.
/// The async runtime is supplied by the caller; this crate does not create or own one.
pub struct HttpTransport {
    client: Client,
}

impl HttpTransport {
    pub fn new() -> Result<Self, NetworkError> {
        let client = Client::builder()
            .connect_timeout(CONNECT_TIMEOUT)
            .redirect(Policy::none())
            .build()
            .map_err(|_| NetworkError::Transport)?;
        Ok(Self { client })
    }

    /// Executes one profile-correlated request. Cancellation is observed while waiting
    /// for response headers and while streaming the body, with a bounded polling interval.
    pub async fn execute(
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
        builder = builder.header(ACCEPT_ENCODING, "identity");
        if let Some(cookie_header) = request.input.cookie_header.as_deref() {
            builder = builder.header(COOKIE, validate_cookie_header(cookie_header)?);
        }
        if let Some(range_header) = request.input.range_header.as_deref() {
            builder = builder.header(RANGE, validate_range_header(range_header)?);
        }
        if let Some(if_range) = request.input.if_range.as_deref() {
            if request.input.range_header.is_none() {
                return Err(NetworkError::InvalidHeader);
            }
            builder = builder.header(IF_RANGE, validate_if_range(if_range)?);
        }

        let response = tokio::time::timeout(
            RESPONSE_HEADER_TIMEOUT,
            await_with_cancellation(builder.send(), request.cancellation.clone()),
        )
        .await
        .map_err(|_| NetworkError::Timeout)??;

        let final_url = response.url().as_str().to_owned();
        let status_code = response.status().as_u16();
        let headers = response.headers().iter()
            .filter(|(name, _)| is_exposed_response_header(name.as_str()))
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

async fn await_with_cancellation<F, T>(
    future: F,
    cancellation: CancellationToken,
) -> Result<T, NetworkError>
where
    F: std::future::Future<Output = Result<T, reqwest::Error>>,
{
    tokio::pin!(future);
    loop {
        if cancellation.is_cancelled() {
            return Err(NetworkError::Cancelled);
        }

        tokio::select! {
            result = &mut future => return result.map_err(|_| NetworkError::Transport),
            _ = tokio::time::sleep(CANCELLATION_POLL_INTERVAL) => {}
        }
    }
}

pub struct HttpResponse {
    pub profile_id: ProfileId,
    pub operation_id: OperationId,
    pub status_code: u16,
    pub final_url: String,
    /// Response metadata only; cookie and authentication challenge headers are omitted.
    pub headers: Vec<(String, String)>,
    pub body: CancellableBody,
}

/// Asynchronous response stream with cooperative cancellation and an inactivity timeout.
/// Consumers choose their own bounded read buffer and must not accumulate the full body.
pub struct CancellableBody {
    inner: Response,
    cancellation: CancellationToken,
}

impl CancellableBody {
    pub async fn next_chunk(&mut self) -> Result<Option<Bytes>, NetworkError> {
        let idle_deadline = tokio::time::Instant::now() + BODY_IDLE_TIMEOUT;
        loop {
            if self.cancellation.is_cancelled() {
                return Err(NetworkError::Cancelled);
            }

            tokio::select! {
                result = self.inner.chunk() => {
                    return result.map_err(|_| NetworkError::Transport);
                }
                _ = tokio::time::sleep_until(idle_deadline) => {
                    return Err(NetworkError::Timeout);
                }
                _ = tokio::time::sleep(CANCELLATION_POLL_INTERVAL) => {}
            }
        }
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
        "cookie" | "authorization" | "proxy-authorization" | "host" | "range" | "if-range"
            | "content-length" | "transfer-encoding" | "connection" | "upgrade"
    ) {
        return Err(NetworkError::InvalidHeader);
    }
    let value = HeaderValue::from_bytes(header.value.as_bytes())
        .map_err(|_| NetworkError::InvalidHeader)?;
    Ok((name, value))
}

fn is_exposed_response_header(name: &str) -> bool {
    matches!(
        name,
        "location" | "content-length" | "accept-ranges" | "content-range"
            | "etag" | "last-modified" | "content-type" | "content-encoding"
    )
}

fn validate_cookie_header(value: &str) -> Result<HeaderValue, NetworkError> {
    if value.is_empty() || value.len() > MAX_HEADER_VALUE_BYTES {
        return Err(NetworkError::HeaderLimitExceeded);
    }
    HeaderValue::from_bytes(value.as_bytes()).map_err(|_| NetworkError::InvalidHeader)
}

fn validate_range_header(value: &str) -> Result<HeaderValue, NetworkError> {
    if value.len() > MAX_RANGE_HEADER_BYTES {
        return Err(NetworkError::HeaderLimitExceeded);
    }
    let range = value.strip_prefix("bytes=").ok_or(NetworkError::InvalidHeader)?;
    let (start, end) = range.split_once('-').ok_or(NetworkError::InvalidHeader)?;
    let start = start.parse::<u64>().map_err(|_| NetworkError::InvalidHeader)?;
    if !end.is_empty() {
        let end = end.parse::<u64>().map_err(|_| NetworkError::InvalidHeader)?;
        if end < start {
            return Err(NetworkError::InvalidHeader);
        }
    }
    HeaderValue::from_bytes(value.as_bytes()).map_err(|_| NetworkError::InvalidHeader)
}

fn validate_if_range(value: &str) -> Result<HeaderValue, NetworkError> {
    if value.is_empty() || value.len() > MAX_IF_RANGE_BYTES {
        return Err(NetworkError::HeaderLimitExceeded);
    }
    HeaderValue::from_bytes(value.as_bytes()).map_err(|_| NetworkError::InvalidHeader)
}
