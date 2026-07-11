package com.fitspace.ar.ui.ar

import androidx.lifecycle.ViewModel
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import io.github.sceneview.ar.arcore.getUpdatedPlanes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Drives the AR scan screen. Tracks device support, session lifecycle, and
 * running counts of detected horizontal (floor) vs vertical (wall) planes.
 *
 * Plane counting uses identityHashCode as a stand-in for a stable per-plane
 * key. ARCore reuses the same Plane instance for the lifetime of a tracked
 * surface, so this is reliable within a single session — it just isn't a
 * "real" ID exposed by the API.
 */
class ArScanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ArUiState>(ArUiState.CheckingDeviceSupport)
    val uiState: StateFlow<ArUiState> = _uiState.asStateFlow()

    private val horizontalPlaneIds = mutableSetOf<Int>()
    private val verticalPlaneIds = mutableSetOf<Int>()

    fun setDeviceSupport(supported: Boolean) {
        _uiState.value = if (supported) {
            ArUiState.SessionReady(TrackingStatus.Initializing)
        } else {
            ArUiState.DeviceUnsupported
        }
    }

    fun onSessionCreated() {
        _uiState.value = ArUiState.SessionReady(TrackingStatus.SearchingForSurfaces)
    }

    fun onSessionFailed(exception: Exception) {
        _uiState.value = ArUiState.SessionError(
            exception.message ?: "AR session failed to start."
        )
    }

    fun onTrackingFailureChanged(reason: TrackingFailureReason?) {
        val current = _uiState.value as? ArUiState.SessionReady ?: return
        _uiState.value = ArUiState.SessionReady(
            if (reason == null) {
                currentTrackingStatus()
            } else {
                TrackingStatus.Limited(mapReason(reason))
            }
        )
    }

    fun onFrameUpdated(session: Session, frame: Frame) {
        val current = _uiState.value as? ArUiState.SessionReady ?: return
        if (current.tracking is TrackingStatus.Limited) return // let the failure banner stand

        var foundNewPlane = false
        frame.getUpdatedPlanes().forEach { plane ->
            val id = System.identityHashCode(plane)
            when (plane.type) {
                Plane.Type.HORIZONTAL_UPWARD_FACING,
                Plane.Type.HORIZONTAL_DOWNWARD_FACING -> if (horizontalPlaneIds.add(id)) foundNewPlane = true
                Plane.Type.VERTICAL -> if (verticalPlaneIds.add(id)) foundNewPlane = true
                else -> Unit
            }
        }

        val hasAnyPlanes = horizontalPlaneIds.isNotEmpty() || verticalPlaneIds.isNotEmpty()
        if (foundNewPlane || (hasAnyPlanes && current.tracking !is TrackingStatus.Tracking)) {
            _uiState.value = ArUiState.SessionReady(currentTrackingStatus())
        } else if (!hasAnyPlanes && current.tracking is TrackingStatus.Initializing) {
            _uiState.value = ArUiState.SessionReady(TrackingStatus.SearchingForSurfaces)
        }
    }

    private fun currentTrackingStatus(): TrackingStatus =
        if (horizontalPlaneIds.isEmpty() && verticalPlaneIds.isEmpty()) {
            TrackingStatus.SearchingForSurfaces
        } else {
            TrackingStatus.Tracking(horizontalPlaneIds.size, verticalPlaneIds.size)
        }

    private fun mapReason(reason: TrackingFailureReason): TrackingIssue = when (reason) {
        TrackingFailureReason.EXCESSIVE_MOTION -> TrackingIssue.EXCESSIVE_MOTION
        TrackingFailureReason.INSUFFICIENT_LIGHT -> TrackingIssue.INSUFFICIENT_LIGHT
        TrackingFailureReason.INSUFFICIENT_FEATURES -> TrackingIssue.INSUFFICIENT_FEATURES
        TrackingFailureReason.CAMERA_UNAVAILABLE -> TrackingIssue.CAMERA_UNAVAILABLE
        else -> TrackingIssue.BAD_STATE
    }
}