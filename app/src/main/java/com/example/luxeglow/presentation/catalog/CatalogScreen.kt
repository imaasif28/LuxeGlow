package com.example.luxeglow.presentation.catalog

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.presentation.util.formatInr

@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel? = if (LocalInspectionMode.current) null else hiltViewModel()
) {
    val state = viewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: CatalogUiState(
        products = listOf(
            CosmeticProduct(
                id = "p1",
                name = "Velvet Matte Lipstick",
                brand = "Aafiya Glam",
                sku = "AG-LIP-01",
                shadeOrVariant = "Ruby Red",
                category = CosmeticCategory.LIPSTICK,
                price = 1299.0,
                stockQuantity = 15,
                lowStockThreshold = 5
            ),
            CosmeticProduct(
                id = "p2",
                name = "Radiance Hydrating Serum",
                brand = "LuxeGlow",
                sku = "LG-SER-01",
                shadeOrVariant = "30ml",
                category = CosmeticCategory.SKINCARE,
                price = 2499.0,
                stockQuantity = 3,
                lowStockThreshold = 5
            )
        )
    )
    var showSalesHistory by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel?.onSearchChange(it) },
                placeholder = { Text("Search lipstick, serum, brand...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showSalesHistory = true }) {
                Icon(Icons.Default.History, contentDescription = "Sales History")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selectedCategory == null,
                onClick = { viewModel?.selectCategory(null) },
                label = { Text("All") }
            )
            CosmeticCategory.entries.forEach { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
                    onClick = { viewModel?.selectCategory(category) },
                    label = { Text(category.displayName) }
                )
            }
        }

        state.message?.let { msg ->
            Surface(
                color = if (state.isError) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel?.clearFeedback() }) {
                        Text("OK")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.products, key = { it.id }) { product ->
                ProductSaleCard(
                    product = product,
                    quantityInCart = state.cart[product.id] ?: 0,
                    onAdd = { viewModel?.addToCart(product) },
                    onRemove = { viewModel?.decrementFromCart(product.id) }
                )
            }
        }

        if (state.cartItemCount > 0) {
            CartCheckoutBar(
                itemCount = state.cartItemCount,
                total = state.cartTotal,
                selectedPayment = state.selectedPaymentMethod,
                onSelectPayment = { viewModel?.selectPaymentMethod(it) },
                onCheckout = { viewModel?.checkout() }
            )
        }
    }

    if (showSalesHistory) {
        AlertDialog(
            onDismissRequest = { showSalesHistory = false },
            title = { Text("Recent Sales") },
            text = {
                if (state.recentSales.isEmpty()) {
                    Text("No sales recorded yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.recentSales.forEach { sale ->
                            Column {
                                Text(
                                    text = "${formatInr(sale.totalAmount)} • ${sale.paymentMethod.displayName}",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${sale.items.sumOf { it.quantity }} item(s) by ${sale.cashierOrBuyerName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSalesHistory = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ProductSaleCard(
    product: CosmeticProduct,
    quantityInCart: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${product.shadeOrVariant} • ${product.category.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatInr(product.price),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            product.isOutOfStock -> "Out of stock"
                            product.isLowStock -> "Only ${product.stockQuantity} left"
                            else -> "${product.stockQuantity} in stock"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.isLowStock) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (quantityInCart == 0) {
                Button(
                    onClick = onAdd,
                    enabled = !product.isOutOfStock
                ) {
                    Text(if (product.isOutOfStock) "Sold Out" else "Add")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = quantityInCart.toString(),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onAdd,
                        enabled = quantityInCart < product.stockQuantity
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }
    }
}

@Composable
private fun CartCheckoutBar(
    itemCount: Int,
    total: Double,
    selectedPayment: PaymentMethod,
    onSelectPayment: (PaymentMethod) -> Unit,
    onCheckout: () -> Unit
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    AssistChip(
                        onClick = { onSelectPayment(method) },
                        label = { Text(method.displayName) },
                        leadingIcon = if (method == selectedPayment) {
                            { Icon(Icons.Default.ShoppingBag, contentDescription = null) }
                        } else null
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$itemCount item(s)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Total: ${formatInr(total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(onClick = onCheckout) {
                    Text("Complete Sale")
                }
            }
        }
    }
}
