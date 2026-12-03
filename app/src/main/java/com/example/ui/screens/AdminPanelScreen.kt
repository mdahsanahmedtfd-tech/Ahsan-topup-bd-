package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OrderStatus
import com.example.data.StarterCatalog
import com.example.data.StoreCategory
import com.example.data.StoreSettings
import com.example.data.SupportTicket
import com.example.data.TicketStatus
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CategoryThumbnailArtwork
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SoftRedBg
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedText
import com.google.firebase.Timestamp

private enum class AdminTab(val title: String, val icon: ImageVector) {
    BRANDING("Branding", Icons.Filled.Palette),
    CATEGORIES("Categories", Icons.Filled.Category),
    PACKAGES("Packages", Icons.Filled.Inventory2),
    ORDERS("Orders", Icons.Filled.ReceiptLong),
    USERS_TICKETS("Users & Tickets", Icons.Filled.People)
}

@Composable
fun AdminPanelScreen(
    settingsState: UiState<StoreSettings>,
    categoriesState: UiState<List<StoreCategory>>,
    packagesState: UiState<List<TopUpPackage>>,
    ordersState: UiState<List<TopUpOrder>>,
    usersState: UiState<List<UserProfile>>,
    ticketsState: UiState<List<SupportTicket>>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onPublishStarterCatalog: () -> Unit,
    onSaveSettings: (StoreSettings) -> Unit,
    onUpsertCategory: (
        existingId: String?,
        title: String,
        bannerLabel: String,
        subtitleTag: String,
        deliveryBadge: String,
        serverType: String,
        imageUrl: String?,
        active: Boolean,
        sortOrder: Long,
        existingCreatedAt: Timestamp?,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onUpsertPackage: (
        existingId: String?,
        title: String,
        categoryId: String,
        diamondsCount: Long,
        bonusLabel: String?,
        priceBdt: Long,
        active: Boolean,
        sortOrder: Long,
        description: String,
        existingCreatedAt: Timestamp?,
        onDone: () -> Unit
    ) -> Unit,
    onDeletePackage: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: OrderStatus, adminNote: String?, onDone: () -> Unit) -> Unit,
    onUpdateUserWallet: (userId: String, newBalance: Long, onDone: () -> Unit) -> Unit,
    onReplyTicket: (ticketId: String, status: TicketStatus, adminReply: String, onDone: () -> Unit) -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(AdminTab.BRANDING) }
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val liveCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val effectiveCategories = if (liveCategories.isNotEmpty()) liveCategories else StarterCatalog.categories

    var editingCategory by remember { mutableStateOf<StoreCategory?>(null) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var deletingCategory by remember { mutableStateOf<StoreCategory?>(null) }

    var editingPackage by remember { mutableStateOf<TopUpPackage?>(null) }
    var showNewPackageDialog by remember { mutableStateOf(false) }
    var deletingPackage by remember { mutableStateOf<TopUpPackage?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = DarkCharcoal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = CrimsonRed
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AHSAN TOPUP BD — Admin Panel",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ক্যাটাগরি, লোগো, ব্যানার, প্যাকেজ ও অর্ডার ম্যানেজ করুন",
                            color = Color(0xFFD1D5DB),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            leadingIcon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF1F2937),
                                labelColor = Color(0xFFE5E7EB),
                                iconColor = Color(0xFFE5E7EB),
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            border = null,
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (activeTab) {
                AdminTab.BRANDING -> AdminBrandingSettingsTab(
                    settings = settings,
                    isSubmitting = isSubmitting,
                    onSaveSettings = onSaveSettings,
                    onPublishStarterCatalog = onPublishStarterCatalog
                )

                AdminTab.CATEGORIES -> AdminCategoriesTab(
                    categoriesState = categoriesState,
                    isSubmitting = isSubmitting,
                    onPublishStarterCatalog = onPublishStarterCatalog,
                    onAddClick = { showNewCategoryDialog = true },
                    onEditClick = { editingCategory = it },
                    onDeleteClick = { deletingCategory = it }
                )

                AdminTab.PACKAGES -> AdminPackagesTab(
                    packagesState = packagesState,
                    categories = effectiveCategories,
                    isSubmitting = isSubmitting,
                    onPublishStarterCatalog = onPublishStarterCatalog,
                    onAddClick = { showNewPackageDialog = true },
                    onEditClick = { editingPackage = it },
                    onDeleteClick = { deletingPackage = it }
                )

                AdminTab.ORDERS -> AdminOrdersTab(
                    ordersState = ordersState,
                    isSubmitting = isSubmitting,
                    onUpdateOrderStatus = onUpdateOrderStatus
                )

                AdminTab.USERS_TICKETS -> AdminUsersAndTicketsTab(
                    usersState = usersState,
                    ticketsState = ticketsState,
                    isSubmitting = isSubmitting,
                    onUpdateUserWallet = onUpdateUserWallet,
                    onReplyTicket = onReplyTicket
                )
            }
        }
    }

    if (showNewCategoryDialog || editingCategory != null) {
        CategoryEditorDialog(
            initial = editingCategory,
            defaultSortOrder = (liveCategories.maxOfOrNull { it.sortOrder } ?: 6L) + 1L,
            isSubmitting = isSubmitting,
            onDismiss = {
                showNewCategoryDialog = false
                editingCategory = null
            },
            onSave = { title, bannerLabel, subtitleTag, deliveryBadge, serverType, imageUrl, active, sortOrder ->
                val target = editingCategory
                onUpsertCategory(
                    target?.id,
                    title,
                    bannerLabel,
                    subtitleTag,
                    deliveryBadge,
                    serverType,
                    imageUrl,
                    active,
                    sortOrder,
                    target?.createdAt
                ) {
                    showNewCategoryDialog = false
                    editingCategory = null
                }
            }
        )
    }

    deletingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = CardWhite,
            title = { Text("ক্যাটাগরি মুছে ফেলবেন?", fontWeight = FontWeight.Bold, color = DarkCharcoal) },
            text = { Text("\"${cat.title}\" ক্যাটাগরি ডিলিট করলে এটি হোম পেজ থেকে সরে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(cat.id)
                        deletingCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) { Text("Cancel") }
            }
        )
    }

    if (showNewPackageDialog || editingPackage != null) {
        PackageEditorDialog(
            initial = editingPackage,
            categories = effectiveCategories,
            isSubmitting = isSubmitting,
            onDismiss = {
                showNewPackageDialog = false
                editingPackage = null
            },
            onSave = { title, categoryId, diamonds, bonus, price, active, sortOrder, desc ->
                val target = editingPackage
                onUpsertPackage(
                    target?.id,
                    title,
                    categoryId,
                    diamonds,
                    bonus,
                    price,
                    active,
                    sortOrder,
                    desc,
                    target?.createdAt
                ) {
                    showNewPackageDialog = false
                    editingPackage = null
                }
            }
        )
    }

    deletingPackage?.let { pkg ->
        AlertDialog(
            onDismissRequest = { deletingPackage = null },
            containerColor = CardWhite,
            title = { Text("প্যাকেজ মুছে ফেলবেন?", fontWeight = FontWeight.Bold, color = DarkCharcoal) },
            text = { Text("\"${pkg.title}\" (${pkg.priceBdt} TK) প্যাকেজ ডিলিট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePackage(pkg.id)
                        deletingPackage = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingPackage = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminBrandingSettingsTab(
    settings: StoreSettings,
    isSubmitting: Boolean,
    onSaveSettings: (StoreSettings) -> Unit,
    onPublishStarterCatalog: () -> Unit
) {
    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var taglineBn by remember(settings) { mutableStateOf(settings.taglineBn) }
    var logoUrl by remember(settings) { mutableStateOf(settings.logoUrl.orEmpty()) }
    var heroBannerUrl by remember(settings) { mutableStateOf(settings.heroBannerUrl.orEmpty()) }
    var storeNotice by remember(settings) { mutableStateOf(settings.storeNotice) }
    var bkashNumber by remember(settings) { mutableStateOf(settings.bkashNumber) }
    var bkashEnabled by remember(settings) { mutableStateOf(settings.bkashEnabled) }
    var nagadNumber by remember(settings) { mutableStateOf(settings.nagadNumber) }
    var nagadEnabled by remember(settings) { mutableStateOf(settings.nagadEnabled) }
    var rocketNumber by remember(settings) { mutableStateOf(settings.rocketNumber) }
    var rocketEnabled by remember(settings) { mutableStateOf(settings.rocketEnabled) }
    var whatsapp by remember(settings) { mutableStateOf(settings.supportWhatsapp) }
    var supportEmail by remember(settings) { mutableStateOf(settings.supportEmail) }
    var maintenanceMode by remember(settings) { mutableStateOf(settings.maintenanceMode) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    Text("স্টোর ব্র্যান্ডিং, লোগো ও ব্যানার", fontWeight = FontWeight.Bold, color = DarkCharcoal, fontSize = 16.sp)

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it.take(60) },
                        label = { Text("Store Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = taglineBn,
                        onValueChange = { taglineBn = it.take(80) },
                        label = { Text("Tagline (Subtitle Badge)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val previewLogo = logoUrl.trim().takeIf { it.isNotEmpty() }
                        if (previewLogo != null) {
                            AsyncImage(
                                model = previewLogo,
                                contentDescription = "Logo Preview",
                                placeholder = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                                error = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                                contentDescription = "Default Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = logoUrl,
                                onValueChange = { logoUrl = it.take(1000) },
                                label = { Text("Logo Image URL (HTTPS)") },
                                placeholder = { Text("https://... (ফাঁকা রাখলে ডিফল্ট লোগো)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_logo_url_input")
                            )
                        }
                    }

                    if (logoUrl.isNotBlank()) {
                        TextButton(onClick = { logoUrl = "" }) {
                            Text("ডিফল্ট লোগোতে রিসেট করুন", color = CrimsonRed)
                        }
                    }

                    OutlinedTextField(
                        value = heroBannerUrl,
                        onValueChange = { heroBannerUrl = it.take(1000) },
                        label = { Text("Hero Banner URL (HTTPS)") },
                        placeholder = { Text("https://... (ফাঁকা রাখলে ডিফল্ট ব্যানার)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_hero_url_input")
                    )

                    if (heroBannerUrl.isNotBlank()) {
                        TextButton(onClick = { heroBannerUrl = "" }) {
                            Text("ডিফল্ট ব্যানারে রিসেট করুন", color = CrimsonRed)
                        }
                    }

                    OutlinedTextField(
                        value = storeNotice,
                        onValueChange = { storeNotice = it.take(400) },
                        label = { Text("Top Notice Banner Text") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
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
                    Text("পেমেন্ট নম্বর ও সাপোর্ট সেটিংস", fontWeight = FontWeight.Bold, color = DarkCharcoal, fontSize = 16.sp)

                    PaymentGatewayFieldRow("bKash", bkashNumber, bkashEnabled, { bkashNumber = it }, { bkashEnabled = it })
                    PaymentGatewayFieldRow("Nagad", nagadNumber, nagadEnabled, { nagadNumber = it }, { nagadEnabled = it })
                    PaymentGatewayFieldRow("Rocket", rocketNumber, rocketEnabled, { rocketNumber = it }, { rocketEnabled = it })

                    HorizontalDivider(color = LightBorder)

                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it.take(30) },
                        label = { Text("WhatsApp Helpdesk") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supportEmail,
                        onValueChange = { supportEmail = it.take(150) },
                        label = { Text("Support Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Maintenance Mode", fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
                            Text("অন থাকলে হোম পেজে মেইনটেনেন্স সতর্কতা দেখাবে", fontSize = 11.sp, color = MutedText)
                        }
                        Switch(
                            checked = maintenanceMode,
                            onCheckedChange = { maintenanceMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonRed)
                        )
                    }

                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    storeName = storeName,
                                    taglineBn = taglineBn,
                                    logoUrl = logoUrl.trim().takeIf { it.isNotEmpty() },
                                    heroBannerUrl = heroBannerUrl.trim().takeIf { it.isNotEmpty() },
                                    storeNotice = storeNotice,
                                    bkashNumber = bkashNumber,
                                    bkashEnabled = bkashEnabled,
                                    nagadNumber = nagadNumber,
                                    nagadEnabled = nagadEnabled,
                                    rocketNumber = rocketNumber,
                                    rocketEnabled = rocketEnabled,
                                    supportWhatsapp = whatsapp,
                                    supportEmail = supportEmail,
                                    maintenanceMode = maintenanceMode
                                )
                            )
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_settings_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSubmitting) "সেভ হচ্ছে..." else "Save All Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftRedBg),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("স্টার্টার ৬ ক্যাটাগরি ও প্যাকেজ রিসেট / সিঙ্ক", fontWeight = FontWeight.Bold, color = DarkCharcoal)
                    Text("Firestore-এ ৬টি ডিফল্ট ক্যাটাগরি ও ৫৩টি প্যাকেজ পাবলিশ করতে নিচের বাটনে চাপুন।", fontSize = 12.sp, color = MutedText)
                    OutlinedButton(
                        onClick = onPublishStarterCatalog,
                        enabled = !isSubmitting,
                        border = BorderStroke(1.dp, CrimsonRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("admin_seed_catalog_button")
                    ) {
                        Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Publish Starter 6 Categories & Packages", color = CrimsonRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentGatewayFieldRow(
    label: String,
    number: String,
    enabled: Boolean,
    onNumberChange: (String) -> Unit,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = number,
            onValueChange = { onNumberChange(it.take(24)) },
            label = { Text("$label Number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonRed)
        )
    }
}

@Composable
private fun AdminCategoriesTab(
    categoriesState: UiState<List<StoreCategory>>,
    isSubmitting: Boolean,
    onPublishStarterCatalog: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (StoreCategory) -> Unit,
    onDeleteClick: (StoreCategory) -> Unit
) {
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
                Text("স্টোর ক্যাটাগরি সমূহ", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkCharcoal)
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("admin_add_category_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Category", fontWeight = FontWeight.Bold)
                }
            }
        }

        when (categoriesState) {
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
                        Text(categoriesState.message, color = StatusRedText, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            is UiState.Success -> {
                val list = categoriesState.data
                if (list.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = StatusAmberBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Firestore-এ এখনো কোনো ক্যাটাগরি পাবলিশ করা হয়নি।", color = StatusAmberText, fontWeight = FontWeight.SemiBold)
                                Button(
                                    onClick = onPublishStarterCatalog,
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                                ) {
                                    Text("Publish 6 Default Categories")
                                }
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { cat ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CategoryThumbnailArtwork(
                                    category = cat,
                                    modifier = Modifier.size(64.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(cat.title, fontWeight = FontWeight.Bold, color = DarkCharcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${cat.serverType} • Order #${cat.sortOrder}", fontSize = 11.sp, color = MutedText)
                                    Surface(
                                        color = if (cat.active) StatusGreenBg else StatusRedBg,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = if (cat.active) "Active" else "Hidden",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (cat.active) StatusGreenText else StatusRedText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onEditClick(cat) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = DarkCharcoal)
                                }
                                IconButton(onClick = { onDeleteClick(cat) }) {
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
private fun CategoryEditorDialog(
    initial: StoreCategory?,
    defaultSortOrder: Long,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        bannerLabel: String,
        subtitleTag: String,
        deliveryBadge: String,
        serverType: String,
        imageUrl: String?,
        active: Boolean,
        sortOrder: Long
    ) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var bannerLabel by remember { mutableStateOf(initial?.bannerLabel.orEmpty()) }
    var subtitleTag by remember { mutableStateOf(initial?.subtitleTag ?: "FREE-FIRE") }
    var deliveryBadge by remember { mutableStateOf(initial?.deliveryBadge ?: "১০ সেকেন্ডে ডেলিভারি") }
    var serverType by remember { mutableStateOf(initial?.serverType ?: "BANGLADESH") }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((initial?.sortOrder ?: defaultSortOrder).toString()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "নতুন ক্যাটাগরি অ্যাড করুন" else "ক্যাটাগরি এডিট করুন",
                fontWeight = FontWeight.Bold,
                color = DarkCharcoal
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80); errorMsg = null },
                    label = { Text("Category Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bannerLabel,
                    onValueChange = { bannerLabel = it.take(40) },
                    label = { Text("Card Bottom Banner (বাংলা/English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deliveryBadge,
                    onValueChange = { deliveryBadge = it.take(40) },
                    label = { Text("Top Delivery Badge") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitleTag,
                    onValueChange = { subtitleTag = it.take(40) },
                    label = { Text("Subtitle Tag (যেমন: FREE-FIRE)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BANGLADESH", "INDONESIA", "GLOBAL").forEach { srv ->
                        FilterChip(
                            selected = serverType == srv,
                            onClick = { serverType = srv },
                            label = { Text(srv, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it.take(1000) },
                    label = { Text("Image URL (Optional HTTPS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Order") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Active", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg ?: "", color = CrimsonRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length < 2) {
                        errorMsg = "ক্যাটাগরির নাম কমপক্ষে ২ অক্ষরের হতে হবে।"
                    } else {
                        onSave(
                            title,
                            bannerLabel,
                            subtitleTag,
                            deliveryBadge,
                            serverType,
                            imageUrl.trim().takeIf { it.isNotEmpty() },
                            active,
                            sortOrderText.toLongOrNull() ?: defaultSortOrder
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
