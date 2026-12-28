package com.example.recipes.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.components.IngredientRow
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.SageGreen
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.Terracotta

private val SectionShape = RoundedCornerShape(12.dp)

/**
 * Ingredient checklist with amounts recalculated for the chosen number of servings.
 */
@Composable
fun IngredientsSection(
    uiState: RecipeDetailUiState,
    onServingsChange: (Int) -> Unit,
    onCheckedChange: (ingredientId: Long, isChecked: Boolean) -> Unit,
    onResetChecks: () -> Unit,
    onAddToShoppingList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ingredients = uiState.recipe?.ingredients.orEmpty()
    val hasChecked = uiState.checkedCount > 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Ингредиенты", style = ScriptTitle, color = InkDark)
            Text(
                text = "${uiState.checkedCount}/${uiState.totalIngredientsCount} готово",
                style = ScriptLabel,
                color = InkDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SageGreen.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ServingsStepper(servings = uiState.servings, onServingsChange = onServingsChange)
            if (hasChecked) {
                TextButton(onClick = onResetChecks) {
                    Text(text = "Снять галочки", style = ScriptLabel, color = Terracotta)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SectionShape)
                .background(Color.White)
                .border(1.dp, DottedBorderColor.copy(alpha = 0.6f), SectionShape)
                .padding(vertical = 4.dp)
        ) {
            ingredients.sortedBy { it.orderIndex }.forEach { ingredient ->
                IngredientRow(
                    line = remember(ingredient.text, uiState.servings, uiState.originalServings) {
                        uiState.lineFor(ingredient)
                    },
                    isChecked = ingredient.isChecked,
                    onCheckedChange = { onCheckedChange(ingredient.id, it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OutlinedButton(
            onClick = onAddToShoppingList,
            enabled = uiState.checkedCount < uiState.totalIngredientsCount,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = SectionShape,
            border = BorderStroke(1.5.dp, DottedBorderColor),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Terracotta)
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hasChecked) "Остальное в список покупок" else "В список покупок",
                style = ScriptLabel
            )
        }
    }
}

@Composable
private fun ServingsStepper(servings: Int, onServingsChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onServingsChange(servings - 1) },
            enabled = servings > 1
        ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "Меньше порций")
        }
        Text(text = formatServings(servings), style = ScriptLabel, color = InkDark)
        IconButton(
            onClick = { onServingsChange(servings + 1) },
            enabled = servings < MAX_SERVINGS
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Больше порций")
        }
    }
}
