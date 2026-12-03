package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.StoreSettings
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AhsanFooterSection
import com.example.ui.components.SignInAccountGateCard
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SoftRedBg
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText

@Composable
fun AddMoneyScreen(
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    authError: String?,
    profileState: UiState<UserProfile?>,
    settingsState: UiState<StoreSettings>,
    isSubmitting: Boolean,
    onSignInClick: () -> Unit,
    onSubmitWalletRequest: (subject: String, message: String, onDone: () -> Unit) -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val profile = (profileState as? UiState.Success)?.data
    val walletBalance = profile?.walletBalanceBdt ?: 0L

    val methods = remember(settings) {
        settings.enabledMethods().ifEmpty { listOf(PaymentMethod.BKASH, PaymentMethod.ROCKET) }
    }
    var selectedMethod by remember(methods) { mutableStateOf(methods.first()) }
    var amountText by remember { mutableStateOf("") }
    var senderNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, LightBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = CrimsonRed,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column {
                                    Text(
                                        text = "TOPUP ওয়ালেট ব্যালেন্স",
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal
                                    )
                                    Text(
                                        text = "ভেরিফিকেশনের পর অ্যাডমিন ব্যালেন্স যোগ করেন",
                                        fontSize = 11.sp,
                                        color = MutedText
                                    )
                                }
                            }
                            Text(
                                text = "৳$walletBalance",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonRed
                            )
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, LightBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Add Money (ওয়ালেটে টাকা যোগ করুন)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkCharcoal
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                methods.forEach { method ->
                                    val mColor = when (method) {
                                        PaymentMethod.BKASH -> BkashPink
                                        PaymentMethod.ROCKET -> RocketPurple
                                        PaymentMethod.NAGAD -> NagadOrange
                                    }
                                    FilterChip(
                                        selected = selectedMethod == method,
                                        onClick = { selectedMethod = method },
                                        label = { Text(method.label, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = mColor,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            val number = settings.numberFor(selectedMethod)
                            Surface(
                                color = SoftRedBg,
                                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${selectedMethod.label} Send Money (Personal)",
                                            fontSize = 11.sp,
                                            color = MutedText
                                        )
                                        Text(
                                            text = number,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            copyToClipboard(context, "Number", number)
                                            onCopyFeedback("${selectedMethod.label} নম্বর কপি হয়েছে: $number")
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = CrimsonRed
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = amountText,
                                onValueChange = {
                                    amountText = it.filter { ch -> ch.isDigit() }.take(6)
                                    errorMsg = null
                                },
                                label = { Text("টাকার পরিমাণ (BDT)") },
                                placeholder = { Text("যেমন: 500") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_money_amount_input")
                            )

                            OutlinedTextField(
                                value = senderNumber,
                                onValueChange = {
                                    senderNumber = it.filter { ch -> ch.isDigit() || ch == '+' }.take(20)
                                    errorMsg = null
                                },
                                label = { Text("Sender মোবাইল নম্বর") },
                                placeholder = { Text("017XXXXXXXX") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = trxId,
                                onValueChange = {
                                    trxId = it.trim().take(40)
                                    errorMsg = null
                                },
                                label = { Text("Transaction ID (TrxID)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (!errorMsg.isNullOrBlank()) {
                                Text(errorMsg ?: "", color = CrimsonRed, fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    val amt = amountText.toLongOrNull() ?: 0L
                                    when {
                                        amt < 10 -> errorMsg = "সর্বনিম্ন ১০ টাকা যোগ করা যাবে।"
                                        senderNumber.trim().length < 6 -> errorMsg = "সঠিক Sender নম্বর দিন।"
                                        trxId.trim().length < 4 -> errorMsg = "সঠিক TrxID দিন।"
                                        else -> {
                                            onSubmitWalletRequest(
                                                "Wallet Add Money: ${amt} TK (${selectedMethod.label})",
                                                "Amount: $amt TK | Method: ${selectedMethod.label} | Sender: ${senderNumber.trim()} | TrxID: ${trxId.trim().uppercase()}"
                                            ) {
                                                amountText = ""
                                                senderNumber = ""
                                                trxId = ""
                                            }
                                        }
                                    }
                                },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("add_money_submit_button")
                            ) {
                                Text(
                                    text = if (isSubmitting) "সাবমিট হচ্ছে..." else "Add Money রিকোয়েস্ট পাঠান",
                                    fontWeight = FontWeight.Bold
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
fun MyCodesScreen(
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    authError: String?,
    ordersState: UiState<List<TopUpOrder>>,
    settingsState: UiState<StoreSettings>,
    onSignInClick: () -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val deliveredOrNotes = ((ordersState as? UiState.Success)?.data.orEmpty()).filter {
        it.statusEnum == OrderStatus.DELIVERED || !it.adminNote.isNullOrBlank()
    }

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
                        text = "My Codes & Delivery Notes",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                }

                if (deliveredOrNotes.isEmpty()) {
                    item {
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
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    tint = CrimsonRed,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "এখনো কোনো রিডিম কোড বা ডেলিভারি নোট নেই",
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCharcoal
                                )
                                Text(
                                    text = "আপনার অর্ডার কমপ্লিট হলে বা ভাউচার কোড পাঠানো হলে এখানে দেখা যাবে।",
                                    fontSize = 13.sp,
                                    color = MutedText
                                )
                            }
                        }
                    }
                } else {
                    items(deliveredOrNotes, key = { it.id }) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = order.packageTitle,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal
                                    )
                                    Surface(
                                        color = StatusGreenBg,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = order.statusEnum.label,
                                            color = StatusGreenText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "UID: ${order.playerUid}",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                                if (!order.adminNote.isNullOrBlank()) {
                                    Surface(
                                        color = SoftFieldBg,
                                        border = BorderStroke(1.dp, LightBorder),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = order.adminNote,
                                                fontSize = 13.sp,
                                                color = DarkCharcoal,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    copyToClipboard(context, "Delivery Note", order.adminNote)
                                                    onCopyFeedback("কপি করা হয়েছে")
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy note",
                                                    tint = CrimsonRed,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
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
