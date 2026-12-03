package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OrderStatus
import com.example.data.StoreSettings
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.ui.components.AhsanFooterSection
import com.example.ui.components.SignInAccountGateCard
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberText
import com.example.ui.theme.StatusBlueBg
import com.example.ui.theme.StatusBlueText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedText
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrdersScreen(
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    authError: String?,
    ordersState: UiState<List<TopUpOrder>>,
    settingsState: UiState<StoreSettings>,
    onSignInClick: () -> Unit,
    onCancelOrder: (String) -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    var selectedStatus by remember { mutableStateOf<OrderStatus?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isSignedIn) {
                item {
                    SignInAccountGateCard(
                        isSigningIn = isSigningIn,
                        authError = authError,
                        onSignInClick = onSignInClick,
                        onTrackGuestOrderClick = onOpenSupportDialog
                    )
                }
            } else {
                item {
                    Text(
                        text = "My Orders",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = Color.White
                            )
                        )
                        OrderStatus.entries.forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(status.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonRed,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                when (ordersState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = StatusRedBg),
                                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ordersState.message,
                                    color = StatusRedText,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        val filtered = ordersState.data.filter { order ->
                            selectedStatus == null || order.statusEnum == selectedStatus
                        }
                        if (filtered.isEmpty()) {
                            item { EmptyOrdersLightCard() }
                        } else {
                            items(filtered, key = { it.id }) { order ->
                                OrderCardLight(
                                    order = order,
                                    onCancelOrder = { onCancelOrder(order.id) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                AhsanFooterSection(
                    supportEmail = settings.supportEmail,
                    storeName = settings.storeName,
                    taglineBn = settings.taglineBn,
                    logoUrl = settings.logoUrl,
                    onComplaintClick = onOpenSupportDialog,
                    onCopyEmail = onCopyFeedback,
                    onInfoItemClick = onOpenInfoModal
                )
            }
        }
    }
}

@Composable
private fun OrderCardLight(
    order: TopUpOrder,
    onCancelOrder: () -> Unit
) {
    val (badgeBg, badgeText) = when (order.statusEnum) {
        OrderStatus.PENDING -> StatusAmberBg to StatusAmberText
        OrderStatus.PROCESSING -> StatusBlueBg to StatusBlueText
        OrderStatus.DELIVERED -> StatusGreenBg to StatusGreenText
        OrderStatus.REJECTED, OrderStatus.CANCELLED -> StatusRedBg to StatusRedText
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val displayTime = (order.updatedAt ?: order.createdAt ?: Timestamp.now()).toDate()

    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.packageTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                    Text(
                        text = dateFormatter.format(displayTime),
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = order.statusEnum.label,
                        fontSize = 11.sp,
                        color = badgeText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = LightBorder)

            OrderDetailRowLight(label = "Free Fire UID", value = order.playerUid)
            OrderDetailRowLight(
                label = "Payment",
                value = "${order.paymentMethodEnum.label} • ${order.priceBdt} TK"
            )
            OrderDetailRowLight(label = "Sender", value = order.senderNumber)
            OrderDetailRowLight(label = "TrxID", value = order.transactionId)

            if (!order.adminNote.isNullOrBlank()) {
                Surface(
                    color = SoftFieldBg,
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Admin Note: ${order.adminNote}",
                        fontSize = 12.sp,
                        color = DarkCharcoal,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (order.statusEnum == OrderStatus.PENDING) {
                OutlinedButton(
                    onClick = onCancelOrder,
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("cancel_order_button_${order.id}")
                ) {
                    Text(
                        text = stringResource(R.string.cancel_order_button),
                        color = CrimsonRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderDetailRowLight(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = MutedText)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
    }
}

@Composable
private fun EmptyOrdersLightCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                tint = CrimsonRed,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "এখনো কোনো অর্ডার নেই",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkCharcoal
            )
            Text(
                text = "হোম পেজ থেকে আপনার পছন্দের প্যাকেজ সিলেক্ট করে অর্ডার করুন।",
                fontSize = 13.sp,
                color = MutedText
            )
        }
    }
}
