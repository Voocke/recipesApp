package com.example.recipes.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.components.IngredientRow
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.accentColor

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
                    .background(accentColor.copy(alpha = 0.18f))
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
                    Text(text = "Снять галочки", style = ScriptLabel, color = accentColor)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SectionShape)
                .background(BakedMilk)
                .border(1.dp, DottedBorderColor, SectionShape)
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
    }
}

@Composable
private fun ServingsStepper(servings: Int, onServingsChange: (Int) -> Unit) {
    val buttonColors = IconButtonDefaults.iconButtonColors(contentColor = InkDark)
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onServingsChange(servings - 1) },
            enabled = servings > 1,
            colors = buttonColors
        ) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = "Меньше порций")
        }
        Text(text = formatServings(servings), style = ScriptLabel, color = InkDark)
        IconButton(
            onClick = { onServingsChange(servings + 1) },
            enabled = servings < MAX_SERVINGS,
            colors = buttonColors
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Больше порций")
        }
    }
}
