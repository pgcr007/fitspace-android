package com.fitspace.ar.ui.ar

import com.fitspace.ar.catalog.PlaceableFurniture
import io.github.sceneview.ar.node.AnchorNode

/**
 * A single furniture item placed in the AR scene.
 *
 * Holds the AnchorNode directly so it can be removed from the scene's childNodes
 * list and destroyed on delete. This lives in Composable-scoped state (inside
 * ArScanScreen), not the ViewModel — the AnchorNode/Engine are tied to the
 * Filament Engine created per-composition, which shouldn't be held across
 * ViewModel lifecycle (ViewModel can outlive the composition, e.g. across
 * configuration changes, while the Engine cannot).
 */
data class PlacedFurnitureItem(
    val id: String,
    val furniture: PlaceableFurniture,
    val anchorNode: AnchorNode
)