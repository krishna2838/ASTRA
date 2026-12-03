package com.astra.app.data.remote

import com.astra.app.data.local.entity.FoodItemEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Serializable
data class OffNutriments(
    @SerialName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerialName("energy-kcal_serving") val energyKcalServing: Double? = null,
    @SerialName("proteins_100g") val proteins100g: Double? = null,
    @SerialName("carbohydrates_100g") val carbs100g: Double? = null,
    @SerialName("fat_100g") val fat100g: Double? = null,
    @SerialName("fiber_100g") val fiber100g: Double? = null,
    @SerialName("sugars_100g") val sugars100g: Double? = null,
    @SerialName("sodium_100g") val sodium100g: Double? = null
)

@Serializable
data class OffProduct(
    val code: String? = null,
    @SerialName("product_name") val productName: String? = null,
    val brands: String? = null,
    @SerialName("serving_size") val servingSize: String? = null,
    @SerialName("serving_quantity") val servingQuantity: Double? = null,
    @SerialName("image_front_small_url") val imageFrontSmallUrl: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val nutriments: OffNutriments? = null
)

@Serializable
data class OffProductResponse(
    val status: Int = 0,
    val code: String? = null,
    val product: OffProduct? = null
)

@Serializable
data class OffSearchResponse(
    val products: List<OffProduct> = emptyList()
)

interface OpenFoodFactsService {
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String
    ): OffProductResponse

    @GET("cgi/search.pl?search_simple=1&action=process&json=1&page_size=15")
    suspend fun searchProducts(
        @Query("search_terms") query: String
    ): OffSearchResponse
}

@Serializable
data class UsdaNutrient(
    val nutrientId: Int = 0,
    val nutrientName: String = "",
    val unitName: String = "",
    val value: Double = 0.0
)

@Serializable
data class UsdaFood(
    val fdcId: Long = 0L,
    val description: String = "",
    val brandOwner: String? = null,
    val servingSize: Double? = null,
    val servingSizeUnit: String? = null,
    val foodCategory: String? = null,
    val foodNutrients: List<UsdaNutrient> = emptyList()
)

@Serializable
data class UsdaSearchResponse(
    val foods: List<UsdaFood> = emptyList()
)

interface UsdaFoodService {
    @GET("fdc/v1/foods/search")
    suspend fun searchFoods(
        @Query("query") query: String,
        @Query("api_key") apiKey: String,
        @Query("pageSize") pageSize: Int = 15
    ): UsdaSearchResponse
}

object NutritionApiClients {

    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", "ASTRA-Android/0.5.0 (personal-wellness)")
                .build()
            chain.proceed(req)
        }
        .build()

    private val contentType = "application/json".toMediaType()

    val openFoodFacts: OpenFoodFactsService by lazy {
        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenFoodFactsService::class.java)
    }

    val usda: UsdaFoodService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.nal.usda.gov/")
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(UsdaFoodService::class.java)
    }
}

object NutritionMappers {

    fun mapOffProductToFoodItem(
        product: OffProduct,
        fallbackBarcode: String = ""
    ): FoodItemEntity? {
        val rawName = product.productName?.trim().orEmpty()
        if (rawName.isBlank()) return null

        val brand = product.brands?.split(",")?.firstOrNull()?.trim().orEmpty()
        val displayName = if (brand.isNotBlank() && !rawName.contains(brand, ignoreCase = true)) {
            "$brand $rawName"
        } else {
            rawName
        }

        val n = product.nutriments
        val servingGrams = (product.servingQuantity?.takeIf { it > 0.0 } ?: 100.0).roundToInt().coerceIn(5, 1000)
        val factor = servingGrams / 100.0

        val kcal100 = n?.energyKcal100g ?: 0.0
        val calories = (n?.energyKcalServing?.takeIf { it > 0.0 } ?: (kcal100 * factor)).roundToInt()
        val protein = (((n?.proteins100g ?: 0.0) * factor) * 10.0).roundToInt() / 10.0
        val carbs = (((n?.carbs100g ?: 0.0) * factor) * 10.0).roundToInt() / 10.0
        val fat = (((n?.fat100g ?: 0.0) * factor) * 10.0).roundToInt() / 10.0
        val fiber = (((n?.fiber100g ?: 0.0) * factor) * 10.0).roundToInt() / 10.0
        val sugar = (((n?.sugars100g ?: 0.0) * factor) * 10.0).roundToInt() / 10.0
        val sodiumMg = (((n?.sodium100g ?: 0.0) * 1000.0 * factor)).roundToInt()

        val label = product.servingSize?.takeIf { it.isNotBlank() } ?: "${servingGrams}g serving"
        val image = product.imageFrontSmallUrl?.takeIf { it.isNotBlank() }
            ?: product.imageUrl?.takeIf { it.isNotBlank() }
            ?: ""

        return FoodItemEntity(
            name = displayName,
            category = "Packaged / OpenFoodFacts",
            servingLabel = label,
            servingGrams = servingGrams,
            calories = calories.coerceAtLeast(0),
            proteinG = protein.coerceAtLeast(0.0),
            carbsG = carbs.coerceAtLeast(0.0),
            fatG = fat.coerceAtLeast(0.0),
            fiberG = fiber.coerceAtLeast(0.0),
            sugarG = sugar.coerceAtLeast(0.0),
            sodiumMg = sodiumMg.coerceAtLeast(0),
            isIndianFood = false,
            isCustomRecipe = false,
            barcode = product.code?.takeIf { it.isNotBlank() } ?: fallbackBarcode,
            source = "OPEN_FOOD_FACTS",
            imageUrl = image
        )
    }

    fun mapUsdaFoodToFoodItem(food: UsdaFood): FoodItemEntity? {
        val name = food.description.trim()
        if (name.isBlank()) return null

        fun nutrientValue(id: Int): Double =
            food.foodNutrients.firstOrNull { it.nutrientId == id }?.value ?: 0.0

        // USDA reports nutrients per 100g
        val calories = nutrientValue(1008).roundToInt()
        val protein = (nutrientValue(1003) * 10.0).roundToInt() / 10.0
        val carbs = (nutrientValue(1005) * 10.0).roundToInt() / 10.0
        val fat = (nutrientValue(1004) * 10.0).roundToInt() / 10.0
        val fiber = (nutrientValue(1079) * 10.0).roundToInt() / 10.0
        val sugar = (nutrientValue(2000) * 10.0).roundToInt() / 10.0
        val sodiumMg = nutrientValue(1093).roundToInt()

        val prettyName = name.lowercase().replaceFirstChar { it.uppercaseChar() }
        val brandSuffix = food.brandOwner?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""

        return FoodItemEntity(
            name = "$prettyName$brandSuffix",
            category = food.foodCategory?.takeIf { it.isNotBlank() } ?: "USDA Whole Foods",
            servingLabel = "100g (USDA)",
            servingGrams = 100,
            calories = calories.coerceAtLeast(0),
            proteinG = protein.coerceAtLeast(0.0),
            carbsG = carbs.coerceAtLeast(0.0),
            fatG = fat.coerceAtLeast(0.0),
            fiberG = fiber.coerceAtLeast(0.0),
            sugarG = sugar.coerceAtLeast(0.0),
            sodiumMg = sodiumMg.coerceAtLeast(0),
            isIndianFood = false,
            isCustomRecipe = false,
            barcode = "usda:${food.fdcId}",
            source = "USDA"
        )
    }
}
