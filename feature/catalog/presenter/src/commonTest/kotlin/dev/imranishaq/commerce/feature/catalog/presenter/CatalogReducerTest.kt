package dev.imranishaq.commerce.feature.catalog.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import dev.imranishaq.commerce.feature.catalog.model.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogReducerTest {
    private val lamp = CatalogItem(ProductId("a"), "Lamp", Money(100, "USD"), discountPercent = 10)
    private val chair = CatalogItem(ProductId("b"), "Chair", Money(200, "USD"), featured = true)
    private val content = CatalogState(items = listOf(chair, lamp), hasMore = true, phase = ScreenPhase.Content)

    private fun reduce(state: CatalogState, intent: CatalogIntent) = catalogReducer.reduce(state, intent)

    @Test
    fun `a refresh loads missing categories`() {
        val commands = catalogReducer.reduce(CatalogState(), CatalogIntent.Refresh).commands
        assertEquals(true, CatalogCommand.LoadCategories in commands)
        val known = CatalogState(categories = listOf(ProductCategory("8", "Tops")))
        assertEquals(1, catalogReducer.reduce(known, CatalogIntent.Refresh).commands.size)
    }

    @Test
    fun `returning to the catalog keeps loaded pages`() {
        val result = reduce(content, CatalogIntent.Appear)
        assertEquals(content, result.state)
        assertTrue(result.commands.isEmpty())
    }

    @Test
    fun `next page is appended and requested once`() {
        val loading = reduce(content, CatalogIntent.LoadMore)
        assertEquals(CatalogCommand.Load(2, CatalogFilter()), loading.commands.single())
        assertTrue(reduce(loading.state, CatalogIntent.LoadMore).commands.isEmpty())
        val stool = lamp.copy(id = ProductId("c"))
        val page = CatalogPage(2, listOf(stool), hasMore = false)
        val loaded = reduce(loading.state, CatalogIntent.Loaded(CatalogFilter(), page)).state
        assertEquals(listOf(chair, lamp, stool), loaded.items)
    }

    @Test
    fun `a result for an older filter is ignored`() {
        val searching = reduce(content, CatalogIntent.QueryChanged("mug")).state
        val stale = CatalogIntent.Loaded(CatalogFilter(), CatalogPage(1, listOf(lamp), hasMore = false))
        assertEquals(searching, reduce(searching, stale).state)
    }

    @Test
    fun `featured and deals show only without a filter`() {
        assertEquals(chair, content.featured)
        assertEquals(listOf(lamp), content.deals)
        val filtered = content.copy(filter = CatalogFilter(categoryId = "lighting"))
        assertNull(filtered.featured)
        assertTrue(filtered.deals.isEmpty())
    }

    @Test
    fun `a failed refresh keeps the current rows`() {
        val refreshing = reduce(content, CatalogIntent.Refresh).state
        val failed = reduce(refreshing, CatalogIntent.Failed(CatalogFilter(), AppError.Offline)).state
        assertEquals(content.items, failed.items)
        assertEquals(ScreenPhase.Content, failed.phase)
    }
}
