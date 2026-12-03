package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderStatus
import com.example.data.StoreCategory
import com.example.data.SupportTicket
import com.example.data.TicketStatus
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.UiState
import com.example.data.UserProfile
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

@Composable
internal fun AdminPackagesTab(
    packagesState: UiState<List<TopUpPackage>>,
    categories: List<StoreCategory>,
    isSubmitting: Boolean,
    onPublishStarterCatalog: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (TopUpPackage) -> Unit,
    onDeleteClick: (TopUpPackage) -> Unit
) {
    var filterCatId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("টপ-আপ প্যাকেজ ও দাম", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkCharcoal)
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("admin_add_package_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Package", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterCatId == null,
                    onClick = { filterCatId = null },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonRed,
                        selectedLabelColor = Color.White
                    )
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = filterCatId == cat.id,
                        onClick = { filterCatId = cat.id },
                        label = { Text(cat.title, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        when (packagesState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = StatusRedBg)) {
                        Text(packagesState.message, color = StatusRedText, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            is UiState.Success -> {
                val filtered = packagesState.data.filter { pkg ->
                    filterCatId == null || pkg.matchesCategory(filterCatId!!)
                }
                if (filtered.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = StatusAmberBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("কোনো প্যাকেজ পাওয়া যায়নি।", color = StatusAmberText, fontWeight = FontWeight.SemiBold)
                                Button(
                                    onClick = onPublishStarterCatalog,
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                                ) {
                                    Text("Publish Starter Packages")
                                }
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { pkg ->
                        val catTitle = categories.firstOrNull { pkg.matchesCategory(it.id) }?.title ?: pkg.category
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(pkg.title, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                                    Text("$catTitle • ${pkg.diamondsCount} Diamond", fontSize = 11.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${pkg.priceBdt} TK", fontWeight = FontWeight.Bold, color = CrimsonRed, fontSize = 13.sp)
                                        if (!pkg.active) {
                                            Text("(Hidden)", fontSize = 11.sp, color = StatusRedText)
                                        }
                                    }
                                }
                                IconButton(onClick = { onEditClick(pkg) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = DarkCharcoal)
                                }
                                IconButton(onClick = { onDeleteClick(pkg) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PackageEditorDialog(
    initial: TopUpPackage?,
    categories: List<StoreCategory>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        categoryId: String,
        diamondsCount: Long,
        bonusLabel: String?,
        priceBdt: Long,
        active: Boolean,
        sortOrder: Long,
        description: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var categoryId by remember {
        mutableStateOf(initial?.category ?: categories.firstOrNull()?.id ?: "FF_BD_SERVER")
    }
    var diamondsText by remember { mutableStateOf((initial?.diamondsCount ?: 100L).toString()) }
    var priceText by remember { mutableStateOf((initial?.priceBdt ?: 0L).let { if (it == 0L) "" else it.toString() }) }
    var bonusLabel by remember { mutableStateOf(initial?.bonusLabel.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((initial?.sortOrder ?: 1L).toString()) }
    var description by remember { mutableStateOf(initial?.description ?: "AHSAN TOPUP BD থেকে দ্রুত ডেলিভারি।") }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "নতুন প্যাকেজ যোগ করুন" else "প্যাকেজ এডিট করুন",
                fontWeight = FontWeight.Bold,
                color = DarkCharcoal
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ক্যাটাগরি সিলেক্ট করুন:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MutedText)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            label = { Text(cat.title, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80); errorMsg = null },
                    label = { Text("Package Title (যেমন: 115 Diamond)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { c -> c.isDigit() }.take(6); errorMsg = null },
                        label = { Text("Price (TK)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = diamondsText,
                        onValueChange = { diamondsText = it.filter { c -> c.isDigit() }.take(7) },
                        label = { Text("Diamonds") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bonusLabel,
                        onValueChange = { bonusLabel = it.take(40) },
                        label = { Text("Tag (Popular)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Order") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text("Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Active (Customer দেখতে পাবে)", fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg ?: "", color = CrimsonRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    when {
                        title.trim().length < 2 -> errorMsg = "সঠিক প্যাকেজ নাম দিন।"
                        price <= 0L -> errorMsg = "দাম ১ টাকা বা তার বেশি হতে হবে।"
                        else -> onSave(
                            title,
                            categoryId,
                            diamondsText.toLongOrNull() ?: 0L,
                            bonusLabel.trim().takeIf { it.isNotEmpty() },
                            price,
                            active,
                            sortOrderText.toLongOrNull() ?: 1L,
                            description
                        )
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
internal fun AdminOrdersTab(
    ordersState: UiState<List<TopUpOrder>>,
    isSubmitting: Boolean,
    onUpdateOrderStatus: (orderId: String, status: OrderStatus, adminNote: String?, onDone: () -> Unit) -> Unit
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    var actionTarget by remember { mutableStateOf<Pair<TopUpOrder, OrderStatus>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonRed, selectedLabelColor = Color.White)
                )
                OrderStatus.entries.forEach { st ->
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = { Text(st.name) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonRed, selectedLabelColor = Color.White)
                    )
                }
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = StatusRedBg)) {
                        Text(ordersState.message, color = StatusRedText, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            is UiState.Success -> {
                val filtered = ordersState.data.filter { statusFilter == null || it.statusEnum == statusFilter }
                if (filtered.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardWhite), border = BorderStroke(1.dp, LightBorder), modifier = Modifier.fillMaxWidth()) {
                            Text("কোনো অর্ডার পাওয়া যায়নি।", modifier = Modifier.padding(16.dp), color = MutedText)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { order ->
                        val (bg, fg) = when (order.statusEnum) {
                            OrderStatus.PENDING -> StatusAmberBg to StatusAmberText
                            OrderStatus.PROCESSING -> StatusBlueBg to StatusBlueText
                            OrderStatus.DELIVERED -> StatusGreenBg to StatusGreenText
                            OrderStatus.REJECTED, OrderStatus.CANCELLED -> StatusRedBg to StatusRedText
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${order.packageTitle} • ${order.priceBdt} TK", fontWeight = FontWeight.Bold, color = DarkCharcoal, modifier = Modifier.weight(1f))
                                    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
                                        Text(order.statusEnum.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                                Text("Customer: ${order.userName} (${order.userEmail})", fontSize = 12.sp, color = MutedText)
                                Text("UID: ${order.playerUid} | ${order.paymentMethodEnum.label}: ${order.senderNumber} | Trx: ${order.transactionId}", fontSize = 12.sp, color = DarkCharcoal)
                                if (!order.adminNote.isNullOrBlank()) {
                                    Text("Note: ${order.adminNote}", fontSize = 12.sp, color = StatusGreenText, fontWeight = FontWeight.SemiBold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { onUpdateOrderStatus(order.id, OrderStatus.PROCESSING, order.adminNote) {} },
                                        enabled = !isSubmitting,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Process", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { actionTarget = order to OrderStatus.DELIVERED },
                                        enabled = !isSubmitting,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Complete", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { actionTarget = order to OrderStatus.REJECTED },
                                        enabled = !isSubmitting,
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    actionTarget?.let { (order, newStatus) ->
        var note by remember { mutableStateOf(order.adminNote.orEmpty()) }
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            containerColor = CardWhite,
            title = {
                Text(
                    if (newStatus == OrderStatus.DELIVERED) "Order Complete করুন" else "Order Reject করুন",
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${order.packageTitle} • UID: ${order.playerUid}", fontSize = 12.sp, color = MutedText)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = {
                            Text(if (newStatus == OrderStatus.DELIVERED) "Delivery Note / Redeem Code (Optional)" else "Reject কারণ লিখুন")
                        },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateOrderStatus(order.id, newStatus, note.trim().takeIf { it.isNotEmpty() }) {
                            actionTarget = null
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { actionTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
internal fun AdminUsersAndTicketsTab(
    usersState: UiState<List<UserProfile>>,
    ticketsState: UiState<List<SupportTicket>>,
    isSubmitting: Boolean,
    onUpdateUserWallet: (userId: String, newBalance: Long, onDone: () -> Unit) -> Unit,
    onReplyTicket: (ticketId: String, status: TicketStatus, adminReply: String, onDone: () -> Unit) -> Unit
) {
    var editingWalletUser by remember { mutableStateOf<UserProfile?>(null) }
    var replyingTicket by remember { mutableStateOf<SupportTicket?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("কাস্টমার ওয়ালেট ব্যালেন্স", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkCharcoal)
        }

        when (usersState) {
            is UiState.Loading -> item { CircularProgressIndicator(color = CrimsonRed) }
            is UiState.Error -> item { Text(usersState.message, color = StatusRedText) }
            is UiState.Success -> {
                if (usersState.data.isEmpty()) {
                    item { Text("এখনো কোনো ইউজার নেই।", color = MutedText, fontSize = 13.sp) }
                } else {
                    items(usersState.data, key = { "u_${it.id}" }) { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName.ifBlank { "Customer" }, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                                    Text(user.email, fontSize = 11.sp, color = MutedText)
                                    Text("Wallet: ৳${user.walletBalanceBdt}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CrimsonRed)
                                }
                                OutlinedButton(onClick = { editingWalletUser = user }) {
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit ৳", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = LightBorder, modifier = Modifier.padding(vertical = 4.dp))
            Text("Add Money ও সাপোর্ট টিকেট", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkCharcoal)
        }

        when (ticketsState) {
            is UiState.Loading -> item { CircularProgressIndicator(color = CrimsonRed) }
            is UiState.Error -> item { Text(ticketsState.message, color = StatusRedText) }
            is UiState.Success -> {
                if (ticketsState.data.isEmpty()) {
                    item { Text("কোনো টিকেট পাওয়া যায়নি।", color = MutedText, fontSize = 13.sp) }
                } else {
                    items(ticketsState.data, key = { "t_${it.id}" }) { ticket ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ticket.subject, fontWeight = FontWeight.Bold, color = DarkCharcoal, modifier = Modifier.weight(1f))
                                    Surface(color = SoftFieldBg, shape = RoundedCornerShape(999.dp)) {
                                        Text(ticket.statusEnum.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                                Text("From: ${ticket.userName}", fontSize = 11.sp, color = MutedText)
                                Text(ticket.message, fontSize = 12.sp, color = DarkCharcoal)
                                if (!ticket.adminReply.isNullOrBlank()) {
                                    Text("Reply: ${ticket.adminReply}", fontSize = 12.sp, color = StatusGreenText, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(onClick = { replyingTicket = ticket }) {
                                    Icon(Icons.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reply / Resolve", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingWalletUser?.let { user ->
        var balanceText by remember { mutableStateOf(user.walletBalanceBdt.toString()) }
        AlertDialog(
            onDismissRequest = { editingWalletUser = null },
            containerColor = CardWhite,
            title = { Text("ওয়ালেট ব্যালেন্স আপডেট", fontWeight = FontWeight.Bold, color = DarkCharcoal) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${user.displayName} (${user.email})", fontSize = 12.sp, color = MutedText)
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { balanceText = it.filter { c -> c.isDigit() }.take(8) },
                        label = { Text("নতুন ব্যালেন্স (BDT ৳)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bal = balanceText.toLongOrNull() ?: 0L
                        onUpdateUserWallet(user.userId.ifBlank { user.id }, bal) {
                            editingWalletUser = null
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { editingWalletUser = null }) { Text("Cancel") }
            }
        )
    }

    replyingTicket?.let { ticket ->
        var replyText by remember { mutableStateOf(ticket.adminReply.orEmpty()) }
        var nextStatus by remember { mutableStateOf(TicketStatus.REPLIED) }
        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            containerColor = CardWhite,
            title = { Text("টিকেট রিপ্লাই", fontWeight = FontWeight.Bold, color = DarkCharcoal) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ticket.subject, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(TicketStatus.REPLIED, TicketStatus.CLOSED).forEach { st ->
                            FilterChip(
                                selected = nextStatus == st,
                                onClick = { nextStatus = st },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonRed, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it.take(1000) },
                        label = { Text("Admin Reply") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReplyTicket(ticket.id, nextStatus, replyText) {
                            replyingTicket = null
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { replyingTicket = null }) { Text("Cancel") }
            }
        )
    }
}
