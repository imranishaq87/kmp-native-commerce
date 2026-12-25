package dev.imranishaq.commerce.feature.catalog.data

/** Products and categories served by the mock API fixture. The shop and its products are invented. */
internal val fixtureCategories = listOf(
    CategoryDto("living", "Living"),
    CategoryDto("lighting", "Lighting"),
    CategoryDto("kitchen", "Kitchen"),
    CategoryDto("carry", "Carry"),
    CategoryDto("audio", "Audio"),
)

internal val fixtureProducts = listOf(
    ProductDto(
        id = "sku-1",
        title = "Alder Lounge Chair",
        description = "A low lounge chair with a curved back and tapered oak legs. " +
            "The seat is deep enough to read in for an afternoon.",
        categoryId = "living",
        priceMinor = 24900,
        currency = "USD",
        rating = 4.8,
        reviewCount = 214,
        imageKey = "chair_sage",
        highlights = listOf("Solid oak legs", "Removable cover", "72 × 76 × 80 cm"),
        compareAtMinor = 29900,
        featured = true,
    ).soldIn(colors = mapOf("Sage" to "chair_sage", "Clay" to "chair_clay")),
    ProductDto(
        id = "sku-3",
        title = "Halden Table Lamp",
        description = "A linen shade on a slim steel stem. It gives a soft, wide light for a bedside or a desk.",
        categoryId = "lighting",
        priceMinor = 8900,
        currency = "USD",
        rating = 4.6,
        reviewCount = 182,
        imageKey = "lamp_brass",
        highlights = listOf("Linen shade", "Steel stem", "E27 bulb, not included"),
    ).soldIn(colors = mapOf("Brass" to "lamp_brass", "Ink" to "lamp_ink")),
    ProductDto(
        id = "sku-4",
        title = "Speckle Mug",
        description = "A stoneware mug with a wide handle and a hand-dipped glaze. Each one is slightly different.",
        categoryId = "kitchen",
        priceMinor = 1800,
        currency = "USD",
        rating = 4.9,
        reviewCount = 531,
        imageKey = "mug_speckle",
        highlights = listOf("Stoneware", "350 ml", "Dishwasher safe"),
    ).soldIn(colors = mapOf("Speckle" to "mug_speckle", "Forest" to "mug_forest")),
    ProductDto(
        id = "sku-5",
        title = "Fell Day Pack",
        description = "A canvas pack for the commute and the weekend. The front pocket opens flat.",
        categoryId = "carry",
        priceMinor = 11900,
        currency = "USD",
        rating = 4.7,
        reviewCount = 308,
        imageKey = "backpack_forest",
        highlights = listOf("Recycled canvas", "Water-resistant base", "Fits a 15 inch laptop"),
        compareAtMinor = 14900,
    ).soldIn(
        colors = mapOf("Forest" to "backpack_forest", "Clay" to "backpack_clay"),
        sizes = listOf(Size("20 L", 11900, 14900), Size("28 L", 13900, 16900)),
        soldOut = setOf("Clay" to "28 L"),
    ),
    ProductDto(
        id = "sku-6",
        title = "Drift Headphones",
        description = "Over-ear headphones with soft cushions and a light steel band.",
        categoryId = "audio",
        priceMinor = 19900,
        currency = "USD",
        rating = 4.5,
        reviewCount = 427,
        imageKey = "headphones_ink",
        highlights = listOf("30 hour battery", "Active noise reduction", "Folds flat"),
    ).soldIn(colors = mapOf("Ink" to "headphones_ink", "Sand" to "headphones_sand")),
    ProductDto(
        id = "sku-7",
        title = "Arc Vase",
        description = "A hand-shaped vase with a narrow neck. It holds a few stems or stands on its own.",
        categoryId = "living",
        priceMinor = 4200,
        currency = "USD",
        rating = 4.6,
        reviewCount = 88,
        imageKey = "vase_terracotta",
        highlights = listOf("Stoneware", "Shaped by hand", "Glazed inside"),
    ).soldIn(
        colors = mapOf("Terracotta" to "vase_terracotta", "Sage" to "vase_sage"),
        sizes = listOf(Size("26 cm", 4200), Size("38 cm", 5800)),
    ),
    ProductDto(
        id = "sku-8",
        title = "Amber & Cedar Candle",
        description = "A slow-burning soy candle with notes of amber, cedar, and smoke.",
        categoryId = "living",
        priceMinor = 2600,
        currency = "USD",
        rating = 4.8,
        reviewCount = 640,
        imageKey = "candle_amber",
        highlights = listOf("Soy wax", "Cotton wick", "Reusable glass"),
        compareAtMinor = 3200,
    ).soldIn(sizes = listOf(Size("45 hours", 2600, 3200), Size("80 hours", 3900))),
    ProductDto(
        id = "sku-9",
        title = "Pour-Over Kettle",
        description = "A gooseneck kettle that pours slowly and exactly. The handle stays cool.",
        categoryId = "kitchen",
        priceMinor = 7400,
        currency = "USD",
        rating = 4.7,
        reviewCount = 153,
        imageKey = "kettle_sand",
        highlights = listOf("900 ml", "Stainless steel", "Works on induction"),
    ).soldIn(colors = mapOf("Sand" to "kettle_sand", "Ink" to "kettle_ink"), soldOut = setOf("Ink" to null)),
    ProductDto(
        id = "sku-10",
        title = "Dome Pendant",
        description = "A wide steel dome that throws light down over a table.",
        categoryId = "lighting",
        priceMinor = 13500,
        currency = "USD",
        rating = 4.4,
        reviewCount = 61,
        imageKey = "pendant_sage",
        highlights = listOf("Powder-coated steel", "2 m cable"),
    ).soldIn(
        colors = mapOf("Sage" to "pendant_sage", "Mustard" to "pendant_mustard"),
        sizes = listOf(Size("38 cm", 13500), Size("52 cm", 17900)),
    ),
    ProductDto(
        id = "sku-11",
        title = "Market Tote",
        description = "A heavy canvas tote with long handles and one inside pocket.",
        categoryId = "carry",
        priceMinor = 3400,
        currency = "USD",
        rating = 4.8,
        reviewCount = 702,
        imageKey = "tote_natural",
        highlights = listOf("16 oz canvas", "Long shoulder handles", "Machine washable"),
    ).soldIn(
        colors = mapOf("Natural" to "tote_natural", "Ink" to "tote_ink"),
        sizes = listOf(Size("Standard", 3400), Size("Large", 4200)),
        soldOut = setOf("Ink" to "Large"),
    ),
    ProductDto(
        id = "sku-12",
        title = "Pebble Speaker",
        description = "A small speaker with a full sound. It is made for a shelf or a picnic.",
        categoryId = "audio",
        priceMinor = 8900,
        currency = "USD",
        rating = 4.3,
        reviewCount = 275,
        imageKey = "speaker_clay",
        highlights = listOf("14 hour battery", "Water resistant", "Pairs in stereo"),
        compareAtMinor = 10900,
    ).soldIn(colors = mapOf("Clay" to "speaker_clay", "Forest" to "speaker_forest")),
    ProductDto(
        id = "sku-13",
        title = "Perch Stool",
        description = "A three-legged stool that works as a seat or a side table.",
        categoryId = "living",
        priceMinor = 9800,
        currency = "USD",
        rating = 4.5,
        reviewCount = 74,
        imageKey = "stool_oak",
        highlights = listOf("Solid oak", "Holds 120 kg"),
    ).soldIn(
        colors = mapOf("Oak" to "stool_oak", "Ink" to "stool_ink"),
        sizes = listOf(Size("45 cm", 9800), Size("65 cm", 12900)),
    ),
    ProductDto(
        id = "sku-21",
        title = "Sage & Salt Candle",
        description = "A clean, green scent with sea salt and garden sage.",
        categoryId = "living",
        priceMinor = 2600,
        currency = "USD",
        rating = 4.6,
        reviewCount = 317,
        imageKey = "candle_sage",
        highlights = listOf("Soy wax", "45 hour burn", "Reusable glass"),
    ),
)

private class Size(val name: String, val priceMinor: Long, val compareAtMinor: Long? = null)

/** Adds a variant for each color and size. [colors] maps a color to its image. [soldOut] lists color and size pairs. */
private fun ProductDto.soldIn(
    colors: Map<String, String> = emptyMap(),
    sizes: List<Size> = emptyList(),
    soldOut: Set<Pair<String?, String?>> = emptySet(),
): ProductDto {
    val colorChoices = colors.keys.ifEmpty { listOf(null) }
    val sizeChoices = sizes.ifEmpty { listOf(null) }
    return copy(
        options = listOfNotNull(
            OptionDto("Color", colors.keys.toList()).takeIf { colors.isNotEmpty() },
            OptionDto("Size", sizes.map { it.name }).takeIf { sizes.isNotEmpty() },
        ),
        variants = colorChoices.flatMap { color ->
            sizeChoices.map { size ->
                val values = listOfNotNull(color, size?.name)
                VariantDto(
                    id = (listOf(id) + values.map(::slug)).joinToString("-"),
                    values = values,
                    priceMinor = size?.priceMinor ?: priceMinor,
                    imageKey = colors[color] ?: imageKey,
                    compareAtMinor = if (size == null) compareAtMinor else size.compareAtMinor,
                    inStock = (color to size?.name) !in soldOut,
                )
            }
        },
    )
}

private fun slug(value: String): String = value.lowercase().filter { it.isLetterOrDigit() }

private const val USUAL_STOCK = 20

/** Variants with little stock, so the cart and checkout limits can be seen in the running app. */
private val lowStock = mapOf("sku-11-natural-large" to 3, "sku-4-forest" to 2)

/** Fixed levels. Placing an order does not lower them. An id that is not sold has zero. */
internal fun fixtureStock(id: String): Int {
    val inStock = fixtureProducts.any { product ->
        if (product.variants.isEmpty()) product.id == id && product.inStock
        else product.variants.any { it.id == id && it.inStock }
    }
    return if (inStock) lowStock[id] ?: USUAL_STOCK else 0
}
