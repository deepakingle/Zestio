package com.zestio.feature.dietitian.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioTextField
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard as ZestioCardColor
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.dietitian.domain.FoodCategory
import com.zestio.feature.dietitian.domain.FoodItem

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ZestioBackground,
        topBar = { ZestioTopBar(title = "Food Library") }
    ) { paddingValues ->
        if (uiState.isLoading) {
            ZestioLoadingScreen(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ZestioTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearch(it) },
                    label = "Search food",
                    placeholder = "Name, tag (e.g. high-protein)…",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { viewModel.onCategorySelected(null) },
                            label = { Text("All", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ZestioCardColor,
                                labelColor = ZestioTextSecondary,
                                selectedContainerColor = ZestioSecondary.copy(alpha = 0.2f),
                                selectedLabelColor = ZestioSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.selectedCategory == null,
                                borderColor = ZestioBorder,
                                selectedBorderColor = ZestioSecondary
                            )
                        )
                    }
                    items(FoodCategory.entries) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.onCategorySelected(if (uiState.selectedCategory == cat) null else cat) },
                            label = {
                                Text("${cat.emoji} ${cat.display}", style = MaterialTheme.typography.labelMedium)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ZestioCardColor,
                                labelColor = ZestioTextSecondary,
                                selectedContainerColor = ZestioSecondary.copy(alpha = 0.2f),
                                selectedLabelColor = ZestioSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.selectedCategory == cat,
                                borderColor = ZestioBorder,
                                selectedBorderColor = ZestioSecondary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                Text(
                    text = "${uiState.filtered.size} items",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No food items found", color = ZestioTextHint, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(uiState.filtered) { item ->
                    FoodItemCard(
                        item = item,
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodItemCard(item: FoodItem, modifier: Modifier = Modifier) {
    val categoryColor = when (item.category) {
        FoodCategory.PROTEIN -> ZestioSuccess
        FoodCategory.CARBS -> ZestioWarning
        FoodCategory.FAT -> Color(0xFFFF6B6B)
        FoodCategory.VEGETABLE -> Color(0xFF4CAF50)
        FoodCategory.FRUIT -> Color(0xFFFF9800)
        FoodCategory.DAIRY -> ZestioSecondary
        FoodCategory.SUPPLEMENT -> Color(0xFF9C27B0)
        FoodCategory.BEVERAGE -> Color(0xFF00BCD4)
    }

    ZestioCard(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Text(text = item.category.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold, color = ZestioTextPrimary
                        )
                    )
                    CategoryPill(item.category.display, categoryColor)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "per ${item.servingSize}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MacroLabel("${item.caloriesPer100g}", "kcal", categoryColor)
                    MacroLabel("${item.proteinPer100g.toInt()}g", "P", ZestioSuccess)
                    MacroLabel("${item.carbsPer100g.toInt()}g", "C", ZestioWarning)
                    MacroLabel("${item.fatPer100g.toInt()}g", "F", Color(0xFFFF6B6B))
                }
                if (item.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        item.tags.take(3).forEach { tag ->
                            TagChip(tag)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPill(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.15f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color, fontWeight = FontWeight.SemiBold, fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MacroLabel(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 9.sp))
    }
}

@Composable
private fun TagChip(tag: String) {
    Surface(shape = RoundedCornerShape(4.dp), color = ZestioBorder.copy(alpha = 0.5f)) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint, fontSize = 9.sp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
