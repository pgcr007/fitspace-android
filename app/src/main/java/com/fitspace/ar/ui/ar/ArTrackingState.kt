package com.fitspace.ar.ui.ar

/** Overall screen state for the AR scan flow. */
sealed interface ArUiState {
    object CheckingDeviceSupport : ArUiState
    object DeviceUnsupported : ArUiState
    data class SessionReady(val tracking: TrackingStatus) : ArUiState
    data class SessionError(val message: String) : ArUiState
}

/** Fine-grained tracking status once an AR session exists. */
sealed interface TrackingStatus {
    object Initializing : TrackingStatus
    object SearchingForSurfaces : TrackingStatus
    data class Limited(val issue: TrackingIssue) : TrackingStatus
    data class Tracking(val floorsFound: Int, val wallsFound: Int) : TrackingStatus
}

enum class TrackingIssue {
    EXCESSIVE_MOTION,
    INSUFFICIENT_LIGHT,
    INSUFFICIENT_FEATURES,
    CAMERA_UNAVAILABLE,
    BAD_STATE
}