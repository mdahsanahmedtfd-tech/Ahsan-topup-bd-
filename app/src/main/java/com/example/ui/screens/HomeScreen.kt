package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OrderStatus
import com.example.data.StarterCatalog
import com.example.data.StoreCategory
import com.example.data.StoreNotice
import com.example.data.StoreSettings
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.ui.components.AhsanFooterSection
import com.example.ui.components.CategoryGridSection
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MutedText
import com.example.ui.theme.StatusBlueBg
import com.example.ui.theme.StatusBlueText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    isSignedIn: Boolean,
    categoriesState: UiState<List<StoreCategory>>,
    settingsState: UiState<StoreSettings>,
    noticesState: UiState<List<StoreNotice>>,
    ordersState: UiState<List<TopUpOrder>>,
    onCategoryClick: (StoreCategory) -> Unit,
    onLoginClick: () -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val notices = (noticesState as? UiState.Success)?.data.orEmpty()
    val bannerMessage = notices.firstOrNull()?.message?.takeIf { it.isNotBlank() }
        ?: settings.storeNotice
    val liveCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val displayCategories = if (liveCategories.isNotEmpty()) liveCategories else StarterCatalog.categories

    var noticeDismissed by remember { mutableStateOf(false) }
    var activeSlide by remember { mutableIntStateOf(0) }

    val slideTitles = listOf(
        "দেখুন কিভাবে আইডি কোড দিয়ে টপ-আপ করবেন" to "এক মিনিটে টপ-আপ করুন • ১০ সেকেন্ডে অটো ডেলিভারি",
        "ফ্রি ফায়ার বিডি ও ইন্দোনেশিয়া সার্ভার টপ-আপ" to "২৪ ঘন্টাই সার্ভিস চালু • bKash ও Rocket পেমেন্ট",
        "মেম্বারশিপ, উইকলি লাইট ও লেভেল আপ পাস" to "কম দামে ভালো সার্ভিস — AHSAN TOPUP BD"
    )

    val recentOrders = (ordersState as? UiState.Success)?.data.orEmpty().take(4)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Dismissible Crimson Notice Banner (exact video 00:17)
            item {
                AnimatedVisibility(visible = !noticeDismissed && bannerMessage.isNotBlank()) {
                    Surface(
                        color = CrimsonRed,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_notice_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bannerMessage,
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { noticeDismissed = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "বন্ধ করুন",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Hero Promo Banner Slider + Dots (exact video 00:18)
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LightBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.5f)
                            .clickable {
                                activeSlide = (activeSlide + 1) % slideTitles.size
                            }
                            .testTag("home_hero_banner")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val cleanHeroUrl = settings.heroBannerUrl?.trim()?.takeIf { it.isNotEmpty() }
                            if (cleanHeroUrl != null) {
                                AsyncImage(
                                    model = cleanHeroUrl,
                                    contentDescription = "${settings.storeName} Banner",
                                    placeholder = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                    error = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                                    contentDescription = "${settings.storeName} Banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x660B0D14),
                                                Color(0xCC0B0D14)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = CrimsonRed,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = settings.storeName.ifBlank { "AHSAN TOPUP BD" },
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        color = CrimsonRed,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = slideTitles[activeSlide].first,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        color = Color(0xFF1F2937),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = slideTitles[activeSlide].second,
                                            color = Color(0xFFFDE047),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        slideTitles.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == activeSlide) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == activeSlide) CrimsonRed else Color(0xFFD1D5DB)
                                    )
                                    .clickable { activeSlide = idx }
                            )
                        }
                    }
                }
            }

            // 3. WhatsApp & Messenger Support Tiles (exact video 00:18)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickSupportBannerCard(
                        badgeText = "CLICK TO CHAT",
                        titleText = "WhatsApp",
                        accentColor = WhatsAppGreen,
                        icon = Icons.AutoMirrored.Filled.Chat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_whatsapp_button"),
                        onClick = {
                            val digits = settings.supportWhatsapp.filter { it.isDigit() }
                            openExternalUrl(context, "https://wa.me/$digits")
                        }
                    )
                    QuickSupportBannerCard(
                        badgeText = "SUPPORT",
                        titleText = "Messenger",
                        accentColor = MessengerBlue,
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_messenger_button"),
                        onClick = onOpenSupportDialog
                    )
                }
            }

            // 4. FREE FIRE Dynamic Categories Grid (3 columns)
            item {
                CategoryGridSection(
                    sectionTitle = "FREE FIRE",
                    categories = displayCategories,
                    onCategoryClick = onCategoryClick
                )
            }

            // 5. Latest Orders Section (exact video 00:23)
            item {
                Text(
                    text = "Latest Orders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }

            if (!isSignedIn) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, LightBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLoginClick() }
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
                                    text = "আপনার সর্বশেষ অর্ডারগুলো দেখতে Login করুন",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkCharcoal
                                )
                                Text(
                                    text = "অর্ডার করার পর রিয়েল-টাইম স্ট্যাটাস এখানে দেখা যাবে।",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                            }
                            Surface(
                                color = DarkCharcoal,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Login",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else if (recentOrders.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, LightBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "এখনো কোনো অর্ডার করা হয়নি। উপরের যেকোনো ক্যাটাগরি থেকে ডায়মন্ড বা মেম্বারশিপ অর্ডার করুন।",
                            fontSize = 13.sp,
                            color = MutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            } else {
                items(recentOrders, key = { it.id }) { order ->
                    LatestOrderCompactCard(order = order)
                }
            }

            // 6. Store Badges Row (exact video 00:24)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickSupportBannerCard(
                        badgeText = "GET IT ON",
                        titleText = "Google Play",
                        accentColor = Color(0xFF10B981),
                        icon = Icons.Filled.Shop,
                        modifier = Modifier.weight(1f),
                        onClick = { onCopyFeedback("আপনি ইতিমধ্যেই AHSAN TOPUP BD অ্যাপ ব্যবহার করছেন!") }
                    )
                    QuickSupportBannerCard(
                        badgeText = "SUPPORT",
                        titleText = "Messenger",
                        accentColor = MessengerBlue,
                        icon = Icons.AutoMirrored.Filled.Chat,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSupportDialog
                    )
                }
            }

            // 7. Footer (exact video 00:25 - 00:27)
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
private fun QuickSupportBannerCard(
    badgeText: String,
    titleText: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleText,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText,
                    lineHeight = 11.sp
                )
                Text(
                    text = titleText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoal,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun LatestOrderCompactCard(order: TopUpOrder) {
    val isCompleted = order.statusEnum == OrderStatus.DELIVERED
    val badgeBg = if (isCompleted) StatusGreenBg else StatusBlueBg
    val badgeText = if (isCompleted) StatusGreenText else StatusBlueText
    val initials = order.userName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "AT" }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF3F4F6)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                }
                Column {
                    Text(
                        text = order.userName.ifBlank { "Customer" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = order.packageTitle,
                        fontSize = 12.sp,
                        color = MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = order.statusEnum.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
