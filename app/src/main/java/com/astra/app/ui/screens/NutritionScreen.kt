package com.astra.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.ui.components.BarcodeScannerDialog
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.FoodVisualThumbnail
import com.astra.app.ui.components.MacroProgressBar
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.StatRing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astra.app.data.ai.ParsedMealEntry
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.MacroProgressBar
import com.astra.app.ui.theme.CarbsColor
import com.astra.app.ui.theme.FatColor
import com.astra.app.ui.theme.ProteinColor
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NutritionScreen(
    state: AstraUiState,
    onLogFoodItem: (FoodItemEntity, MealType, Double) -> Unit,
    onLogQuickFood: (String, MealType, Int, Double, Double, Double) -> Unit,
    onSaveCustomRecipeAndLog: (String, String, Int, Double, Double, Double, Double, String, MealType?, String) -> Unit,
    onDeleteFoodLog: (FoodLogEntity) -> Unit,
    onDeleteCustomRecipe: (FoodItemEntity) -> Unit,
    onSearchOnlineFoods: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onLookupBarcode: (String) -> Unit,
    onClearScannedFood: () -> Unit,
    onParseNaturalLanguageMeal: (String) -> Unit,
    onConfirmParsedMeal: (MealType, List<ParsedMealEntry>) -> Unit,
    onDismissParsedMeal: () -> Unit,
    onAnalyzeFoodPhoto: (ByteArray, String) -> Unit,
    onConfirmPhotoEstimate: (String, MealType, Int, Double, Double, Double) -> Unit,
    onDismissPhotoEstimate: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return
    val context = LocalContext.current
    var activeMealPicker by remember { mutableStateOf<MealType?>(null) }
    var showQuickAddDialog by remember { mutableStateOf<MealType?>(null) }
    var showCustomRecipeDialog by remember { mutableStateOf(false) }
    var showNaturalLanguageDialog by remember { mutableStateOf(false) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var barcodeTargetMeal by remember { mutableStateOf(MealType.SNACK) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            onAnalyzeFoodPhoto(baos.toByteArray(), "")
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    val baos = ByteArrayOutputStream()
                    bmp?.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                    baos.toByteArray()
                }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                onAnalyzeFoodPhoto(bytes, "")
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header with Profile Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nutrition", style = MaterialTheme.typography.headlineLarge)
                    val rem = targets.calorieTarget - state.totalCalories
                    Text(
                        text = if (rem >= 0) "$rem kcal remaining of ${targets.calorieTarget}" else "${-rem} kcal over target",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (rem >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillChip(
                        text = "+ Recipe",
                        leadingIcon = Icons.Default.BookmarkAdd,
                        leadingTint = MaterialTheme.colorScheme.primary,
                        onClick = { showCustomRecipeDialog = true }
                    )
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                }
            }
        }

        // Daily Calorie & Macro Bento Hero
        item {
            val pct = if (targets.calorieTarget > 0) {
                ((state.totalCalories.toFloat() / targets.calorieTarget.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else 0
            val prog = if (targets.calorieTarget > 0) {
                (state.totalCalories.toFloat() / targets.calorieTarget.toFloat()).coerceIn(0f, 1f)
            } else 0f

            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = 18.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MacroProgressBar("Protein", state.totalProteinG, targets.proteinTargetG, ProteinColor)
                            MacroProgressBar("Carbs", state.totalCarbsG, targets.carbsTargetG, CarbsColor)
                            MacroProgressBar("Fat", state.totalFatG, targets.fatTargetG, FatColor)
                        }
                        Spacer(Modifier.width(14.dp))
                        StatRing(
                            progress = prog,
                            centerText = "$pct%",
                            ringSize = 84.dp,
                            strokeWidth = 8.dp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { showNaturalLanguageDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Type/Voice", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { showPhotoSourceDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Photo", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { showBarcodeScanner = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Barcode", maxLines = 1)
                        }
                    }

                    if (state.aiBusy || state.searchingOnlineFoods) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (state.searchingOnlineFoods) "Searching Open Food Facts / USDA..." else "Analyzing meal...",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        if (state.foodLogs.isEmpty()) {
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp
                ) {
                    Text("Your food diary is empty for today", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tap + Add Food on any meal, scan a packaged barcode, or use Type/Voice (\"2 rotis and dal for lunch\").",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Meal Slots (Breakfast, Lunch, Dinner, Snacks)
        items(MealType.entries) { mealType ->
            val mealLogs = state.foodLogs.filter { it.mealType == mealType }
            val mealCalories = mealLogs.sumOf { it.calories }

            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(mealType.label, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "$mealCalories kcal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(onClick = { showQuickAddDialog = mealType }) {
                                Icon(Icons.Default.FlashOn, contentDescription = "Quick add calories")
                            }
                            Button(
                                onClick = { activeMealPicker = mealType },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Food")
                            }
                        }
                    }

                    if (mealLogs.isEmpty()) {
                        Text(
                            text = "Nothing logged yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        mealLogs.forEach { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FoodVisualThumbnail(
                                    name = log.foodName,
                                    category = log.servingLabel,
                                    imageUrl = log.imageUrl,
                                    localPhotoPath = log.localPhotoPath,
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.foodName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${log.servings}x ${log.servingLabel} • P ${log.proteinG.toInt()}g • C ${log.carbsG.toInt()}g • F ${log.fatG.toInt()}g",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${log.calories} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(onClick = { onDeleteFoodLog(log) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Remove entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Food Catalog Bottom Sheet (Indian priority + Saved Custom Recipes + Search)
    if (activeMealPicker != null) {
        val mealTarget = activeMealPicker!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        var filterMode by remember { mutableStateOf("ALL") } // ALL, INDIAN, CUSTOM
        var selectedFoodForServings by remember { mutableStateOf<FoodItemEntity?>(null) }

        val filtered = remember(state.foodCatalog, state.onlineFoodResults, query, filterMode) {
            val localMatches = state.foodCatalog.filter { item ->
                val matchesFilter = when (filterMode) {
                    "INDIAN" -> item.isIndianFood
                    "CUSTOM" -> item.isCustomRecipe
                    else -> true
                }
                val matchesQuery = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.category.contains(query, ignoreCase = true)
                matchesFilter && matchesQuery
            }
            if (filterMode == "ALL" && state.onlineFoodResults.isNotEmpty()) {
                (state.onlineFoodResults + localMatches).distinctBy { it.name.lowercase() }
            } else {
                localMatches
            }
        }

        ModalBottomSheet(
            onDismissRequest = {
                onClearOnlineSearch()
                activeMealPicker = null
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add to ${mealTarget.label}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = {
                        barcodeTargetMeal = mealTarget
                        showBarcodeScanner = true
                    }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan food barcode")
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Search dal, roti, paneer, or online USDA...") },
                    trailingIcon = {
                        if (query.trim().length >= 2) {
                            TextButton(onClick = { onSearchOnlineFoods(query) }) {
                                Text("Online")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.searchingOnlineFoods) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Fetching USDA & Open Food Facts...", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterMode == "ALL",
                        onClick = { filterMode = "ALL" },
                        label = { Text("All (${state.foodCatalog.size})") }
                    )
                    FilterChip(
                        selected = filterMode == "INDIAN",
                        onClick = { filterMode = "INDIAN" },
                        label = { Text("Indian Foods") }
                    )
                    FilterChip(
                        selected = filterMode == "CUSTOM",
                        onClick = { filterMode = "CUSTOM" },
                        label = { Text("My Recipes") }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { "${it.id}_${it.name}" }) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFoodForServings = item }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FoodVisualThumbnail(
                                    name = item.name,
                                    category = item.category,
                                    imageUrl = item.imageUrl,
                                    localPhotoPath = item.localPhotoPath,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    val srcTag = if (item.source == "USDA" || item.source == "OPEN_FOOD_FACTS") " • ${item.source}" else ""
                                    Text(
                                        text = "${item.servingLabel} • P ${item.proteinG}g • C ${item.carbsG}g • F ${item.fatG}g$srcTag",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${item.calories} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (item.isCustomRecipe) {
                                    IconButton(onClick = { onDeleteCustomRecipe(item) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete recipe")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedFoodForServings != null) {
            val item = selectedFoodForServings!!
            var servingsText by remember(item) { mutableStateOf("1.0") }
            val servings = (servingsText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)

            AlertDialog(
                onDismissRequest = { selectedFoodForServings = null },
                title = { Text(item.name) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Base: ${item.servingLabel} (${item.calories} kcal)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.5, 1.0, 1.5, 2.0).forEach { preset ->
                                FilterChip(
                                    selected = servings == preset,
                                    onClick = { servingsText = preset.toString() },
                                    label = { Text("${preset}x") }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = servingsText,
                            onValueChange = { servingsText = it },
                            label = { Text("Servings") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        Text(
                            text = "Total: ${(item.calories * servings).roundToInt()} kcal • " +
                                "P ${((item.proteinG * servings) * 10).roundToInt() / 10.0}g • " +
                                "C ${((item.carbsG * servings) * 10).roundToInt() / 10.0}g • " +
                                "F ${((item.fatG * servings) * 10).roundToInt() / 10.0}g",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        onLogFoodItem(item, mealTarget, servings)
                        selectedFoodForServings = null
                        activeMealPicker = null
                    }) {
                        Text("Log Food")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedFoodForServings = null }) { Text("Cancel") }
                }
            )
        }
    }

    if (showQuickAddDialog != null) {
        val meal = showQuickAddDialog!!
        QuickFoodEntryDialog(
            mealType = meal,
            onDismiss = { showQuickAddDialog = null },
            onConfirm = { name, kcal, p, c, f ->
                onLogQuickFood(name, meal, kcal, p, c, f)
                showQuickAddDialog = null
            }
        )
    }

    if (showCustomRecipeDialog) {
        CustomRecipeBuilderDialog(
            onDismiss = { showCustomRecipeDialog = false },
            onSave = { name, servingLabel, kcal, p, c, f, fiber, notes, mealToLog, photoPath ->
                onSaveCustomRecipeAndLog(name, servingLabel, kcal, p, c, f, fiber, notes, mealToLog, photoPath)
                showCustomRecipeDialog = false
            }
        )
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeDetected = { code ->
                showBarcodeScanner = false
                onLookupBarcode(code)
            }
        )
    }

    if (state.scannedFoodItem != null) {
        val scanned = state.scannedFoodItem
        var servingsText by remember(scanned) { mutableStateOf("1.0") }
        var meal by remember { mutableStateOf(barcodeTargetMeal) }
        val servings = (servingsText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)

        AlertDialog(
            onDismissRequest = onClearScannedFood,
            title = { Text(scanned.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FoodVisualThumbnail(
                            name = scanned.name,
                            category = scanned.category,
                            imageUrl = scanned.imageUrl,
                            localPhotoPath = scanned.localPhotoPath,
                            size = 56.dp
                        )
                        Column {
                            Text(scanned.servingLabel, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${scanned.calories} kcal • P ${scanned.proteinG}g • C ${scanned.carbsG}g • F ${scanned.fatG}g",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MealType.entries.forEach { m ->
                            FilterChip(selected = meal == m, onClick = { meal = m }, label = { Text(m.label) })
                        }
                    }
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text("Servings") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogFoodItem(scanned, meal, servings)
                    onClearScannedFood()
                }) { Text("Log (${(scanned.calories * servings).roundToInt()} kcal)") }
            },
            dismissButton = {
                TextButton(onClick = onClearScannedFood) { Text("Cancel") }
            }
        )
    }

    if (showNaturalLanguageDialog) {
        NaturalLanguageMealDialog(
            onDismiss = { showNaturalLanguageDialog = false },
            onParse = { text ->
                onParseNaturalLanguageMeal(text)
                showNaturalLanguageDialog = false
            }
        )
    }

    if (state.pendingParsedMeal != null) {
        val parsed = state.pendingParsedMeal
        var selectedMeal by remember(parsed) { mutableStateOf(parsed.mealType) }
        AlertDialog(
            onDismissRequest = onDismissParsedMeal,
            title = { Text("Confirm Parsed Meal (${parsed.sourceLabel})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MealType.entries.forEach { m ->
                            FilterChip(
                                selected = selectedMeal == m,
                                onClick = { selectedMeal = m },
                                label = { Text(m.label) }
                            )
                        }
                    }
                    parsed.items.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${item.calories} kcal • P ${item.proteinG}g • C ${item.carbsG}g • F ${item.fatG}g",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onConfirmParsedMeal(selectedMeal, parsed.items) }) {
                    Text("Log All (${parsed.items.sumOf { it.calories }} kcal)")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissParsedMeal) { Text("Cancel") }
            }
        )
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("Photo-Based Food Log") },
            text = {
                Text(
                    text = "Snap a plate or pick a food photo to estimate calories & macros.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPhotoSourceDialog = false
                    cameraLauncher.launch(null)
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showPhotoSourceDialog = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery")
                    }
                    TextButton(onClick = { showPhotoSourceDialog = false }) { Text("Cancel") }
                }
            }
        )
    }

    if (state.pendingPhotoEstimate != null) {
        val est = state.pendingPhotoEstimate
        var name by remember(est) { mutableStateOf(est.name) }
        var calText by remember(est) { mutableStateOf(est.calories.toString()) }
        var pText by remember(est) { mutableStateOf(est.proteinG.toString()) }
        var cText by remember(est) { mutableStateOf(est.carbsG.toString()) }
        var fText by remember(est) { mutableStateOf(est.fatG.toString()) }
        var meal by remember { mutableStateOf(MealType.LUNCH) }

        AlertDialog(
            onDismissRequest = onDismissPhotoEstimate,
            title = { Text("Confirm Photo Estimate") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = est.confidenceNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MealType.entries.forEach { m ->
                            FilterChip(
                                selected = meal == m,
                                onClick = { meal = m },
                                label = { Text(m.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Food Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pText,
                            onValueChange = { pText = it },
                            label = { Text("P (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cText,
                            onValueChange = { cText = it },
                            label = { Text("C (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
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
                Button(onClick = {
                    val kcal = calText.toIntOrNull() ?: est.calories
                    onConfirmPhotoEstimate(
                        name,
                        meal,
                        kcal,
                        pText.toDoubleOrNull() ?: est.proteinG,
                        cText.toDoubleOrNull() ?: est.carbsG,
                        fText.toDoubleOrNull() ?: est.fatG
                    )
                }) { Text("Log Meal") }
            },
            dismissButton = {
                TextButton(onClick = onDismissPhotoEstimate) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuickFoodEntryDialog(
    mealType: MealType,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calText by remember { mutableStateOf("") }
    var pText by remember { mutableStateOf("0") }
    var cText by remember { mutableStateOf("0") }
    var fText by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Add (${mealType.label})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food / Meal Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = calText,
                    onValueChange = { calText = it },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = { Text("P (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cText,
                        onValueChange = { cText = it },
                        label = { Text("C (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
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
            Button(onClick = {
                val kcal = calText.toIntOrNull() ?: 0
                if (name.isNotBlank() && kcal > 0) {
                    onConfirm(
                        name,
                        kcal,
                        pText.toDoubleOrNull() ?: 0.0,
                        cText.toDoubleOrNull() ?: 0.0,
                        fText.toDoubleOrNull() ?: 0.0
                    )
                }
            }) { Text("Log") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CustomRecipeBuilderDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Double, Double, Double, Double, String, MealType?, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var servingLabel by remember { mutableStateOf("1 bowl") }
    var calText by remember { mutableStateOf("") }
    var pText by remember { mutableStateOf("") }
    var cText by remember { mutableStateOf("") }
    var fText by remember { mutableStateOf("") }
    var fiberText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var logToMeal by remember { mutableStateOf<MealType?>(MealType.LUNCH) }
    var localPhotoPath by remember { mutableStateOf("") }

    val recipeCamLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            AstraMediaHelper.saveRecipePhotoBytes(context, baos.toByteArray())?.let {
                localPhotoPath = it
            }
        }
    }

    val recipeGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    val baos = ByteArrayOutputStream()
                    bmp?.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                    baos.toByteArray()
                }
            }.getOrNull()
            if (bytes != null) {
                AstraMediaHelper.saveRecipePhotoBytes(context, bytes)?.let {
                    localPhotoPath = it
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Home-Cooked Recipe") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipe Name") },
                    placeholder = { Text("e.g. Mom's Dal Tadka") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = servingLabel,
                    onValueChange = { servingLabel = it },
                    label = { Text("Serving Size Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = calText,
                    onValueChange = { calText = it },
                    label = { Text("Calories per serving") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cText,
                        onValueChange = { cText = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fText,
                        onValueChange = { fText = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Ingredients / Notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoodVisualThumbnail(
                        name = name.ifBlank { "Recipe" },
                        category = "Custom Recipes",
                        imageUrl = "",
                        localPhotoPath = localPhotoPath,
                        size = 44.dp
                    )
                    OutlinedButton(onClick = { recipeCamLauncher.launch(null) }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            recipeGalleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Photo")
                    }
                }
                Text("Also log today to:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = logToMeal == null,
                        onClick = { logToMeal = null },
                        label = { Text("Save Only") }
                    )
                    FilterChip(
                        selected = logToMeal == MealType.LUNCH,
                        onClick = { logToMeal = MealType.LUNCH },
                        label = { Text("Lunch") }
                    )
                    FilterChip(
                        selected = logToMeal == MealType.DINNER,
                        onClick = { logToMeal = MealType.DINNER },
                        label = { Text("Dinner") }
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val kcal = calText.toIntOrNull() ?: 0
                if (name.isNotBlank() && kcal > 0) {
                    onSave(
                        name,
                        servingLabel,
                        kcal,
                        pText.toDoubleOrNull() ?: 0.0,
                        cText.toDoubleOrNull() ?: 0.0,
                        fText.toDoubleOrNull() ?: 0.0,
                        fiberText.toDoubleOrNull() ?: 0.0,
                        notes,
                        logToMeal,
                        localPhotoPath
                    )
                }
            }) { Text("Save Recipe") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}


@Composable
private fun NaturalLanguageMealDialog(
    onDismiss: () -> Unit,
    onParse: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input = spoken
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Natural Language Meal Log") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Type or speak naturally—e.g. \"2 rotis and dal for lunch\" or \"3 boiled eggs and oats for breakfast\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("What did you eat?") },
                    trailingIcon = {
                        IconButton(onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Say what you ate, e.g. 2 rotis and dal")
                            }
                            runCatching { voiceLauncher.launch(intent) }
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice input")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (input.isNotBlank()) onParse(input) },
                enabled = input.isNotBlank()
            ) { Text("Parse Meal") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
