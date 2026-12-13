package com.astra.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.SavedMealEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.model.AuthoredRecipeDraft
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.model.DiscoverRecipeItem
import com.astra.app.data.model.FoodPickerTab
import com.astra.app.data.model.MealType
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.RecipeDiscoveryCatalog
import com.astra.app.data.model.RecipeIngredientDraft
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.data.model.SavedMealLineDraft
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.theme.AstraTheme
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * N02-N05 Full 4-Tab Meal Food Picker Sheet:
 * - All (N02): Voice Log, Scan a Barcode, Offline + Online search with retry, verified badges, + quick add & detail sheet
 * - My Meals (N03): Create a Meal, Copy Previous Meal, saved meal templates & log
 * - My Recipes (N04): Create a Recipe (ingredients + yield), Discover Recipes, Save-only or Log
 * - My Foods (N05): Create a Food (full micronutrients), Quick Add, custom food list
 */
private enum class FoodLibraryCategory(val label: String) {
    ALL("All"),
    HIGH_PROTEIN("High Protein"),
    PRE_POST("Pre/Post Workout"),
    SNACKS("Snacks"),
    STAPLES("Staples")
}

private fun matchesLibraryCategory(item: FoodItemEntity, category: FoodLibraryCategory): Boolean {
    if (category == FoodLibraryCategory.ALL) return true
    val text = "${item.name} ${item.category}".lowercase()
    return when (category) {
        FoodLibraryCategory.ALL -> true
        FoodLibraryCategory.HIGH_PROTEIN ->
            item.proteinG >= 12.0 || (item.calories > 0 && (item.proteinG * 4.0) / item.calories >= 0.25)
        FoodLibraryCategory.PRE_POST ->
            listOf("whey", "shake", "oat", "banana", "rice", "pre", "post", "creatine", "electrolyte", "energy")
                .any { text.contains(it) }
        FoodLibraryCategory.SNACKS ->
            listOf("snack", "nut", "almond", "fruit", "yogurt", "curd", "bar", "makhana", "chana", "peanut", "berries")
                .any { text.contains(it) }
        FoodLibraryCategory.STAPLES ->
            item.isIndianFood || listOf("rice", "roti", "chapati", "dal", "egg", "chicken", "paneer", "milk", "bread", "curd")
                .any { text.contains(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealFoodPickerSheet(
    targetEpochDay: Long,
    initialMealType: MealType,
    initialTab: FoodPickerTab = FoodPickerTab.ALL,
    foodCatalog: List<FoodItemEntity>,
    onlineFoodResults: List<FoodItemEntity>,
    searchingOnlineFoods: Boolean,
    onlineSearchError: String?,
    allFoodLogs: List<FoodLogEntity>,
    savedMeals: List<SavedMealWithItems>,
    authoredRecipes: List<AuthoredRecipeWithIngredients>,
    onSearchOnlineFoods: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onLogFoodItem: (FoodItemEntity, MealType, Double, Long) -> Unit,
    onLogQuickMacroFood: (String, MealType, Int, Double, Double, Double, Long) -> Unit,
    onCopyMeal: (Long, MealType, Long, MealType) -> Unit,
    onSaveSavedMeal: (SavedMealDraft) -> Unit,
    onLogSavedMeal: (SavedMealWithItems, MealType, Long, Double) -> Unit,
    onDeleteSavedMeal: (SavedMealEntity) -> Unit,
    onSaveAuthoredRecipe: (AuthoredRecipeDraft, MealType?, Long) -> Unit,
    onDeleteAuthoredRecipe: (AuthoredRecipeWithIngredients) -> Unit,
    onSaveCustomFood: (CustomFoodDraft, MealType?, Long) -> Unit,
    onDeleteCustomFood: (FoodItemEntity) -> Unit,
    onOpenVoiceLog: (Long, MealType) -> Unit,
    onOpenBarcodeScan: (Long, MealType) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMeal by remember(initialMealType) { mutableStateOf(initialMealType) }
    var showMealDropdown by remember { mutableStateOf(false) }
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FoodLibraryCategory.ALL) }

    var portionFoodItem by remember { mutableStateOf<FoodItemEntity?>(null) }
    var editingSavedMealDraft by remember { mutableStateOf<SavedMealDraft?>(null) }
    var showCopyPreviousDialog by remember { mutableStateOf(false) }
    var editingRecipeDraft by remember { mutableStateOf<AuthoredRecipeDraft?>(null) }
    var showDiscoverRecipes by remember { mutableStateOf(false) }
    var editingCustomFoodDraft by remember { mutableStateOf<CustomFoodDraft?>(null) }
    var showQuickAddDialog by remember { mutableStateOf(false) }

    val dateLabel = remember(targetEpochDay) {
        LocalDate.ofEpochDay(targetEpochDay).format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }
    val hasPriorMeals = remember(allFoodLogs, targetEpochDay, selectedMeal) {
        allFoodLogs.any { !(it.dateEpochDay == targetEpochDay && it.mealType == selectedMeal) }
    }

    ElectricBottomSheet(
        onDismissRequest = {
            onClearOnlineSearch()
            onDismiss()
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Back, Meal dropdown, Date chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        onClearOnlineSearch()
                        onDismiss()
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }

                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showMealDropdown = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedMeal.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Select meal",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showMealDropdown,
                        onDismissRequest = { showMealDropdown = false }
                    ) {
                        MealType.entries.forEach { meal ->
                            DropdownMenuItem(
                                text = { Text(meal.label) },
                                onClick = {
                                    selectedMeal = meal
                                    showMealDropdown = false
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Rounded search field
            ElectricTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = {
                    Text(
                        when (activeTab) {
                            FoodPickerTab.ALL -> "Search for a food"
                            FoodPickerTab.MY_MEALS -> "Search for a meal"
                            FoodPickerTab.MY_RECIPES -> "Search for a recipe"
                            FoodPickerTab.MY_FOODS -> "Search custom foods"
                        }
                    )
                },
                trailingIcon = if (activeTab == FoodPickerTab.ALL && query.trim().length >= 2) {
                    {
                        TextButton(onClick = { onSearchOnlineFoods(query) }) {
                            Text("Online")
                        }
                    }
                } else null,
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 4 Tabs with distinct underlines (Blue / Teal / Purple / Rose matching N02-N05)
            Row(modifier = Modifier.fillMaxWidth()) {
                FoodPickerTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val accent = when (tab) {
                        FoodPickerTab.ALL -> MaterialTheme.colorScheme.primary
                        FoodPickerTab.MY_MEALS -> Color(0xFF14B8A6)
                        FoodPickerTab.MY_RECIPES -> Color(0xFFA855F7)
                        FoodPickerTab.MY_FOODS -> Color(0xFFEC4899)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = tab }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (selected) accent else AstraTheme.colors.divider)
                        )
                    }
                }
            }

            // Tab body
            when (activeTab) {
                FoodPickerTab.ALL -> {
                    val allFiltered = remember(foodCatalog, onlineFoodResults, query, selectedCategory) {
                        val local = foodCatalog.filter { item ->
                            val matchesQuery = query.isBlank() ||
                                item.name.contains(query, ignoreCase = true) ||
                                item.category.contains(query, ignoreCase = true)
                            matchesQuery && matchesLibraryCategory(item, selectedCategory)
                        }
                        if (onlineFoodResults.isNotEmpty()) {
                            (onlineFoodResults + local).distinctBy { "${it.name.lowercase()}_${it.servingLabel}" }
                        } else {
                            local
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FoodLibraryCategory.entries) { cat ->
                            ElectricChip(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShelfActionCard(
                            icon = Icons.Default.Mic,
                            label = "Voice Log",
                            accent = MaterialTheme.colorScheme.primary,
                            badge = "AI",
                            onClick = { onOpenVoiceLog(targetEpochDay, selectedMeal) },
                            modifier = Modifier.weight(1f)
                        )
                        ShelfActionCard(
                            icon = Icons.Default.QrCodeScanner,
                            label = "Scan a Barcode",
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { onOpenBarcodeScan(targetEpochDay, selectedMeal) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (searchingOnlineFoods) {
                        OnlineFoodSearchSkeleton()
                    }

                    if (onlineSearchError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = onlineSearchError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onSearchOnlineFoods(query) }) {
                                        Text("Retry")
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    OutlinedButton(
                                        onClick = {
                                            editingCustomFoodDraft = CustomFoodDraft(name = query.trim())
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Create Custom Food")
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = if (query.isBlank()) "Suggestions" else "Results (${allFiltered.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (allFiltered.isEmpty() && !searchingOnlineFoods) {
                            item("all_empty_custom_fallback") {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (query.isBlank()) {
                                                "No saved foods yet"
                                            } else {
                                                "No local match for \"${query.trim()}\""
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Tap Online above to search USDA & Open Food Facts, or create a custom food offline.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    editingCustomFoodDraft = CustomFoodDraft(name = query.trim())
                                                },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Create Custom Food")
                                            }
                                            OutlinedButton(
                                                onClick = { showQuickAddDialog = true },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text("Quick Add")
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(allFiltered, key = { "all_${it.id}_${it.name}" }) { item ->
                                FoodSuggestionRow(
                                    item = item,
                                    onRowClick = { portionFoodItem = item },
                                    onQuickPlus = { onLogFoodItem(item, selectedMeal, 1.0, targetEpochDay) }
                                )
                            }
                        }
                    }
                }

                FoodPickerTab.MY_MEALS -> {
                    val teal = Color(0xFF14B8A6)
                    val filteredMeals = remember(savedMeals, query) {
                        savedMeals.filter {
                            query.isBlank() || it.meal.name.contains(query, ignoreCase = true) ||
                                it.items.any { line -> line.foodName.contains(query, ignoreCase = true) }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShelfActionCard(
                            icon = Icons.Default.Restaurant,
                            label = "Create a Meal",
                            accent = teal,
                            onClick = { editingSavedMealDraft = SavedMealDraft() },
                            modifier = Modifier.weight(1f)
                        )
                        ShelfActionCard(
                            icon = Icons.Default.CalendarToday,
                            label = if (hasPriorMeals) "Copy Previous Meal" else "No Prior Meal",
                            accent = if (hasPriorMeals) teal else MaterialTheme.colorScheme.onSurfaceVariant,
                            enabled = hasPriorMeals,
                            onClick = { showCopyPreviousDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (filteredMeals.isEmpty()) {
                        PickerEmptyState(
                            icon = Icons.Default.LocalDining,
                            accent = teal,
                            title = "Log Your Go-To Meals Faster.",
                            subtitle = "Create and save your favorite meal combinations to log cleanly into any day or meal."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp, max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredMeals, key = { "meal_${it.meal.id}" }) { saved ->
                                val totalKcal = saved.items.sumOf { (it.baseCalories * it.servings).roundToInt() }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(saved.meal.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = "$totalKcal kcal · ${saved.items.joinToString { "${it.servings}x ${it.foodName}" }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(onClick = { editingSavedMealDraft = NutritionCalculations.fromSavedMealToDraft(saved) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit meal", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteSavedMeal(saved.meal) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete meal", modifier = Modifier.size(18.dp))
                                        }
                                        Button(
                                            onClick = { onLogSavedMeal(saved, selectedMeal, targetEpochDay, 1.0) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Log")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FoodPickerTab.MY_RECIPES -> {
                    val purple = Color(0xFFA855F7)
                    val filteredRecipes = remember(authoredRecipes, query) {
                        authoredRecipes.filter {
                            query.isBlank() || it.recipe.name.contains(query, ignoreCase = true) ||
                                it.recipe.notes.contains(query, ignoreCase = true)
                        }
                    }
                    val catalogById = remember(foodCatalog) { foodCatalog.associateBy { it.id } }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShelfActionCard(
                            icon = Icons.Default.MenuBook,
                            label = "Create a Recipe",
                            accent = purple,
                            onClick = { editingRecipeDraft = AuthoredRecipeDraft() },
                            modifier = Modifier.weight(1f)
                        )
                        ShelfActionCard(
                            icon = Icons.Default.AutoAwesome,
                            label = "Discover Recipes",
                            accent = purple,
                            onClick = { showDiscoverRecipes = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (filteredRecipes.isEmpty()) {
                        PickerEmptyState(
                            icon = Icons.Default.MenuBook,
                            accent = purple,
                            title = "Mom's Meatloaf Isn't In The Database (Yet).",
                            subtitle = "Build recipes from ingredients & yield servings, or browse Discover Recipes."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp, max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredRecipes, key = { "rec_${it.recipe.id}" }) { authored ->
                                val linkedFood = authored.recipe.catalogFoodId?.let { catalogById[it] }
                                val kcal = linkedFood?.calories ?: 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(authored.recipe.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                            val ingDesc = if (authored.ingredients.isNotEmpty()) {
                                                "${authored.ingredients.size} ingredients · Yields ${authored.recipe.yieldServings}"
                                            } else {
                                                "Yields ${authored.recipe.yieldServings} · ${authored.recipe.servingLabel}"
                                            }
                                            Text(
                                                text = "$kcal kcal/serving · $ingDesc",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingRecipeDraft = NutritionCalculations.fromAuthoredRecipeToDraft(authored, linkedFood)
                                            }
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit recipe", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteAuthoredRecipe(authored) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete recipe", modifier = Modifier.size(18.dp))
                                        }
                                        if (linkedFood != null) {
                                            IconButton(
                                                onClick = { onLogFoodItem(linkedFood, selectedMeal, 1.0, targetEpochDay) }
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Log recipe", tint = purple)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FoodPickerTab.MY_FOODS -> {
                    val rose = Color(0xFFEC4899)
                    val customFoods = remember(foodCatalog, query) {
                        foodCatalog.filter { item ->
                            item.isCustomFood &&
                                (query.isBlank() || item.name.contains(query, ignoreCase = true) ||
                                    item.category.contains(query, ignoreCase = true))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShelfActionCard(
                            icon = Icons.Default.LocalDining,
                            label = "Create a Food",
                            accent = rose,
                            onClick = { editingCustomFoodDraft = CustomFoodDraft() },
                            modifier = Modifier.weight(1f)
                        )
                        ShelfActionCard(
                            icon = Icons.Default.FlashOn,
                            label = "Quick add",
                            accent = rose,
                            onClick = { showQuickAddDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (customFoods.isEmpty()) {
                        PickerEmptyState(
                            icon = Icons.Default.LocalDining,
                            accent = rose,
                            title = "When 14 Million Foods Isn't Enough.",
                            subtitle = "Save your personal foods once, search & reuse them later, or Quick Add macros."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp, max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(customFoods, key = { "cf_${it.id}" }) { food ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { portionFoodItem = food }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(food.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = "${food.calories} kcal · ${food.servingLabel} · P ${food.proteinG}g · C ${food.carbsG}g · F ${food.fatG}g",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingCustomFoodDraft = CustomFoodDraft(
                                                    editingFoodId = food.id,
                                                    name = food.name,
                                                    category = food.category,
                                                    servingLabel = food.servingLabel,
                                                    servingGrams = food.servingGrams,
                                                    calories = food.calories,
                                                    proteinG = food.proteinG,
                                                    carbsG = food.carbsG,
                                                    fatG = food.fatG,
                                                    fiberG = food.fiberG,
                                                    sugarG = food.sugarG,
                                                    sodiumMg = food.sodiumMg,
                                                    saturatedFatG = food.saturatedFatG,
                                                    polyFatG = food.polyFatG,
                                                    monoFatG = food.monoFatG,
                                                    transFatG = food.transFatG,
                                                    cholesterolMg = food.cholesterolMg,
                                                    localPhotoPath = food.localPhotoPath
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit custom food", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteCustomFood(food) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete custom food", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onLogFoodItem(food, selectedMeal, 1.0, targetEpochDay) }) {
                                            Icon(Icons.Default.Add, contentDescription = "Log ${food.name}", tint = rose)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    portionFoodItem?.let { item ->
        FoodPortionDialog(
            item = item,
            mealType = selectedMeal,
            onConfirm = { servings ->
                onLogFoodItem(item, selectedMeal, servings, targetEpochDay)
                portionFoodItem = null
            },
            onDismiss = { portionFoodItem = null }
        )
    }

    editingSavedMealDraft?.let { draft ->
        SavedMealEditorDialog(
            initialDraft = draft,
            foodCatalog = foodCatalog,
            onSave = { updated ->
                onSaveSavedMeal(updated)
                editingSavedMealDraft = null
            },
            onDismiss = { editingSavedMealDraft = null }
        )
    }

    if (showCopyPreviousDialog) {
        CopyPreviousMealDialog(
            targetEpochDay = targetEpochDay,
            targetMealType = selectedMeal,
            allFoodLogs = allFoodLogs,
            onConfirmCopy = { srcDay, srcMeal ->
                onCopyMeal(srcDay, srcMeal, targetEpochDay, selectedMeal)
                showCopyPreviousDialog = false
            },
            onDismiss = { showCopyPreviousDialog = false }
        )
    }

    editingRecipeDraft?.let { draft ->
        AuthoredRecipeEditorDialog(
            initialDraft = draft,
            foodCatalog = foodCatalog,
            targetMealType = selectedMeal,
            onSave = { updated, logMeal ->
                onSaveAuthoredRecipe(updated, logMeal, targetEpochDay)
                editingRecipeDraft = null
            },
            onDismiss = { editingRecipeDraft = null }
        )
    }

    if (showDiscoverRecipes) {
        DiscoverRecipesDialog(
            targetMealType = selectedMeal,
            onSaveOnly = { rec ->
                onSaveAuthoredRecipe(
                    AuthoredRecipeDraft(
                        name = rec.name,
                        yieldServings = rec.yieldServings,
                        servingLabel = rec.servingLabel,
                        notes = rec.notes,
                        ingredients = rec.ingredients
                    ),
                    null,
                    targetEpochDay
                )
                showDiscoverRecipes = false
            },
            onSaveAndLog = { rec ->
                onSaveAuthoredRecipe(
                    AuthoredRecipeDraft(
                        name = rec.name,
                        yieldServings = rec.yieldServings,
                        servingLabel = rec.servingLabel,
                        notes = rec.notes,
                        ingredients = rec.ingredients
                    ),
                    selectedMeal,
                    targetEpochDay
                )
                showDiscoverRecipes = false
            },
            onDismiss = { showDiscoverRecipes = false }
        )
    }

    editingCustomFoodDraft?.let { draft ->
        CustomFoodEditorDialog(
            initialDraft = draft,
            targetMealType = selectedMeal,
            onSave = { updated, logMeal ->
                onSaveCustomFood(updated, logMeal, targetEpochDay)
                editingCustomFoodDraft = null
            },
            onDismiss = { editingCustomFoodDraft = null }
        )
    }

    if (showQuickAddDialog) {
        QuickAddMacroDialog(
            mealType = selectedMeal,
            onConfirm = { name, kcal, p, c, f ->
                onLogQuickMacroFood(name, selectedMeal, kcal, p, c, f, targetEpochDay)
                showQuickAddDialog = false
            },
            onDismiss = { showQuickAddDialog = false }
        )
    }
}

@Composable
private fun ShelfActionCard(
    icon: ImageVector,
    label: String,
    accent: Color,
    badge: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, AstraTheme.colors.divider),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)) {
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = 0.2f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PickerEmptyState(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.14f),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FoodSuggestionRow(
    item: FoodItemEntity,
    onRowClick: () -> Unit,
    onQuickPlus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FoodVisualThumbnail(
                name = item.name,
                category = item.category,
                imageUrl = item.imageUrl,
                localPhotoPath = item.localPhotoPath,
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.isVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified nutrition data",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${item.calories} cal, ${item.servingLabel} • P ${item.proteinG}g · C ${item.carbsG}g · F ${item.fatG}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onQuickPlus,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Quick add ${item.name}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodPortionDialog(
    item: FoodItemEntity,
    mealType: MealType,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var servingsText by remember(item) { mutableStateOf("1.0") }
    val servings = (servingsText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.05)
    val scaled = remember(item, servings) { NutritionCalculations.scaleFoodItem(item, servings) }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Serving: ${item.servingLabel} (${item.calories} cal · ${item.source})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5, 1.0, 1.5, 2.0).forEach { preset ->
                        ElectricChip(
                            label = "${preset}x",
                            selected = NutritionCalculations.isSameScaledDouble(servings, preset),
                            onClick = { servingsText = preset.toString() }
                        )
                    }
                }
                ElectricTextField(
                    value = servingsText,
                    onValueChange = { servingsText = it },
                    label = { Text("Servings for ${mealType.label}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Total: ${scaled.calories} kcal • P ${scaled.proteinG}g · C ${scaled.carbsG}g · F ${scaled.fatG}g",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Log Food",
                onClick = { onConfirm(servings) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SavedMealEditorDialog(
    initialDraft: SavedMealDraft,
    foodCatalog: List<FoodItemEntity>,
    onSave: (SavedMealDraft) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialDraft.name) }
    val lines = remember { mutableStateListOf<SavedMealLineDraft>().apply { addAll(initialDraft.lines) } }
    var search by remember { mutableStateOf("") }
    val matches = remember(foodCatalog, search) {
        foodCatalog.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }.take(8)
    }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDraft.editingMealId != null) "Edit Saved Meal" else "Create a Meal") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal Name") },
                    placeholder = { Text("e.g. Post-Workout Lunch") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (lines.isNotEmpty()) {
                    Text(
                        text = "Included Foods (${lines.sumOf { (it.baseCalories * it.servings).roundToInt() }} kcal):",
                        style = MaterialTheme.typography.labelLarge
                    )
                    lines.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.foodName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${line.servings}x ${line.servingLabel} (${(line.baseCalories * line.servings).roundToInt()} kcal)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                lines[idx] = line.copy(servings = (line.servings + 0.5).coerceAtMost(10.0))
                            }) { Text("+0.5x") }
                            IconButton(onClick = { lines.removeAt(idx) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    HorizontalDivider()
                }
                ElectricTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Add Food to Meal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                matches.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                lines.add(
                                    SavedMealLineDraft(
                                        foodItemId = item.id,
                                        foodName = item.name,
                                        servingLabel = item.servingLabel,
                                        servings = 1.0,
                                        baseCalories = item.calories,
                                        baseProteinG = item.proteinG,
                                        baseCarbsG = item.carbsG,
                                        baseFatG = item.fatG,
                                        baseFiberG = item.fiberG,
                                        baseSugarG = item.sugarG,
                                        baseSodiumMg = item.sodiumMg,
                                        baseSaturatedFatG = item.saturatedFatG,
                                        basePolyFatG = item.polyFatG,
                                        baseMonoFatG = item.monoFatG,
                                        baseTransFatG = item.transFatG,
                                        baseCholesterolMg = item.cholesterolMg,
                                        nutrientPresenceFlags = item.nutrientPresenceFlags,
                                        imageUrl = item.imageUrl,
                                        localPhotoPath = item.localPhotoPath
                                    )
                                )
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text("${item.calories} kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save Meal",
                onClick = { onSave(initialDraft.copy(name = name, lines = lines.toList())) },
                enabled = name.isNotBlank() && lines.isNotEmpty()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthoredRecipeEditorDialog(
    initialDraft: AuthoredRecipeDraft,
    foodCatalog: List<FoodItemEntity>,
    targetMealType: MealType,
    onSave: (AuthoredRecipeDraft, MealType?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialDraft.name) }
    var yieldText by remember { mutableStateOf(initialDraft.yieldServings.toString()) }
    var servingLabel by remember { mutableStateOf(initialDraft.servingLabel) }
    var notes by remember { mutableStateOf(initialDraft.notes) }
    var localPhotoPath by remember { mutableStateOf(initialDraft.localPhotoPath) }
    val ingredients = remember { mutableStateListOf<RecipeIngredientDraft>().apply { addAll(initialDraft.ingredients) } }
    var searchIng by remember { mutableStateOf("") }
    var logToMeal by remember { mutableStateOf<MealType?>(null) } // Default Save Only!

    val yieldVal = (yieldText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
    val computedTotals = remember(ingredients.toList(), yieldVal) {
        if (ingredients.isNotEmpty()) {
            NutritionCalculations.computeRecipePerServingTotals(ingredients, yieldVal)
        } else null
    }
    var manualKcalText by remember { mutableStateOf(initialDraft.manualPerServingCalories?.toString().orEmpty()) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    val baos = ByteArrayOutputStream()
                    bmp?.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                    AstraMediaHelper.saveRecipePhotoBytes(context, baos.toByteArray())
                }
            }.getOrNull()?.let { localPhotoPath = it }
        }
    }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDraft.editingRecipeId != null) "Edit Recipe" else "Create a Recipe") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipe Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = yieldText,
                        onValueChange = { yieldText = it },
                        label = { Text("Yield Servings") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = servingLabel,
                        onValueChange = { servingLabel = it },
                        label = { Text("Serving Label") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (computedTotals != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Per serving (${yieldVal}x yield): ${computedTotals.calories} kcal • P ${computedTotals.proteinG}g · C ${computedTotals.carbsG}g · F ${computedTotals.fatG}g",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    ElectricTextField(
                        value = manualKcalText,
                        onValueChange = { manualKcalText = it.filter(Char::isDigit) },
                        label = { Text("Or enter per-serving kcal if no ingredients") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ingredients.forEachIndexed { idx, ing ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ing.servings}x ${ing.name}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { ingredients[idx] = ing.copy(servings = ing.servings + 0.5) }) { Text("+0.5") }
                        IconButton(onClick = { ingredients.removeAt(idx) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove ingredient", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                ElectricTextField(
                    value = searchIng,
                    onValueChange = { searchIng = it },
                    label = { Text("Search Catalog to Add Ingredient") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                foodCatalog.filter { searchIng.isBlank() || it.name.contains(searchIng, ignoreCase = true) }
                    .take(6)
                    .forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    ingredients.add(
                                        RecipeIngredientDraft(
                                            foodItemId = item.id,
                                            name = item.name,
                                            servingLabel = item.servingLabel,
                                            servings = 1.0,
                                            baseCalories = item.calories,
                                            baseProteinG = item.proteinG,
                                            baseCarbsG = item.carbsG,
                                            baseFatG = item.fatG,
                                            baseFiberG = item.fiberG,
                                            baseSugarG = item.sugarG,
                                            baseSodiumMg = item.sodiumMg,
                                            baseSaturatedFatG = item.saturatedFatG,
                                            basePolyFatG = item.polyFatG,
                                            baseMonoFatG = item.monoFatG,
                                            baseTransFatG = item.transFatG,
                                            baseCholesterolMg = item.cholesterolMg,
                                            nutrientPresenceFlags = item.nutrientPresenceFlags
                                        )
                                    )
                                }
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("+ ${item.calories} kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (localPhotoPath.isNotEmpty()) "Photo Attached" else "Add Photo")
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElectricChip(
                        label = "Save Only",
                        selected = logToMeal == null,
                        onClick = { logToMeal = null }
                    )
                    ElectricChip(
                        label = "Save & Log to ${targetMealType.label}",
                        selected = logToMeal == targetMealType,
                        onClick = { logToMeal = targetMealType }
                    )
                }
            }
        },
        confirmButton = {
            val valid = name.isNotBlank() && (ingredients.isNotEmpty() || (manualKcalText.toIntOrNull() ?: 0) > 0)
            ElectricButton(
                text = if (logToMeal == null) "Save Recipe" else "Save & Log",
                onClick = {
                    onSave(
                        initialDraft.copy(
                            name = name,
                            yieldServings = yieldVal,
                            servingLabel = servingLabel,
                            notes = notes,
                            localPhotoPath = localPhotoPath,
                            ingredients = ingredients.toList(),
                            manualPerServingCalories = manualKcalText.toIntOrNull()
                        ),
                        logToMeal
                    )
                },
                enabled = valid
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DiscoverRecipesDialog(
    targetMealType: MealType,
    onSaveOnly: (DiscoverRecipeItem) -> Unit,
    onSaveAndLog: (DiscoverRecipeItem) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val recipes = remember(search) {
        RecipeDiscoveryCatalog.recipes().filter {
            search.isBlank() || it.name.contains(search, ignoreCase = true) ||
                it.subtitle.contains(search, ignoreCase = true)
        }
    }
    var selectedDetail by remember { mutableStateOf<DiscoverRecipeItem?>(null) }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Discover Recipes") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Search curated recipes...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recipes.forEach { rec ->
                        val totals = NutritionCalculations.computeRecipePerServingTotals(rec.ingredients, rec.yieldServings)
                        Surface(
                            onClick = { selectedDetail = rec },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(rec.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(rec.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${totals.calories} kcal/serving • Yields ${rec.yieldServings} · ${rec.ingredients.size} ingredients",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )

    selectedDetail?.let { rec ->
        val totals = NutritionCalculations.computeRecipePerServingTotals(rec.ingredients, rec.yieldServings)
        ElectricDialog(
            onDismissRequest = { selectedDetail = null },
            title = { Text(rec.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(rec.notes, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Per serving (${rec.servingLabel}, yields ${rec.yieldServings}): ${totals.calories} kcal • P ${totals.proteinG}g · C ${totals.carbsG}g · F ${totals.fatG}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Ingredients:", style = MaterialTheme.typography.labelLarge)
                    rec.ingredients.forEach { ing ->
                        Text("• ${ing.servings}x ${ing.name} (${ing.servingLabel})", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Save & Log to ${targetMealType.label}",
                    onClick = {
                        selectedDetail = null
                        onSaveAndLog(rec)
                    }
                )
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedDetail = null
                        onSaveOnly(rec)
                    }) {
                        Text("Save Only")
                    }
                    TextButton(onClick = { selectedDetail = null }) {
                        Text("Back")
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomFoodEditorDialog(
    initialDraft: CustomFoodDraft,
    targetMealType: MealType,
    onSave: (CustomFoodDraft, MealType?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialDraft.name) }
    var servingLabel by remember { mutableStateOf(initialDraft.servingLabel) }
    var kcalText by remember { mutableStateOf(if (initialDraft.calories > 0) initialDraft.calories.toString() else "") }
    var pText by remember { mutableStateOf(if (initialDraft.proteinG > 0.0) initialDraft.proteinG.toString() else "0") }
    var cText by remember { mutableStateOf(if (initialDraft.carbsG > 0.0) initialDraft.carbsG.toString() else "0") }
    var fText by remember { mutableStateOf(if (initialDraft.fatG > 0.0) initialDraft.fatG.toString() else "0") }
    var fiberText by remember { mutableStateOf(initialDraft.fiberG?.toString().orEmpty()) }
    var sugarText by remember { mutableStateOf(initialDraft.sugarG?.toString().orEmpty()) }
    var satFatText by remember { mutableStateOf(initialDraft.saturatedFatG?.toString().orEmpty()) }
    var sodiumText by remember { mutableStateOf(initialDraft.sodiumMg?.toString().orEmpty()) }
    var logToMeal by remember { mutableStateOf<MealType?>(null) }

    val kcal = kcalText.toIntOrNull() ?: 0

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDraft.editingFoodId != null) "Edit Custom Food" else "Create Custom Food") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = servingLabel,
                    onValueChange = { servingLabel = it },
                    label = { Text("Serving Size Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = { Text("P (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = cText,
                        onValueChange = { cText = it },
                        label = { Text("C (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = fText,
                        onValueChange = { fText = it },
                        label = { Text("F (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = fiberText,
                        onValueChange = { fiberText = it },
                        label = { Text("Fiber (g, opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = sugarText,
                        onValueChange = { sugarText = it },
                        label = { Text("Sugar (g, opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = satFatText,
                        onValueChange = { satFatText = it },
                        label = { Text("Sat Fat (g, opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = sodiumText,
                        onValueChange = { sodiumText = it.filter(Char::isDigit) },
                        label = { Text("Sodium (mg, opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElectricChip(
                        label = "Save Only",
                        selected = logToMeal == null,
                        onClick = { logToMeal = null }
                    )
                    ElectricChip(
                        label = "Save & Log to ${targetMealType.label}",
                        selected = logToMeal == targetMealType,
                        onClick = { logToMeal = targetMealType }
                    )
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = if (logToMeal == null) "Save Food" else "Save & Log",
                onClick = {
                    onSave(
                        initialDraft.copy(
                            name = name.trim(),
                            servingLabel = servingLabel.trim(),
                            calories = kcal,
                            proteinG = pText.toDoubleOrNull() ?: 0.0,
                            carbsG = cText.toDoubleOrNull() ?: 0.0,
                            fatG = fText.toDoubleOrNull() ?: 0.0,
                            fiberG = fiberText.toDoubleOrNull(),
                            sugarG = sugarText.toDoubleOrNull(),
                            saturatedFatG = satFatText.toDoubleOrNull(),
                            sodiumMg = sodiumText.toIntOrNull()
                        ),
                        logToMeal
                    )
                },
                enabled = name.isNotBlank() && kcal >= 0 && kcalText.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun QuickAddMacroDialog(
    mealType: MealType,
    onConfirm: (String, Int, Double, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calText by remember { mutableStateOf("") }
    var pText by remember { mutableStateOf("0") }
    var cText by remember { mutableStateOf("0") }
    var fText by remember { mutableStateOf("0") }
    val kcal = calText.toIntOrNull() ?: 0

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add (${mealType.label})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ElectricTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food / Label (optional)") },
                    placeholder = { Text("e.g. Quick Calories") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = calText,
                    onValueChange = { calText = it.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = { Text("P (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = cText,
                        onValueChange = { cText = it },
                        label = { Text("C (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = fText,
                        onValueChange = { fText = it },
                        label = { Text("F (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Log",
                onClick = {
                    onConfirm(
                        name.trim().ifEmpty { "Quick Add (${mealType.label})" },
                        kcal,
                        pText.toDoubleOrNull() ?: 0.0,
                        cText.toDoubleOrNull() ?: 0.0,
                        fText.toDoubleOrNull() ?: 0.0
                    )
                },
                enabled = kcal > 0
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun OnlineFoodSearchSkeleton() {
    val transition = rememberInfiniteTransition(label = "food_search_skeleton")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Loading online food search results" },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ElectricSpinner(label = "Searching USDA & Open Food Facts...")
        repeat(3) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(pulseAlpha)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.42f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .width(54.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    )
                }
            }
        }
    }
}
