use std::sync::{
    Arc,
    atomic::{AtomicBool, Ordering},
};

use crate::{CoreError, CoreResult, OperationId, ProfileId};

/// Cooperative cancellation shared by an operation and its worker tasks.
#[derive(Debug, Clone, Default)]
pub struct CancellationToken {
    cancelled: Arc<AtomicBool>,
}

impl CancellationToken {
    pub fn new() -> Self {
        Self::default()
    }

    /// Marks the operation as cancelled. Repeated calls are harmless.
    pub fn cancel(&self) {
        self.cancelled.store(true, Ordering::Release);
    }

    /// Returns whether cancellation has been requested.
    pub fn is_cancelled(&self) -> bool {
        self.cancelled.load(Ordering::Acquire)
    }
}

/// Input and ownership context for one profile-scoped native operation.
#[derive(Debug, Clone)]
pub struct OperationRequest<T> {
    pub profile_id: ProfileId,
    pub operation_id: OperationId,
    pub input: T,
    pub cancellation: CancellationToken,
}

impl<T> OperationRequest<T> {
    pub fn new(profile_id: ProfileId, operation_id: OperationId, input: T) -> Self {
        Self {
            profile_id,
            operation_id,
            input,
            cancellation: CancellationToken::new(),
        }
    }

    pub fn is_cancelled(&self) -> bool {
        self.cancellation.is_cancelled()
    }
}

/// Final result correlated to the profile and operation that produced it.
#[derive(Debug, Clone)]
pub struct OperationResult<T> {
    pub profile_id: ProfileId,
    pub operation_id: OperationId,
    pub result: CoreResult<T>,
}

/// A progress snapshot. total=None means the total is not known.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct OperationProgress {
    pub completed: u64,
    pub total: Option<u64>,
}

/// An operation update. Progress events are snapshots, not incremental deltas.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct OperationEvent {
    pub profile_id: ProfileId,
    pub operation_id: OperationId,
    pub kind: OperationEventKind,
}

/// Updates sent while an operation is running and its terminal notification.
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum OperationEventKind {
    Progress(OperationProgress),
    Completed,
    Failed(CoreError),
    Cancelled,
}
