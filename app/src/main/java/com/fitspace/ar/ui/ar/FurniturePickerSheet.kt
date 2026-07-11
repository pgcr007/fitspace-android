package com.fitspace.ar.ui.ar

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fitspace.ar.catalog.FurnitureCatalog
import com.fitspace.ar.catalog.PlaceableFurniture

/**
 * Bottom sheet shown after a long-press on a detected plane. Lets the user pick
 * which furniture item to place at that spot. Local catalog for now (see
 * FurnitureCatalog.kt) — swaps to a real network-backed catalog in Phase 6.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FurniturePickerSheet(
    onItemChosen: (PlaceableFurniture) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Text(
            "Place furniture here",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            FurnitureCatalog.byCategory.forEach { (category, items) ->
                item {
                    Text(
                        category,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
                    )
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                        items(items) { furniture ->
                            FurnitureCard(furniture = furniture, onClick = { onItemChosen(furniture) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FurnitureCard(furniture: PlaceableFurniture, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(4.dp)
            .size(width = 120.dp, height = 150.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Top
        ) {
            AssetThumbnail(fileName = furniture.thumbnailFile, modifier = Modifier.size(90.dp))
            Text(
                furniture.name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun AssetThumbnail(fileName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmapState = produceState<android.graphics.Bitmap?>(initialValue = null, fileName) {
        value = try {
            context.assets.open(fileName).use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }
    val bitmap = bitmapState.value
    if (bitmap != null) {
        Image(bitmap = bitmap.asImageBitmap(), contentDescription = fileName, modifier = modifier)
    } else {
        Column(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
        ) { /* placeholder while loading / on failure */ }
    }
}