package com.example.luxeglow.presentation.alerts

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.luxeglow.domain.model.AlertSeverity
import com.example.luxeglow.domain.model.RestockAlert

@Composable
fun RestockAlertsScreen(viewModel: RestockAlertsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.alerts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "All cosmetic products are well-stocked!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.alerts, key = { it.id }) { alert ->
            RestockAlertCard(
                alert = alert,
                canRestockDirectly = state.canRestockDirectly,
                onAcknowledge = { viewModel.acknowledge(alert.id) },
                onQuickRestock = { viewModel.quickRestock(alert.productId) }
            )
        }
    }
}

@Composable
private fun RestockAlertCard(
    alert: RestockAlert,
    canRestockDirectly: Boolean,
    onAcknowledge: () -> Unit,
    onQuickRestock: () -> Unit
) {
    val isCritical = alert.severity == AlertSeverity.CRITICAL
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isCritical) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCritical) "CRITICAL • OUT OF STOCK" else "LOW STOCK ALERT",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isCritical) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
                if (alert.isAcknowledged) {
                    Text(
                        text = "Acknowledged",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${alert.brand} — ${alert.productName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Remaining: ${alert.currentStock} (Threshold: ${alert.threshold})",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!alert.isAcknowledged) {
                    OutlinedButton(onClick = onAcknowledge) {
                        Text("Acknowledge")
                    }
                }
                if (canRestockDirectly) {
                    Button(onClick = onQuickRestock) {
                        Text("Restock +10")
                    }
                }
            }
        }
    }
}
