package com.somou.app.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.somou.app.domain.model.TripSummary
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.ui.components.ConfirmActionDialog
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.theme.TabularAmountStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val brLocale = Locale.forLanguageTag("pt-BR")

@Composable
fun HistoryScreen(
    trips: List<TripSummary>,
    onBack: () -> Unit,
    onOpenTrip: (Long) -> Unit,
    onDeleteTrip: (Long) -> Unit
) {
    val colors = SomouThemeTokens.colors
    var tripToDelete by remember { mutableStateOf<TripSummary?>(null) }

    Scaffold(
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Histórico de feiras",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            if (trips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = colors.textSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Nenhuma feira salva ainda",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ao iniciar uma nova feira, a anterior aparece aqui automaticamente para consulta.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(trips, key = { it.id }) { trip ->
                        HistoryTripCard(
                            trip = trip,
                            onClick = { onOpenTrip(trip.id) },
                            onDelete = { tripToDelete = trip }
                        )
                    }
                }
            }
        }
    }

    tripToDelete?.let { trip ->
        ConfirmActionDialog(
            title = "Apagar feira?",
            message = "A feira de ${formatTripDate(trip.closedAt)} (${CurrencyFormatter.formatCents(trip.totalCents)}) será removida permanentemente do histórico.",
            confirmLabel = "Apagar",
            isDestructive = true,
            onDismiss = { tripToDelete = null },
            onConfirm = {
                tripToDelete = null
                onDeleteTrip(trip.id)
            }
        )
    }
}

@Composable
private fun HistoryTripCard(
    trip: TripSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatTripDate(trip.closedAt),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${trip.totalUnits} ${if (trip.totalUnits == 1) "unidade" else "unidades"} • ${trip.itemCount} ${if (trip.itemCount == 1) "lançamento" else "lançamentos"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Text(
                text = CurrencyFormatter.formatCents(trip.totalCents),
                style = TabularAmountStyle.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Apagar feira",
                    tint = colors.danger,
                    modifier = Modifier.size(20.dp)
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

internal fun formatTripDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd 'de' MMM, yyyy • HH:mm", brLocale)
    return formatter.format(Date(timestampMillis))
}
