package com.fitspace.ar.ui.screens

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitspace.ar.catalog.PlaceableFurniture
import com.fitspace.ar.ui.ar.ArScanViewModel
import com.fitspace.ar.ui.ar.ArUiState
import com.fitspace.ar.ui.ar.FurniturePickerSheet
import com.fitspace.ar.ui.ar.PlacedFurnitureItem
import com.fitspace.ar.ui.ar.TrackingGuidanceOverlay
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Frame
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.isValid
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.ar.rememberARCameraStream
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import java.util.UUID

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ArScanScreen(
    onBack: () -> Unit,
    viewModel: ArScanViewModel = viewModel()
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val uiState by viewModel.uiState.collectAsState()

    // Once camera permission is granted, check ARCore device support before
    // starting a session. checkAvailability() also triggers ARCore install/
    // update prompts on first run if needed.
    LaunchedEffect(cameraPermissionState.status) {
        if (cameraPermissionState.status.isGranted) {
            val availability = ArCoreApk.getInstance().checkAvailability(context)
            viewModel.setDeviceSupport(availability.isSupported)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            !cameraPermissionState.status.isGranted ->
                CameraPermissionGate(cameraPermissionState)

            uiState is ArUiState.CheckingDeviceSupport ->
                CenteredMessage {
                    CircularProgressIndicator()
                    Text("Checking ARCore support…", modifier = Modifier.padding(top = 12.dp))
                }

            uiState is ArUiState.DeviceUnsupported ->
                CenteredMessage {
                    Text(
                        "This device doesn't support ARCore, so room scanning isn't available.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Go Back")
                    }
                }

            uiState is ArUiState.SessionError -> {
                val message = (uiState as ArUiState.SessionError).message
                CenteredMessage {
                    Text("AR session error: $message", style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Go Back")
                    }
                }
            }

            uiState is ArUiState.SessionReady -> {
                ArSceneContent(viewModel = viewModel)
                TrackingGuidanceOverlay(
                    tracking = (uiState as ArUiState.SessionReady).tracking,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArSceneContent(viewModel: ArScanViewModel) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)

    // Phase 4 placement/gesture state. Kept here (not the ViewModel) since it
    // holds Engine-scoped AR objects (AnchorNode/Node) that must not outlive
    // this composition — see PlacedFurnitureItem.kt for why.
    val childNodes = rememberNodes()
    val placedItems = remember { mutableStateListOf<PlacedFurnitureItem>() }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var pendingAnchor by remember { mutableStateOf<Anchor?>(null) }
    var latestFrame by remember { mutableStateOf<Frame?>(null) }

    fun findPlacedItem(tappedNode: Node?): PlacedFurnitureItem? {
        var current = tappedNode
        while (current != null) {
            placedItems.firstOrNull { it.anchorNode === current }?.let { return it }
            current = current.parent
        }
        return null
    }

    ARScene(
        modifier = Modifier.fillMaxSize(),
        engine = engine,
        modelLoader = modelLoader,
        cameraStream = rememberARCameraStream(materialLoader),
        planeRenderer = true,
        childNodes = childNodes,
        sessionConfiguration = { session, config ->
            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
            config.depthMode = if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                Config.DepthMode.AUTOMATIC
            } else {
                Config.DepthMode.DISABLED
            }
            config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            config.focusMode = Config.FocusMode.AUTO
        },
        onSessionCreated = { viewModel.onSessionCreated() },
        onSessionFailed = { exception -> viewModel.onSessionFailed(exception) },
        onTrackingFailureChanged = { reason -> viewModel.onTrackingFailureChanged(reason) },
        onSessionUpdated = { session, frame ->
            latestFrame = frame
            viewModel.onFrameUpdated(session, frame)
        },
        onGestureListener = rememberOnGestureListener(
            // Tap: select a placed item (to reveal the delete button), or
            // deselect if the tap didn't hit one.
            onSingleTapConfirmed = { _, node ->
                selectedItemId = findPlacedItem(node)?.id
            },
            // Long-press on empty space (no existing node under the finger):
            // hit-test against the frame, and if it's a valid plane hit,
            // create an anchor and open the furniture picker at that spot.
            onLongPress = { motionEvent, node ->
                if (node == null) {
                    val hitResults = latestFrame?.hitTest(motionEvent.x, motionEvent.y)
                    val anchor = hitResults
                        ?.firstOrNull { it.isValid(depthPoint = false, point = false) }
                        ?.createAnchorOrNull()
                    if (anchor != null) {
                        pendingAnchor = anchor
                    }
                }
            }
        )
    )

    // Furniture picker — shown after a successful long-press placement hit.
    pendingAnchor?.let { anchor ->
        FurniturePickerSheet(
            onItemChosen = { furniture ->
                val anchorNode = AnchorNode(engine = engine, anchor = anchor).apply {
                    isPositionEditable = true
                    isRotationEditable = true
                    isScaleEditable = false // locked — models are already true-to-scale
                }
                val modelInstance = modelLoader.createModelInstance(furniture.modelFile)
                if (modelInstance != null) {
                    anchorNode.addChildNode(ModelNode(modelInstance = modelInstance))
                    childNodes += anchorNode
                    placedItems.add(
                        PlacedFurnitureItem(
                            id = UUID.randomUUID().toString(),
                            furniture = furniture,
                            anchorNode = anchorNode
                        )
                    )
                } else {
                    anchor.detach() // model failed to load — don't leave a dangling anchor
                }
                pendingAnchor = null
            },
            onDismiss = {
                anchor.detach() // user backed out — release the anchor, nothing was placed
                pendingAnchor = null
            }
        )
    }

    // Hint text, shown until the first item is placed.
    if (placedItems.isEmpty() && pendingAnchor == null) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp),
        ) {}
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                "Long-press anywhere on a detected surface to place furniture",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
            )
        }
    }

    // Delete button for the currently selected item.
    selectedItemId?.let { id ->
        val item = placedItems.firstOrNull { it.id == id }
        if (item != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                FloatingActionButton(
                    onClick = {
                        childNodes -= item.anchorNode
                        item.anchorNode.destroy()
                        placedItems.remove(item)
                        selectedItemId = null
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete ${item.furniture.name}")
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun CameraPermissionGate(state: PermissionState) {
    CenteredMessage {
        val text = if (state.status.shouldShowRationale) {
            "FitSpace needs camera access to scan your room and place furniture in AR."
        } else {
            "Camera permission is required for the AR room scanner."
        }
        Text(text, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { state.launchPermissionRequest() }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Grant Camera Permission")
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}