package dev.imranishaq.commerce.core.database

import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.native.inMemoryDriver
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs on iOS because the native driver is the only SQLite driver the shared tests can open. */
class VariantMigrationTest {
    @Test
    fun `lines from schema two keep their rows and use the product id as variant`() {
        val driver = inMemoryDriver(SchemaTwo)
        driver.execute(null, "INSERT INTO CartLine VALUES ('sku-1', 'Chair', 24900, 'USD', 2, 'chair_sage')", 0)
        driver.execute(null, "INSERT INTO OrderLine VALUES ('order-1', 'sku-4', 'Mug', 1800, 'USD', 3, 'mug')", 0)

        CommerceDatabase.Schema.migrate(driver, 2, CommerceDatabase.Schema.version)

        val queries = CommerceDatabase(driver).commerceQueries
        assertEquals(
            CartLine("sku-1", "sku-1", "Chair", "", 24900, "USD", 2, "chair_sage"),
            queries.selectCart().executeAsOne(),
        )
        assertEquals(
            OrderLine("order-1", "sku-4", "sku-4", "Mug", "", 1800, "USD", 3, "mug"),
            queries.selectOrderLines("order-1").executeAsOne(),
        )
        assertEquals(0, queries.selectCatalog().executeAsList().size)
        driver.close()
    }
}

/** The tables that migration 2 reads, as schema version 2 had them. */
private object SchemaTwo : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long = 2

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
        listOf(
            "CREATE TABLE CatalogProduct (id TEXT NOT NULL PRIMARY KEY)",
            "CREATE TABLE CartLine (productId TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, " +
                "priceMinor INTEGER NOT NULL, currency TEXT NOT NULL, quantity INTEGER NOT NULL, " +
                "imageKey TEXT NOT NULL DEFAULT '')",
            "CREATE TABLE OrderLine (orderId TEXT NOT NULL, productId TEXT NOT NULL, title TEXT NOT NULL, " +
                "priceMinor INTEGER NOT NULL, currency TEXT NOT NULL, quantity INTEGER NOT NULL, " +
                "imageKey TEXT NOT NULL DEFAULT '', PRIMARY KEY (orderId, productId))",
        ).forEach { driver.execute(null, it, 0) }
        return QueryResult.Unit
    }

    override fun migrate(
        driver: SqlDriver,
        oldVersion: Long,
        newVersion: Long,
        vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
}
