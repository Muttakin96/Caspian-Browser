use std::collections::HashMap;
use std::panic::{AssertUnwindSafe, catch_unwind};
use std::sync::atomic::{AtomicI64, Ordering};
use std::sync::{Arc, Mutex, OnceLock};

use caspian_core::{CancellationToken, OperationId, OperationRequest, ProfileId};
use caspian_net::{CancellableBody, HttpMethod, HttpRequestInput, HttpTransport, NetworkError};
use jni::JNIEnv;
use jni::objects::{JClass, JString};
use jni::sys::{JNI_FALSE, JNI_TRUE, jboolean, jbyteArray, jint, jlong, jstring};
use tokio::runtime::{Builder, Runtime};

const RUNTIME_WORKERS: usize = 2;
const MAX_PROFILE_ID_UNITS: usize = 64;
const MAX_OPERATION_ID_UNITS: usize = 128;
const MAX_URL_UNITS: usize = 8 * 1024;
const MAX_COOKIE_UNITS: usize = 8 * 1024;
const MAX_RANGE_UNITS: usize = 256;
const MAX_IF_RANGE_UNITS: usize = 1024;
const MAX_HEADER_NAME_UNITS: usize = 64;

static RUNTIME: OnceLock<Result<Runtime, String>> = OnceLock::new();
static TRANSPORT: OnceLock<Result<HttpTransport, NetworkError>> = OnceLock::new();
static NEXT_HANDLE: AtomicI64 = AtomicI64::new(1);
static OPERATIONS: OnceLock<Mutex<HashMap<i64, Arc<ActiveHttpOperation>>>> = OnceLock::new();
static CANCELLATIONS: OnceLock<Mutex<HashMap<(ProfileId, OperationId), CancellationToken>>> =
    OnceLock::new();

struct ActiveHttpOperation {
    _profile_id: ProfileId,
    _operation_id: OperationId,
    cancellation: CancellationToken,
    status_code: u16,
    final_url: String,
    headers: Vec<(String, String)>,
    body: Mutex<CancellableBody>,
}

fn runtime() -> Result<&'static Runtime, String> {
    RUNTIME
        .get_or_init(|| {
            Builder::new_multi_thread()
                .worker_threads(RUNTIME_WORKERS)
                .max_blocking_threads(RUNTIME_WORKERS)
                .thread_name("CaspianNet")
                .enable_all()
                .build()
                .map_err(|error| error.to_string())
        })
        .as_ref()
        .map_err(Clone::clone)
}

fn transport() -> Result<&'static HttpTransport, NetworkError> {
    TRANSPORT
        .get_or_init(HttpTransport::new)
        .as_ref()
        .map_err(|error| *error)
}

fn operations() -> &'static Mutex<HashMap<i64, Arc<ActiveHttpOperation>>> {
    OPERATIONS.get_or_init(|| Mutex::new(HashMap::new()))
}

fn cancellations() -> &'static Mutex<HashMap<(ProfileId, OperationId), CancellationToken>> {
    CANCELLATIONS.get_or_init(|| Mutex::new(HashMap::new()))
}

fn remove_cancellation(profile_id: &ProfileId, operation_id: &OperationId) {
    if let Ok(mut registry) = cancellations().lock() {
        registry.remove(&(profile_id.clone(), operation_id.clone()));
    }
}

fn active_operation(handle: jlong) -> Result<Arc<ActiveHttpOperation>, String> {
    if handle <= 0 {
        return Err("invalid native operation handle".to_owned());
    }
    operations()
        .lock()
        .map_err(|_| "native operation registry unavailable".to_owned())?
        .get(&handle)
        .cloned()
        .ok_or_else(|| "native operation is no longer active".to_owned())
}

fn validate_string_length(length: usize, max_units: usize, label: &str) -> Result<(), String> {
    if length > max_units {
        Err(format!("{label} exceeds the maximum length"))
    } else {
        Ok(())
    }
}

fn java_string_limited(
    env: &mut JNIEnv<'_>,
    value: &JString<'_>,
    max_units: usize,
    label: &str,
) -> Result<String, String> {
    if value.is_null() {
        return Err(format!("{label} is required"));
    }
    let length = env
        .call_method(value, "length", "()I", &[])
        .and_then(|result| result.i())
        .map_err(|_| format!("invalid {label}"))? as usize;
    validate_string_length(length, max_units, label)?;
    env.get_string(value)
        .map(|value| value.into())
        .map_err(|_| format!("invalid {label}"))
}

fn java_string(env: &mut JNIEnv<'_>, value: &JString<'_>) -> Result<String, String> {
    java_string_limited(env, value, MAX_HEADER_NAME_UNITS, "header name")
}

fn optional_java_string(
    env: &mut JNIEnv<'_>,
    value: &JString<'_>,
) -> Result<Option<String>, String> {
    if value.is_null() {
        Ok(None)
    } else {
        java_string_limited(env, value, MAX_COOKIE_UNITS, "optional HTTP header").map(Some)
    }
}

fn open_http(
    env: &mut JNIEnv<'_>,
    profile_value: &JString<'_>,
    operation_value: &JString<'_>,
    url_value: &JString<'_>,
    cookie_value: &JString<'_>,
    range_value: &JString<'_>,
    if_range_value: &JString<'_>,
    method: jint,
) -> Result<jlong, String> {
    let profile_id = ProfileId::new(java_string_limited(
        env, profile_value, MAX_PROFILE_ID_UNITS, "profile ID",
    )?).map_err(|error| error.to_string())?;
    let operation_id = OperationId::new(java_string_limited(
        env, operation_value, MAX_OPERATION_ID_UNITS, "operation ID",
    )?).map_err(|error| error.to_string())?;
    let url = java_string_limited(env, url_value, MAX_URL_UNITS, "URL")?;
    let cookie_header = optional_java_string(env, cookie_value)?;
    let range_header = if range_value.is_null() {
        None
    } else {
        Some(java_string_limited(env, range_value, MAX_RANGE_UNITS, "Range header")?)
    };
    let if_range = if if_range_value.is_null() {
        None
    } else {
        Some(java_string_limited(env, if_range_value, MAX_IF_RANGE_UNITS, "If-Range header")?)
    };

    let method = match method {
        0 => HttpMethod::Get,
        1 => HttpMethod::Head,
        _ => return Err("unsupported HTTP method".to_owned()),
    };

    let mut input = match method {
        HttpMethod::Get => HttpRequestInput::get(url),
        HttpMethod::Head => HttpRequestInput::head(url),
    };
    if let Some(cookie_header) = cookie_header {
        input = input.with_cookie_header(cookie_header);
    }
    if let Some(range_header) = range_header {
        input = input.with_range(range_header, if_range);
    } else if if_range.is_some() {
        return Err("If-Range requires a Range request".to_owned());
    }
    let request = OperationRequest::new(profile_id.clone(), operation_id.clone(), input);
    let cancellation = request.cancellation.clone();
    {
        let mut registry = cancellations()
            .lock()
            .map_err(|_| "native cancellation registry unavailable".to_owned())?;
        let key = (profile_id.clone(), operation_id.clone());
        if registry.contains_key(&key) {
            return Err("operation identifier is already active for this profile".to_owned());
        }
        registry.insert(key, cancellation.clone());
    }

    let response = match runtime().and_then(|runtime| {
        let transport = transport().map_err(|error| error.to_string())?;
        Ok(runtime.block_on(transport.execute(request)))
    }) {
        Ok(Ok(response)) => response,
        Ok(Err(error)) => {
            remove_cancellation(&profile_id, &operation_id);
            return Err(error.to_string());
        }
        Err(error) => {
            remove_cancellation(&profile_id, &operation_id);
            return Err(error);
        }
    };

    let handle = NEXT_HANDLE.fetch_add(1, Ordering::Relaxed);
    if handle <= 0 {
        remove_cancellation(&profile_id, &operation_id);
        return Err("native operation handle space exhausted".to_owned());
    }

    let operation = Arc::new(ActiveHttpOperation {
        _profile_id: response.profile_id,
        _operation_id: response.operation_id,
        cancellation,
        status_code: response.status_code,
        final_url: response.final_url,
        headers: response.headers,
        body: Mutex::new(response.body),
    });

    let mut registry = match operations().lock() {
        Ok(registry) => registry,
        Err(_) => {
            remove_cancellation(&profile_id, &operation_id);
            return Err("native operation registry unavailable".to_owned());
        }
    };
    registry.insert(handle, operation);

    Ok(handle)
}

fn response_header(handle: jlong, name: &str) -> Result<Option<String>, String> {
    if !matches!(
        name.to_ascii_lowercase().as_str(),
        "location" | "content-length" | "accept-ranges" | "content-range"
            | "etag" | "last-modified" | "content-type" | "content-encoding"
    ) {
        return Err("unsupported response header".to_owned());
    }
    let operation = active_operation(handle)?;
    Ok(operation.headers.iter()
        .find(|(header, _)| header.eq_ignore_ascii_case(name))
        .map(|(_, value)| value.clone()))
}

fn read_http(handle: jlong) -> Result<Option<Vec<u8>>, String> {
    let operation = active_operation(handle)?;
    let mut body = operation
        .body
        .lock()
        .map_err(|_| "native response stream unavailable".to_owned())?;
    runtime()?
        .block_on(body.next_chunk())
        .map(|chunk| chunk.map(|bytes| bytes.to_vec()))
        .map_err(|error| error.to_string())
}

fn cancel_http(handle: jlong) -> Result<bool, String> {
    let operation = active_operation(handle)?;
    operation.cancellation.cancel();
    Ok(true)
}

fn cancel_http_by_identity(
    profile_value: &JString<'_>,
    operation_value: &JString<'_>,
    env: &mut JNIEnv<'_>,
) -> Result<bool, String> {
    let profile_id = ProfileId::new(java_string_limited(
        env, profile_value, MAX_PROFILE_ID_UNITS, "profile ID",
    )?).map_err(|error| error.to_string())?;
    let operation_id = OperationId::new(java_string_limited(
        env, operation_value, MAX_OPERATION_ID_UNITS, "operation ID",
    )?).map_err(|error| error.to_string())?;
    let registry = cancellations()
        .lock()
        .map_err(|_| "native cancellation registry unavailable".to_owned())?;
    if let Some(token) = registry.get(&(profile_id, operation_id)) {
        token.cancel();
        Ok(true)
    } else {
        Ok(false)
    }
}

fn close_http(handle: jlong) {
    if handle <= 0 {
        return;
    }
    if let Ok(mut registry) = operations().lock() {
        if let Some(operation) = registry.remove(&handle) {
            operation.cancellation.cancel();
            remove_cancellation(&operation._profile_id, &operation._operation_id);
        }
    }
}

fn throw_exception(env: &mut JNIEnv<'_>, class: &str, message: &str) {
    let _ = env.throw_new(class, message);
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeApiVersion(
    _env: JNIEnv<'_>,
    _class: JClass<'_>,
) -> jint {
    caspian_core::NATIVE_API_VERSION as jint
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeCoreName(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    match env.new_string(caspian_core::CORE_NAME) {
        Ok(value) => value.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpOpen(
    mut env: JNIEnv,
    _class: JClass,
    profile_id: JString,
    operation_id: JString,
    url: JString,
    cookie_header: JString,
    range_header: JString,
    if_range: JString,
    method: jint,
) -> jlong {
    let result = catch_unwind(AssertUnwindSafe(|| {
        open_http(&mut env, &profile_id, &operation_id, &url, &cookie_header, &range_header, &if_range, method)
    }));
    match result {
        Ok(Ok(handle)) => handle,
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            0
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP operation failed");
            0
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpStatus(
    mut env: JNIEnv,
    _class: JClass,
    handle: jlong,
) -> jint {
    match catch_unwind(AssertUnwindSafe(|| active_operation(handle))) {
        Ok(Ok(operation)) => operation.status_code as jint,
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            0
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP operation failed");
            0
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpFinalUrl(
    mut env: JNIEnv,
    _class: JClass,
    handle: jlong,
) -> jstring {
    match catch_unwind(AssertUnwindSafe(|| active_operation(handle))) {
        Ok(Ok(operation)) => match env.new_string(&operation.final_url) {
            Ok(value) => value.into_raw(),
            Err(_) => std::ptr::null_mut(),
        },
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            std::ptr::null_mut()
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP operation failed");
            std::ptr::null_mut()
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpHeader(
    mut env: JNIEnv,
    _class: JClass,
    handle: jlong,
    name: JString,
) -> jstring {
    let result = catch_unwind(AssertUnwindSafe(|| {
        let header_name = java_string(&mut env, &name)?;
        response_header(handle, &header_name)
    }));
    match result {
        Ok(Ok(Some(value))) => match env.new_string(value) {
            Ok(value) => value.into_raw(),
            Err(_) => std::ptr::null_mut(),
        },
        Ok(Ok(None)) => std::ptr::null_mut(),
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            std::ptr::null_mut()
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP metadata failed");
            std::ptr::null_mut()
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpRead(
    mut env: JNIEnv,
    _class: JClass,
    handle: jlong,
) -> jbyteArray {
    match catch_unwind(AssertUnwindSafe(|| read_http(handle))) {
        Ok(Ok(Some(bytes))) => match env.byte_array_from_slice(&bytes) {
            Ok(value) => value.into_raw(),
            Err(_) => std::ptr::null_mut(),
        },
        Ok(Ok(None)) => std::ptr::null_mut(),
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            std::ptr::null_mut()
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP stream failed");
            std::ptr::null_mut()
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpCancel(
    mut env: JNIEnv,
    _class: JClass,
    handle: jlong,
) -> jboolean {
    match catch_unwind(AssertUnwindSafe(|| cancel_http(handle))) {
        Ok(Ok(true)) => JNI_TRUE,
        Ok(Ok(false)) => JNI_FALSE,
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            JNI_FALSE
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP cancellation failed");
            JNI_FALSE
        }
    }
}


#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpCancelById(
    mut env: JNIEnv,
    _class: JClass,
    profile_id: JString,
    operation_id: JString,
) -> jboolean {
    let result = catch_unwind(AssertUnwindSafe(|| {
        cancel_http_by_identity(&profile_id, &operation_id, &mut env)
    }));
    match result {
        Ok(Ok(true)) => JNI_TRUE,
        Ok(Ok(false)) => JNI_FALSE,
        Ok(Err(error)) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", &error);
            JNI_FALSE
        }
        Err(_) => {
            throw_exception(&mut env, "java/lang/IllegalStateException", "native HTTP cancellation failed");
            JNI_FALSE
        }
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_revivelabs_caspianbrowser_nativecore_NativeCoreBridge_nativeHttpClose(
    _env: JNIEnv,
    _class: JClass,
    handle: jlong,
) {
    let _ = catch_unwind(AssertUnwindSafe(|| close_http(handle)));
}

#[cfg(test)]
mod tests {
    use super::validate_string_length;

    #[test]
    fn accepts_string_at_limit() {
        assert!(validate_string_length(64, 64, "profile ID").is_ok());
    }

    #[test]
    fn rejects_string_over_limit() {
        assert!(validate_string_length(65, 64, "profile ID").is_err());
    }
}
