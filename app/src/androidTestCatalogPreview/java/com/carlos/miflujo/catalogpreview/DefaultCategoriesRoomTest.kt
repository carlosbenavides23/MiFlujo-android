package com.carlos.miflujo.catalogpreview

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.carlos.miflujo.data.cataloglab.CatalogLabSession
import com.carlos.miflujo.data.category.CategoryCatalogSchema
import com.carlos.miflujo.data.movementcatalog.CATALOG_MOVEMENT_5_6
import com.carlos.miflujo.data.movementcatalog.CatalogMovementDatabase
import com.carlos.miflujo.data.movementcatalog.installMovementRelationshipGuards
import com.carlos.miflujo.domain.category.CatalogIconColor
import com.carlos.miflujo.domain.category.Category
import com.carlos.miflujo.domain.category.CategoryScope
import com.carlos.miflujo.domain.category.LegacyCategoryCatalog
import com.carlos.miflujo.domain.category.ReportGroup
import com.carlos.miflujo.domain.model.CatalogMovementDraft
import com.carlos.miflujo.domain.model.CatalogMovementSelection
import com.carlos.miflujo.domain.model.Currency
import com.carlos.miflujo.domain.model.MovementType
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultCategoriesRoomTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    @get:Rule val migrationHelper = MigrationTestHelper(instrumentation, CatalogMovementDatabase::class.java)

    @Before
    fun requireIsolatedPackage() {
        check(context.packageName == "com.carlos.miflujo.catalogpreview.uitest")
    }

    @Test
    fun freshCatalogHasEightOrdinaryDefaultsWithStableIdentities() = runBlocking {
        val expected = listOf(
            "Alimentación" to "restaurant", "Electricidad" to "electricity", "Agua" to "water",
            "Internet" to "internet", "Transporte" to "directions_bus", "Combustible" to "local_gas_station",
            "Salud" to "medical_services", "Gastos personales" to "shopping_bag",
        )
        suspend fun initialize(): List<Category> {
            val db = open()
            try {
                db.initializeDefaultCategories()
                val session = CatalogLabSession.local(db, restrictLegacySelections = true)
                val rows = session.categories.categories(includeArchived = true)
                val ordinary = rows.map { it.value }.filterNot { it.uuid in LegacyCategoryCatalog.categoryUuids }
                assertEquals(expected, ordinary.map { it.name to it.iconKey })
                assertEquals((0..7).toList(), ordinary.map { it.sortOrder })
                assertTrue(ordinary.all { it.scope == CategoryScope.BOTH && it.reportGroup == ReportGroup.OTHER &&
                    !it.archived && it.iconColor == null })
                assertEquals(8, ordinary.map { it.uuid }.toSet().size)
                assertEquals(4, rows.size - ordinary.size)
                assertEquals(3, db.catalog().allSubcategoriesForSnapshot().size)
                db.initializeDefaultCategories()
                assertEquals(rows, session.categories.categories(includeArchived = true))
                return ordinary.map { it.copy(id = 0) }
            } finally { db.close() }
        }
        assertEquals(initialize(), initialize())
    }

    @Test
    fun migrationPreservesHistoryAndExistingCategoriesAcrossInitializationAndReopen() = runBlocking {
        val name = "defaults-${UUID.randomUUID()}.db"
        val historicalUuid = UUID.randomUUID().toString()
        val customFood = UUID.randomUUID().toString()
        val archivedPersonal = UUID.randomUUID().toString()
        val existingInternet = "39b1d9dc-02df-5767-8368-19689e783779"
        val fixed = LegacyCategoryCatalog.categories[1].uuid
        val water = LegacyCategoryCatalog.subcategories[0].uuid
        try {
            migrationHelper.createDatabase(name, 5).use { old ->
                CategoryCatalogSchema.initialize(old)
                installMovementRelationshipGuards(old)
                // A renamed historical category does not stand in for a new default.
                old.execSQL("UPDATE categories SET name = 'Salud' WHERE id = 2")
                for ((uuid, displayName, archived) in listOf(
                    Triple(customFood, "  ALIMENTACIO\u0301N ", 0),
                    Triple(archivedPersonal, "GASTOS\u00a0  PERSONALES", 1),
                    Triple(existingInternet, "Conexión familiar", 1),
                )) {
                    old.execSQL("""INSERT INTO categories (uuid, name, scope, reportGroup, iconKey, archived, sortOrder,
                        revisionCounter, revisionActorUuid, syncState, iconColor) VALUES (?, ?, 'BOTH', 'OTHER', 'home', ?, 42,
                        7, ?, 'PENDING', 'amber')""", arrayOf<Any>(uuid, displayName, archived, UUID.randomUUID().toString()))
                }
                old.execSQL("""INSERT INTO movements (uuid, type, amount_minor, currency, date_epoch_day, category_id,
                    subcategory_id, detail, created_at_epoch_millis, updated_at_epoch_millis)
                    VALUES (?, 'EXPENSE', 1750, 'DOLLAR', 20000, 2, 1, 'Histórico', 1000, 2000)""", arrayOf(historicalUuid))
            }
            val db = open(name)
            try {
                val session = CatalogLabSession.local(db, restrictLegacySelections = true)
                val rowsBefore = db.catalog().categories(null, true)
                val childrenBefore = db.catalog().allSubcategoriesForSnapshot()
                val movementBefore = db.movements().find(historicalUuid)
                assertFalse(db.defaultInitializations().completed(1))
                db.initializeDefaultCategories()
                assertTrue(db.defaultInitializations().completed(1))
                assertEquals(rowsBefore, db.catalog().categories(null, true).filter { row -> rowsBefore.any { it.id == row.id } })
                assertEquals(childrenBefore, db.catalog().allSubcategoriesForSnapshot())
                assertEquals(movementBefore, db.movements().find(historicalUuid))
                val added = db.catalog().categories(null, true).filter { row -> rowsBefore.none { it.id == row.id } }
                assertEquals(listOf("Electricidad", "Agua", "Transporte", "Combustible", "Salud"), added.map { it.name })
                assertEquals(CatalogMovementSelection(fixed, water), session.movements.find(historicalUuid)?.draft?.selection)
                val food = checkNotNull(session.categories.category(customFood))
                session.categories.updateCategory(food.value.edited(name = "Comidas"), food.revision)
            } finally { db.close() }

            val reopened = open(name)
            try {
                val before = reopened.catalog().categories(null, true)
                reopened.initializeDefaultCategories()
                assertEquals(before, reopened.catalog().categories(null, true))
                assertFalse(before.any { it.name == "Alimentación" })
                assertTrue(before.single { it.uuid == archivedPersonal }.archived)
                assertTrue(before.single { it.uuid == existingInternet }.archived)
                assertEquals("Conexión familiar", before.single { it.uuid == existingInternet }.name)
                val session = CatalogLabSession.local(reopened, restrictLegacySelections = true)
                val historical = checkNotNull(session.movements.find(historicalUuid))
                val edited = session.movements.edit(historical, historical.draft.copy(amountMinor = 2000))
                assertEquals(historical.draft.selection, edited.draft.selection)
                assertEquals(historical.createdAtEpochMillis, edited.createdAtEpochMillis)
                rejectsSelection { session.movements.create(historical.draft) }
                rejectsSelection { session.movements.edit(edited, edited.draft.copy(selection = CatalogMovementSelection(fixed))) }
                val replacement = before.single { it.name == "Agua" }.uuid
                val changed = session.movements.edit(edited, edited.draft.copy(selection = CatalogMovementSelection(replacement)))
                assertNull(changed.draft.selection.subcategoryUuid)
                rejectsSelection { session.movements.edit(changed, historical.draft) }
                assertEquals(changed, session.movements.find(historicalUuid))
            } finally { reopened.close() }
        } finally { context.deleteDatabase(name) }
    }

    @Test
    fun failedInitializationRollsBackAndConcurrentRetryCompletesOnlyOnce() = runBlocking {
        val db = open()
        try {
            val sqlite = db.openHelper.writableDatabase
            sqlite.execSQL("""CREATE TRIGGER fail_default BEFORE INSERT ON categories WHEN NEW.name = 'Agua'
                BEGIN SELECT RAISE(ABORT, 'Test interruption'); END""")
            try {
                db.initializeDefaultCategories()
                fail("Expected failed initialization")
            } catch (_: SQLiteConstraintException) { }
            assertEquals(4, db.catalog().categories(null, true).size)
            assertFalse(db.defaultInitializations().completed(1))
            sqlite.execSQL("DROP TRIGGER fail_default")
            coroutineScope {
                val first = async { db.initializeDefaultCategories() }
                val second = async { db.initializeDefaultCategories() }
                first.await()
                second.await()
            }
            assertEquals(12, db.catalog().categories(null, true).size)
            assertTrue(db.defaultInitializations().completed(1))
        } finally { db.close() }
    }

    @Test
    fun normalEditingArchivingAndRestoringDefaultsPreservesReferences() = runBlocking {
        val db = open()
        try {
            db.initializeDefaultCategories()
            val session = CatalogLabSession.local(db, restrictLegacySelections = true)
            val category = session.categories.categories().single { it.value.name == "Transporte" }
            val draft = CatalogMovementDraft(MovementType.EXPENSE, 1000, Currency.CORDOBA, LocalDate.of(2026, 12, 18),
                CatalogMovementSelection(category.value.uuid))
            val expense = session.movements.create(draft)
            val income = session.movements.create(draft.copy(type = MovementType.INCOME))
            val archived = session.categories.updateCategory(category.value.edited(
                name = "Viajes", iconKey = "home", iconColor = CatalogIconColor.AMBER, archived = true, sortOrder = 20,
            ), category.revision)
            db.initializeDefaultCategories()
            assertEquals(archived, session.categories.category(category.value.uuid))
            assertFalse(session.categories.categories().any { it.value.uuid == category.value.uuid })
            rejectsSelection { session.movements.create(draft) }
            assertEquals(expense.draft.selection, session.movements.edit(expense, draft.copy(detail = "Editado")).draft.selection)
            assertEquals(income, session.movements.find(income.uuid))
            session.categories.updateCategory(archived.value.edited(archived = false), archived.revision)
            assertEquals(draft.selection, session.movements.create(draft).draft.selection)
            val duplicate = session.categories.createCategory(Category(name = "Viajes", scope = CategoryScope.BOTH, reportGroup = ReportGroup.OTHER))
            assertNotEquals(category.value.uuid, duplicate.value.uuid)
            assertNull(session.movements.create(draft.copy(selection = CatalogMovementSelection())).draft.selection.categoryUuid)
        } finally { db.close() }
    }

    private fun open(name: String? = null): CatalogMovementDatabase {
        val builder = if (name == null) Room.inMemoryDatabaseBuilder(context, CatalogMovementDatabase::class.java)
        else Room.databaseBuilder(context, CatalogMovementDatabase::class.java, name)
        return builder.addCallback(CatalogMovementDatabase.initializer).addMigrations(CATALOG_MOVEMENT_5_6).build()
    }

    private suspend fun rejectsSelection(block: suspend () -> Unit) {
        try {
            block()
            fail("Expected rejected category selection")
        } catch (_: IllegalArgumentException) { }
    }
}
