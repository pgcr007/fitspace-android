package com.fitspace.ar.catalog

/**
 * Local placeholder catalog for Phase 4 AR placement — mirrors seed/seedCatalog.js
 * exactly (name, dimensions, modelUrl, thumbnail).
 *
 * This is intentionally NOT fetched from the backend yet. Per the project roadmap,
 * Phase 6 (Catalog Browse & UI/UX Polish) is where real network-backed catalog
 * browsing gets built. Keeping Phase 4 local keeps AR placement/gesture work fully
 * decoupled from network and auth state while that gets validated.
 *
 * Dimensions are stored in METERS (converted from seedCatalog.js's cm values) since
 * ARCore/Filament work in meters. No additional scaling is applied at placement time
 * — the placeholder .glb models were generated directly at these real-world sizes
 * (see Phase 3 handoff), so ModelNode uses default scale (1.0), not scaleToUnits.
 */
data class PlaceableFurniture(
    val id: String,
    val name: String,
    val category: String,
    val widthM: Float,
    val depthM: Float,
    val heightM: Float,
    val modelFile: String,
    val thumbnailFile: String
)

object FurnitureCatalog {
    val items: List<PlaceableFurniture> = listOf(
        PlaceableFurniture("sofa_3seater", "3-Seater Sofa", "Sofas", 2.00f, 0.90f, 0.85f, "sofa_3seater.glb", "thumb_sofa_3seater.png"),
        PlaceableFurniture("loveseat", "Compact Loveseat", "Sofas", 1.40f, 0.85f, 0.80f, "loveseat.glb", "thumb_loveseat.png"),
        PlaceableFurniture("dining_chair", "Dining Chair", "Chairs", 0.45f, 0.50f, 0.90f, "dining_chair.glb", "thumb_dining_chair.png"),
        PlaceableFurniture("coffee_table", "Coffee Table", "Tables", 1.10f, 0.60f, 0.45f, "coffee_table.glb", "thumb_coffee_table.png"),
        PlaceableFurniture("dining_table", "6-Seater Dining Table", "Tables", 1.80f, 0.90f, 0.75f, "dining_table.glb", "thumb_dining_table.png"),
        PlaceableFurniture("queen_bed", "Queen Bed Frame", "Beds", 1.60f, 2.00f, 0.40f, "queen_bed.glb", "thumb_queen_bed.png"),
        PlaceableFurniture("bookshelf", "Bookshelf", "Storage", 0.80f, 0.30f, 1.80f, "bookshelf.glb", "thumb_bookshelf.png"),
        PlaceableFurniture("wardrobe", "Wardrobe", "Storage", 1.20f, 0.60f, 2.00f, "wardrobe.glb", "thumb_wardrobe.png")
    )

    val byCategory: Map<String, List<PlaceableFurniture>> = items.groupBy { it.category }
}