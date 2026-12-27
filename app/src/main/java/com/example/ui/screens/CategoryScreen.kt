package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.ShoppingCart
import com.example.data.ProductEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.SimpleBackHeader
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.CrimsonPrimary

@Composable
fun CategoryAndSearchScreen(
    state: UrbanGolaUiState,
    initialCategory: String,
    initialQuery: String,
    showSearchFocus: Boolean,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onBuyNow: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var sortMode by remember { mutableStateOf("Featured") }

    val sortOptions = listOf("Featured", "Price: Low", "Price: High", "Best Deals", "In Stock")
    val categoryTabs = remember(state.categories) {
        listOf("All") + state.categories.map { it.name }
    }

    val filteredProducts = remember(state.products, selectedCategory, searchQuery, sortMode) {
        val byCategory = if (selectedCategory == "All") {
            state.products
        } else {
            state.products.filter { it.categoryName.equals(selectedCategory, ignoreCase = true) }
        }
        val byQuery = if (searchQuery.isBlank()) {
            byCategory
        } else {
            val q = searchQuery.trim().lowercase()
            byCategory.filter {
                it.name.lowercase().contains(q) ||
                    it.categoryName.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }
        }
        when (sortMode) {
            "Price: Low" -> byQuery.sortedBy { it.effectivePrice }
            "Price: High" -> byQuery.sortedByDescending { it.effectivePrice }
            "Best Deals" -> byQuery.sortedByDescending { it.discountPercent }
            "In Stock" -> byQuery.filter { it.stock > 0 }
            else -> byQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SimpleBackHeader(
            title = if (showSearchFocus) "Search Products" else if (selectedCategory == "All") "All Categories" else selectedCategory,
            subtitle = "${filteredProducts.size} items available at Urban Gola",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onCartClick) {
                    BadgedBox(
                        badge = {
                            if (state.cartCount > 0) {
                                Badge(containerColor = CrimsonPrimary) {
                                    Text(state.cartCount.toString(), color = Color.White)
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Shopping Cart",
                        )
                    }
                }
            },
        )

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search products, categories…") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("catalog_search_input"),
        )

        // Category pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categoryTabs) { cat ->
                val selected = selectedCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
        }

        // Sort pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(sortOptions) { option ->
                val selected = sortMode == option
                FilterChip(
                    selected = selected,
                    onClick = { sortMode = option },
                    label = { Text(option, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                )
            }
        }

        if (filteredProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.SearchOff,
                title = "No matching products",
                subtitle = "Try clearing your search or choosing a different category.",
                actionLabel = "Show All Products",
                onAction = {
                    searchQuery = ""
                    selectedCategory = "All"
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            val rows = filteredProducts.chunked(2)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(rows.size) { idx ->
                    val pair = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                onCardClick = { onProductClick(product) },
                                onAddToCart = { onAddToCart(product) },
                                onBuyNow = { onBuyNow(product) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
