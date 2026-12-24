use std::fmt::{Display, Formatter};

/// Stable categories for failures crossing the native-core boundary.
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum CoreError {
    InvalidProfileId,
    InvalidOperationId,
    InvalidInput,
    Cancelled,
}

pub type CoreResult<T> = Result<T, CoreError>;

impl Display for CoreError {
    fn fmt(&self, formatter: &mut Formatter<'_>) -> std::fmt::Result {
        let message = match self {
            Self::InvalidProfileId => "invalid profile identifier",
            Self::InvalidOperationId => "invalid operation identifier",
            Self::InvalidInput => "invalid input",
            Self::Cancelled => "operation cancelled",
        };
        formatter.write_str(message)
    }
}

impl std::error::Error for CoreError {}
