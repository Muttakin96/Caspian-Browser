//! Caspian's platform-independent native core.
//!
//! Android UI, Activities, Context objects, browser Views, and platform lifecycle
//! remain Kotlin-owned. This crate starts with shared identity, cancellation, and
//! error contracts; networking and transfer engines are added in later stages.

mod error;
mod identity;
mod operation;

pub use error::{CoreError, CoreResult};
pub use identity::{OperationId, ProfileId};
pub use operation::{
    CancellationToken, OperationEvent, OperationEventKind, OperationProgress, OperationRequest,
    OperationResult,
};

/// Version of the Kotlin-facing native API contract.
pub const NATIVE_API_VERSION: u32 = 2;

/// Stable core identifier used by the JNI compatibility handshake.
pub const CORE_NAME: &str = "caspian-core";
