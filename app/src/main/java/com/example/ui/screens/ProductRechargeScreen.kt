package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PaymentMethod
import com.example.data.StarterCatalog
import com.example.data.StoreCategory
import com.example.data.StoreSettings
import com.example.data.TopUpPackage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AhsanFooterSection
import com.example.ui.components.CategoryGridSection
import com.example.ui.components.CategoryThumbnailArtwork
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SoftRedBg
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.WarmButtonEnd
import com.example.ui.theme.WarmButtonStart
import kotlinx.coroutines.launch

private enum class CheckoutPayMode {
    WALLET,
    INSTANT_PAY
}

@Composable
fun ProductRechargeScreen(
    category: StoreCategory,
    allCategories: List<StoreCategory>,
    isSignedIn: Boolean,
    isOwnerAccount: Boolean,
    packagesState: UiState<List<TopUpPackage>>,
    settingsState: UiState<StoreSettings>,
    profileState: UiState<UserProfile?>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSelectRelatedCategory: (StoreCategory) -> Unit,
    onLoginClick: () -> Unit,
    onPlaceOrder: (
        pkg: TopUpPackage,
        playerUid: String,
        method: PaymentMethod,
        senderNumber: String,
        trxId: String,
        onDone: () -> Unit
    ) -> Unit,
    onPublishStarterCatalog: () -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val profile = (profileState as? UiState.Success)?.data
    val savedUid = profile?.defaultPlayerUid.orEmpty()
    val walletBalance = profile?.walletBalanceBdt ?: 0L

    val livePackages = (packagesState as? UiState.Success)?.data.orEmpty()
    val liveForCategory = remember(livePackages, category.id) {
        livePackages.filter { it.matchesCategory(category.id) }
    }
    val fallbackForCategory = remember(category.id) {
        StarterCatalog.packages.filter { it.matchesCategory(category.id) }
    }
    val displayPackages = if (liveForCategory.isNotEmpty()) liveForCategory else fallbackForCategory
    val isLiveSynced = !isSignedIn || liveForCategory.isNotEmpty()

    var selectedPkg by remember(category.id, displayPackages) {
        mutableStateOf(displayPackages.firstOrNull())
    }
    var playerUid by remember(savedUid) { mutableStateOf(savedUid) }
    var uidCheckStatus by remember(category.id) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var payMode by remember { mutableStateOf(CheckoutPayMode.INSTANT_PAY) }

    val enabledMethods = remember(settings) {
        settings.enabledMethods().ifEmpty { listOf(PaymentMethod.BKASH, PaymentMethod.ROCKET) }
    }
    var selectedMethod by remember(enabledMethods) { mutableStateOf(enabledMethods.first()) }
    var senderNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var checkoutError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(category.id) {
        listState.scrollToItem(0)
        selectedPkg = displayPackages.firstOrNull()
        checkoutError = null
    }

    val isIndonesia = category.isIndonesiaServer
    val relatedCategories = remember(category.id, allCategories) {
        allCategories.filter { it.id != category.id }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Category Hero Header Banner (matching video 00:00 top dark banner)
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val cleanHeroUrl = settings.heroBannerUrl?.trim()?.takeIf { it.isNotEmpty() }
                        if (cleanHeroUrl != null) {
                            AsyncImage(
                                model = cleanHeroUrl,
                                contentDescription = category.title,
                                placeholder = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                error = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                contentDescription = category.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xE60F172A), Color(0x99111827))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .testTag("product_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            CategoryThumbnailArtwork(
                                category = category,
                                modifier = Modifier.size(66.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.title,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = category.subtitleTag,
                                    color = Color(0xFFD1D5DB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Select Recharge (exact 2-column grid matching video 00:00 - 00:04)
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
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionStepHeader(stepNumber = "1", title = "Select Recharge")

                        if (packagesState is UiState.Loading && isSignedIn) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        } else {
                            val pairs = displayPackages.chunked(2)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                pairs.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { pkg ->
                                            val isSelected = selectedPkg?.id == pkg.id
                                            RechargePackageTile(
                                                pkg = pkg,
                                                selected = isSelected,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("recharge_tile_${pkg.id}"),
                                                onClick = {
                                                    selectedPkg = pkg
                                                    checkoutError = null
                                                }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Account Info (exact video 00:04 - 00:05)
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
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionStepHeader(stepNumber = "2", title = "Account Info")
                            Text(
                                text = "কিভাবে অর্ডার করবেন ?",
                                color = CrimsonRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { onOpenInfoModal("কিভাবে অর্ডার করবেন ?") }
                                    .padding(4.dp)
                            )
                        }

                        Text(
                            text = "Player UID",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkCharcoal
                        )

                        OutlinedTextField(
                            value = playerUid,
                            onValueChange = {
                                playerUid = it.filter { ch -> ch.isDigit() }.take(16)
                                uidCheckStatus = null
                                checkoutError = null
                            },
                            placeholder = { Text("Player UID", color = MutedText) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_player_uid_input")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(WarmButtonStart, WarmButtonEnd))
                                )
                                .clickable {
                                    val clean = playerUid.trim()
                                    uidCheckStatus = if (clean.matches(Regex("^[0-9]{6,16}$"))) {
                                        val serverLabel = if (isIndonesia) "Indonesia Server" else "Bangladesh Server"
                                        true to "UID ফরম্যাট সঠিক আছে ($clean • $serverLabel)"
                                    } else {
                                        false to "সঠিক ৬ থেকে ১৬ ডিজিটের Free Fire UID লিখুন।"
                                    }
                                }
                                .testTag("check_uid_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Click to check player name",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        uidCheckStatus?.let { (valid, msg) ->
                            Surface(
                                color = if (valid) StatusGreenBg else SoftRedBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg,
                                    color = if (valid) StatusGreenText else CrimsonRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Payment Methods (exact video 00:05 - 00:07)
            item {
                val chosen = selectedPkg
                val requiredPrice = chosen?.priceBdt ?: 0L

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionStepHeader(stepNumber = "3", title = "Payment Methods")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PaymentModeOptionCard(
                                title = "Pay With Wallet",
                                isWallet = true,
                                selected = payMode == CheckoutPayMode.WALLET,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_mode_wallet"),
                                onClick = { payMode = CheckoutPayMode.WALLET }
                            )
                            PaymentModeOptionCard(
                                title = "Instant Pay",
                                isWallet = false,
                                selected = payMode == CheckoutPayMode.INSTANT_PAY,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_mode_instant"),
                                onClick = { payMode = CheckoutPayMode.INSTANT_PAY }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MutedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "প্রোডাক্ট কিনতে আপনার প্রয়োজন $requiredPrice টাকা।",
                                fontSize = 13.sp,
                                color = DarkCharcoal
                            )
                        }

                        if (!isSignedIn) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MutedText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Please Login To Purchase",
                                    fontSize = 13.sp,
                                    color = MutedText
                                )
                            }

                            Button(
                                onClick = onLoginClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("product_login_button")
                            ) {
                                Text(
                                    text = "LOGIN",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        } else if (!isLiveSynced) {
                            Surface(
                                color = StatusAmberBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isOwnerAccount) {
                                            "অর্ডার চালু করার আগে অনুগ্রহ করে সব ৬টি ক্যাটাগরির প্যাকেজ Firestore-এ পাবলিশ করুন।"
                                        } else {
                                            "স্টোর অ্যাডমিন এখনো এই ক্যাটাগরির লাইভ প্যাকেজ পাবলিশ করেননি। অনুগ্রহ করে অ্যাডমিনের সাথে যোগাযোগ করুন।"
                                        },
                                        fontSize = 12.sp,
                                        color = StatusAmberText
                                    )
                                    if (isOwnerAccount) {
                                        Button(
                                            onClick = onPublishStarterCatalog,
                                            enabled = !isSubmitting,
                                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Publish Catalog Now (Owner)")
                                        }
                                    }
                                }
                            }
                        } else if (payMode == CheckoutPayMode.WALLET) {
                            Surface(
                                color = SoftFieldBg,
                                border = BorderStroke(1.dp, LightBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("আপনার ওয়ালেট ব্যালেন্স:", fontSize = 13.sp, color = MutedText)
                                        Text(
                                            "৳$walletBalance",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                    }
                                    Text(
                                        text = "সরাসরি bKash বা Rocket দিয়ে পেমেন্ট করতে পাশের \"Instant Pay\" সিলেক্ট করে অর্ডার সাবমিট করুন।",
                                        fontSize = 12.sp,
                                        color = MutedText
                                    )
                                }
                            }
                        } else if (chosen != null) {
                            // Signed-in Instant Pay -> Manual bKash / Rocket Send Money
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                enabledMethods.forEach { method ->
                                    val selected = selectedMethod == method
                                    val mColor = when (method) {
                                        PaymentMethod.BKASH -> BkashPink
                                        PaymentMethod.ROCKET -> RocketPurple
                                        PaymentMethod.NAGAD -> NagadOrange
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedMethod = method },
                                        label = { Text(method.label, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = mColor,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            val receivingNum = settings.numberFor(selectedMethod)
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${selectedMethod.label} Send Money (Personal)",
                                            fontSize = 11.sp,
                                            color = MutedText
                                        )
                                        Text(
                                            text = receivingNum,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkCharcoal
                                        )
                                        Text(
                                            text = "সঠিক ${chosen.priceBdt} টাকা Send Money করুন।",
                                            fontSize = 11.sp,
                                            color = CrimsonRed
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            copyToClipboard(context, "Payment Number", receivingNum)
                                            onCopyFeedback("${selectedMethod.label} নম্বর কপি করা হয়েছে: $receivingNum")
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy Number",
                                            tint = CrimsonRed
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = senderNumber,
                                onValueChange = {
                                    senderNumber = it.filter { c -> c.isDigit() || c == '+' }.take(20)
                                    checkoutError = null
                                },
                                label = { Text("আপনার ${selectedMethod.label} নম্বর") },
                                placeholder = { Text("017XXXXXXXX") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_sender_input")
                            )

                            OutlinedTextField(
                                value = trxId,
                                onValueChange = {
                                    trxId = it.trim().take(40)
                                    checkoutError = null
                                },
                                label = { Text("Transaction ID (TrxID)") },
                                placeholder = { Text("যেমন: BKA8X2910K") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_trx_input")
                            )

                            if (!checkoutError.isNullOrBlank()) {
                                Text(
                                    text = checkoutError ?: "",
                                    color = CrimsonRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    when {
                                        !playerUid.trim().matches(Regex("^[0-9]{6,16}$")) ->
                                            checkoutError = "সঠিক ৬ থেকে ১৬ ডিজিটের Player UID দিন।"
                                        senderNumber.trim().length < 6 ->
                                            checkoutError = "সঠিক Sender মোবাইল নম্বর লিখুন।"
                                        trxId.trim().length < 4 ->
                                            checkoutError = "সঠিক Transaction ID লিখুন।"
                                        else -> {
                                            checkoutError = null
                                            onPlaceOrder(
                                                chosen,
                                                playerUid.trim(),
                                                selectedMethod,
                                                senderNumber.trim(),
                                                trxId.trim()
                                            ) {
                                                senderNumber = ""
                                                trxId = ""
                                            }
                                        }
                                    }
                                },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_order_button")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "অর্ডার সাবমিট করুন (${chosen.priceBdt} TK)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Product Information Card (exact video 00:08 - 00:10)
            item {
                val serverName = if (isIndonesia) "Indonesia" else "Bangladesh"
                val rules = listOf(
                    "শুধুমাত্র $serverName সার্ভারের ID Code দিয়ে টপ আপ হবে।",
                    "Order কমপ্লিট হওয়ার পরেও আইডিতে ডায়মন্ড না গেলে সাপোর্টে মেসেজ দিন।",
                    "Player ID Code ভুল দিয়ে Diamond না পেলে AHSAN TOPUP BD কর্তৃপক্ষ দায়ী নয়।",
                    "অর্ডার Cancel হলে কি কারণে তা Cancel হয়েছে তা অর্ডার হিস্টোরিতে দেওয়া থাকে অনুগ্রহ পূর্বক দেখে পুনরায় সঠিক তথ্য দিয়ে অর্ডার করবেন।",
                    "AHSAN TOPUP BD এর সাথে থাকার জন্য আপনাকে ধন্যবাদ 🥰"
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Product Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        rules.forEach { line ->
                            Text(
                                text = "❖ $line",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = DarkCharcoal
                            )
                        }
                    }
                }
            }

            // Related Items Section (exact video 00:11)
            item {
                CategoryGridSection(
                    sectionTitle = "Related Items",
                    categories = relatedCategories,
                    onCategoryClick = { target ->
                        onSelectRelatedCategory(target)
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                )
            }

            // Footer (exact video 00:13)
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
private fun SectionStepHeader(stepNumber: String, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(CrimsonRed),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkCharcoal
        )
    }
}

@Composable
private fun RechargePackageTile(
    pkg: TopUpPackage,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SoftRedBg else CardWhite,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) CrimsonRed else LightBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .height(60.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (selected) 4.dp else 1.5.dp,
                            color = if (selected) CrimsonRed else Color(0xFFD1D5DB),
                            shape = CircleShape
                        )
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = pkg.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = DiamondCyan,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Text(
                text = "${pkg.priceBdt} TK",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CrimsonRed
            )
        }
    }
}

@Composable
private fun PaymentModeOptionCard(
    title: String,
    isWallet: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) CrimsonRed else LightBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(106.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = CrimsonRed,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                )
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = SoftFieldBg,
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    if (isWallet) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = CrimsonRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "TOPUP",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkCharcoal
                                )
                            }
                            Text(
                                text = "ওয়ালেট",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonRed
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Auto Payment",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkCharcoal
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                MiniGatewayPill("bKash", BkashPink)
                                MiniGatewayPill("Nagad", NagadOrange)
                                MiniGatewayPill("Rocket", RocketPurple)
                            }
                        }
                    }
                }

                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkCharcoal
                )
            }
        }
    }
}

@Composable
private fun MiniGatewayPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}
