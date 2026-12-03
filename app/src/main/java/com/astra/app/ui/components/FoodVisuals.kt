package com.astra.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File

/**
 * Phase 10: Displays product photo (Open Food Facts), attached recipe photo (localPhotoPath),
 * or a semantic category icon fallback so nothing in the diary or food picker looks blank.
 */
@Composable
fun FoodVisualThumbnail(
    name: String,
    category: String,
    imageUrl: String,
    localPhotoPath: String,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val model: Any? = when {
        localPhotoPath.isNotBlank() && File(localPhotoPath).exists() -> File(localPhotoPath)
        imageUrl.isNotBlank() -> imageUrl
        else -> null
    }

    if (model != null) {
        AsyncImage(
            model = model,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = categoryIconFor(name, category),
                    contentDescription = category,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

fun categoryIconFor(name: String, category: String): ImageVector {
    val text = "$name $category".lowercase()
    return when {
        text.contains("chai") || text.contains("coffee") -> Icons.Default.LocalCafe
        text.contains("beverage") || text.contains("buttermilk") || text.contains("chaas") || text.contains("malt") -> Icons.Default.LocalDrink
        text.contains("roti") || text.contains("chapati") || text.contains("paratha") || text.contains("bhakri") || text.contains("bread") || text.contains("dosa") -> Icons.Default.BakeryDining
        text.contains("dal") || text.contains("rice") || text.contains("khichdi") || text.contains("poha") || text.contains("upma") || text.contains("oats") || text.contains("idli") -> Icons.Default.RiceBowl
        text.contains("egg") -> Icons.Default.EggAlt
        text.contains("chicken") || text.contains("fish") || text.contains("protein") -> Icons.Default.SetMeal
        text.contains("whey") || text.contains("supplement") -> Icons.Default.FitnessCenter
        text.contains("sabzi") || text.contains("fruit") || text.contains("banana") || text.contains("apple") || text.contains("sprouts") || text.contains("salad") -> Icons.Default.Spa
        text.contains("thali") || text.contains("packaged") -> Icons.Default.LunchDining
        else -> Icons.Default.Restaurant
    }
}
