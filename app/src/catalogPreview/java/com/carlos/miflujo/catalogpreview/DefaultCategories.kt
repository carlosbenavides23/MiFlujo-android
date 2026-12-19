package com.carlos.miflujo.catalogpreview

import androidx.room.withTransaction
import com.carlos.miflujo.data.category.RoomCategoryRepository
import com.carlos.miflujo.data.movementcatalog.CatalogDefaultInitialization
import com.carlos.miflujo.data.movementcatalog.CatalogMovementDatabase
import com.carlos.miflujo.domain.category.Category
import com.carlos.miflujo.domain.category.CategoryScope
import com.carlos.miflujo.domain.category.LegacyCategoryCatalog
import com.carlos.miflujo.domain.category.ReportGroup
import java.text.Normalizer
import java.util.Locale

private const val DEFAULT_CATEGORIES_VERSION = 1

// Portable identities are fixed independently of the editable display names.
private val defaultCategories = listOf(
    Triple("2fd9a0e8-6a01-5b5a-96c1-577cb16dd9cd", "Alimentación", "restaurant"),
    Triple("c23fd329-137a-5290-bf8e-e6ba15de9657", "Electricidad", "electricity"),
    Triple("c89b7b2b-b24d-5bcf-b34c-b1d64599a3d9", "Agua", "water"),
    Triple("39b1d9dc-02df-5767-8368-19689e783779", "Internet", "internet"),
    Triple("aeb1a302-2047-5b48-8dcc-51bf67721b86", "Transporte", "directions_bus"),
    Triple("67757692-6aaa-51f3-a81a-0654dee6b7a5", "Combustible", "local_gas_station"),
    Triple("ae8874b3-b5cf-504d-bc89-90d8c3a4a45a", "Salud", "medical_services"),
    Triple("b560b9a2-84bc-54e9-bf9d-c49625f195e1", "Gastos personales", "shopping_bag"),
).mapIndexed { order, (uuid, name, icon) ->
    Category(uuid = uuid, name = name, scope = CategoryScope.BOTH, reportGroup = ReportGroup.OTHER,
        iconKey = icon, sortOrder = order)
}

private val nameWhitespace = Regex("[\\s\\p{Z}]+")

private fun equivalentName(name: String): String = Normalizer.normalize(
    name.replace(nameWhitespace, " ").trim().lowercase(Locale.ROOT), Normalizer.Form.NFC,
)

/** Called before the first preview snapshot. The marker and all insertions share a transaction. */
internal suspend fun CatalogMovementDatabase.initializeDefaultCategories() = withTransaction {
    val initializations = defaultInitializations()
    if (initializations.completed(DEFAULT_CATEGORIES_VERSION)) return@withTransaction

    val repository = RoomCategoryRepository(this@initializeDefaultCategories, catalog())
    val existing = repository.categories(includeArchived = true).map { it.value }
    val identities = existing.mapTo(mutableSetOf()) { it.uuid }
    val names = existing.filterNot { it.uuid in LegacyCategoryCatalog.categoryUuids }
        .mapTo(mutableSetOf()) { equivalentName(it.name) }

    for (category in defaultCategories) {
        if (category.uuid in identities || equivalentName(category.name) in names) continue
        check(repository.subcategory(category.uuid) == null) { "Default category UUID belongs to a subcategory" }
        repository.createCategory(category)
    }
    initializations.complete(CatalogDefaultInitialization(DEFAULT_CATEGORIES_VERSION))
}
