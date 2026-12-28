package com.example.recipes

import com.example.recipes.data.local.entities.Ingredient
import com.example.recipes.data.local.entities.Recipe
import com.example.recipes.data.local.entities.Tag
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.repository.ShoppingListRepository
import com.example.recipes.domain.IngredientLine
import com.example.recipes.domain.findTimersInStep
import com.example.recipes.domain.matchesSearch
import com.example.recipes.presentation.cooking.CookingTimer
import com.example.recipes.presentation.cooking.formatCountdown
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CookingAndShoppingTest {

    private fun scale(text: String, factor: Double) = IngredientLine.parse(text).scaledBy(factor).text

    private fun quantity(text: String): String? {
        val line = IngredientLine.parse(text)
        return line.quantityRange?.let { line.text.substring(it) }
    }

    @Test
    fun findsQuantityInIngredient() {
        assertEquals("200 г", quantity("200 г муки"))
        assertEquals("200г", quantity("200г муки"))
        assertEquals("200 г", quantity("Мука — 200 г"))
        assertEquals("2 ст. л.", quantity("2 ст. л. сливочного масла"))
        assertEquals("2-3 зубчика", quantity("2-3 зубчика чеснока"))
        assertEquals("50 г", quantity("100% шоколад 50 г"))
        assertNull(quantity("Соль по вкусу"))
        assertNull(quantity("Мука 1 сорт"))
    }

    @Test
    fun scalesQuantityWithCorrectWordForms() {
        assertEquals("400 г муки", scale("200 г муки", 2.0))
        assertEquals("2 стакана молока", scale("1 стакан молока", 2.0))
        assertEquals("5 стаканов молока", scale("1 стакан молока", 5.0))
        assertEquals("1,5 стакана молока", scale("1 стакан молока", 1.5))
        assertEquals("6 яиц", scale("3 яйца", 2.0))
        assertEquals("4–6 зубчиков чеснока", scale("2-3 зубчика чеснока", 2.0))
        assertEquals("1 ч. л. соли", scale("1/2 ч. л. соли", 2.0))
        assertEquals("3000 г муки", scale("1 500 г муки", 2.0))
        assertEquals("Мука — 100 г", scale("Мука — 200 г", 0.5))
    }

    @Test
    fun leavesLineUnchangedWhenThereIsNothingToScale() {
        assertEquals("Соль по вкусу", scale("Соль по вкусу", 3.0))
        assertEquals("1/2 ч. л. соли", scale("1/2 ч. л. соли", 1.0))
    }

    @Test
    fun shoppingListSumsSameProducts() = runTest {
        val dao = FakeShoppingDao()
        val shoppingList = ShoppingListRepository(dao)

        shoppingList.add(listOf("200 г муки", "Соль", "3 яйца"))
        shoppingList.add(listOf("300 г муки", "соль", "1 стакан муки"))

        assertEquals(
            listOf("500 г муки", "Соль", "3 яйца", "1 стакан муки"),
            dao.getUnchecked().map { it.text }
        )
    }

    @Test
    fun shoppingListDoesNotAddToBoughtProducts() = runTest {
        val dao = FakeShoppingDao()
        val shoppingList = ShoppingListRepository(dao)
        shoppingList.add(listOf("200 г муки"))
        shoppingList.setChecked(dao.getUnchecked().single(), true)

        shoppingList.add(listOf("300 г муки"))

        assertEquals(listOf("300 г муки"), dao.getUnchecked().map { it.text })
    }

    @Test
    fun findsTimersInStep() {
        assertEquals(listOf(600), findTimersInStep("Варите 10-15 минут"))
        assertEquals(listOf(5400), findTimersInStep("Запекайте 1 час 30 минут"))
        assertEquals(listOf(300, 30), findTimersInStep("Тушите 5 мин, затем взбивайте 30 секунд."))
        assertEquals(emptyList<Int>(), findTimersInStep("Разогрейте духовку до 180 градусов"))
    }

    @Test
    fun timerCanBePausedAndExtended() {
        val timer = CookingTimer(id = 1L, stepNumber = 1, endsAt = 10_000L)
        assertEquals(4_000L, timer.millisLeft(now = 6_000L))
        assertEquals(0L, timer.millisLeft(now = 20_000L))

        val paused = timer.togglePause(now = 6_000L)
        assertEquals(4_000L, paused.millisLeft(now = 50_000L))
        assertEquals(54_000L, paused.togglePause(now = 50_000L).endsAt)

        assertEquals(60_000L, timer.plusMinute(now = 20_000L).millisLeft(now = 20_000L))
    }

    @Test
    fun formatsCountdown() {
        assertEquals("9:59", formatCountdown(599_000L))
        assertEquals("0:01", formatCountdown(1L))
        assertEquals("1:05:00", formatCountdown(3_900_000L))
    }

    @Test
    fun searchLooksInIngredientsAndTags() {
        val recipe = RecipeFullDetails(
            recipe = Recipe(title = "Паста", category = "Горячее"),
            ingredients = listOf(Ingredient(text = "500 г курицы"), Ingredient(text = "Сливки")),
            tags = listOf(Tag(name = "Итальянская"))
        )
        assertTrue(recipe.matchesSearch(""))
        assertTrue(recipe.matchesSearch("курица"))
        assertTrue(recipe.matchesSearch("паста, сливки"))
        assertTrue(recipe.matchesSearch("итальян"))
        assertFalse(recipe.matchesSearch("паста грибы"))
    }
}
