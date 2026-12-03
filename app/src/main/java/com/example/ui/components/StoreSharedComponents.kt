package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PackageCategory
import com.example.data.StoreCategory
import com.example.ui.theme.BrandNavyPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LiveChatBlue
import com.example.ui.theme.MutedText
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SoftRedBg

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

@Composable
fun AhsanBrandHeaderBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    storeName: String = "AHSAN TOPUP BD",
    taglineBn: String = "কম দামে ভালো সার্ভিস",
    logoUrl: String? = null
) {
    val safeName = storeName.ifBlank { "AHSAN TOPUP BD" }
    val safeTagline = taglineBn.ifBlank { "কম দামে ভালো সার্ভিস" }
    val cleanLogoUrl = logoUrl?.trim()?.takeIf { it.isNotEmpty() }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BrandNavyPurple,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(BrandNavyPurple, BrandPurpleDark)
                    )
                )
                .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 5.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (cleanLogoUrl != null) {
                AsyncImage(
                    model = cleanLogoUrl,
                    contentDescription = "$safeName Logo",
                    placeholder = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                    error = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                    fallback = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                    modifier = Modifier
                        .size(if (compact) 36.dp else 44.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_ahsan_mascot_logo),
                    contentDescription = "$safeName Logo",
                    modifier = Modifier
                        .size(if (compact) 36.dp else 44.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = safeName,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 11.sp else 13.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = CrimsonRed,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = safeTagline,
                        fontSize = if (compact) 8.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun TopStickyAppBar(
    isSignedIn: Boolean,
    isOwnerAccount: Boolean,
    userName: String,
    walletBalance: Long,
    storeName: String = "AHSAN TOPUP BD",
    taglineBn: String = "কম দামে ভালো সার্ভিস",
    logoUrl: String? = null,
    onLogoClick: () -> Unit,
    onLoginClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    Surface(
        color = CardWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AhsanBrandHeaderBanner(
                    compact = true,
                    storeName = storeName,
                    taglineBn = taglineBn,
                    logoUrl = logoUrl,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { onLogoClick() }
                        .testTag("top_brand_logo")
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (!isSignedIn) {
                    Button(
                        onClick = onLoginClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkCharcoal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("top_login_button")
                    ) {
                        Text(
                            text = "Login",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isOwnerAccount) {
                            Surface(
                                color = CrimsonRed,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clickable { onAdminClick() }
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_admin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Admin Panel",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Admin",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Surface(
                            color = DarkCharcoal,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { onProfileClick() }
                                .minimumInteractiveComponentSize()
                                .testTag("top_user_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (userName.firstOrNull() ?: 'U').uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "৳$walletBalance",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = LightBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun CategoryThumbnailArtwork(
    category: StoreCategory,
    modifier: Modifier = Modifier
) {
    val style = category.styleEnum
    val gradientColors = when (style) {
        PackageCategory.FF_BD_SERVER -> listOf(Color(0xFF0A2463), Color(0xFF8B0000))
        PackageCategory.FF_MEMBERSHIP -> listOf(Color(0xFF1F0A3C), Color(0xFF5B21B6))
        PackageCategory.FF_WEEKLY_LITE -> listOf(Color(0xFF0B1F3A), Color(0xFF0369A1))
        PackageCategory.LEVEL_UP_BD -> listOf(Color(0xFF111827), Color(0xFF4C1D95))
        PackageCategory.ID_SERVER_TOPUP -> listOf(Color(0xFF7F1D1D), Color(0xFF1E3A8A))
        PackageCategory.ID_LEVEL_UP -> listOf(Color(0xFF1E1B4B), Color(0xFFB91C1C))
    }

    val centerIcon = when (style) {
        PackageCategory.FF_BD_SERVER -> Icons.Filled.Diamond
        PackageCategory.FF_MEMBERSHIP -> Icons.Filled.CardMembership
        PackageCategory.FF_WEEKLY_LITE -> Icons.Filled.FlashOn
        PackageCategory.LEVEL_UP_BD -> Icons.Filled.RocketLaunch
        PackageCategory.ID_SERVER_TOPUP -> Icons.Filled.Public
        PackageCategory.ID_LEVEL_UP -> Icons.Filled.Stars
    }

    val iconTint = when (style) {
        PackageCategory.FF_BD_SERVER -> Color(0xFF38BDF8)
        PackageCategory.FF_MEMBERSHIP -> Color(0xFFFBBF24)
        PackageCategory.FF_WEEKLY_LITE -> Color(0xFF60A5FA)
        PackageCategory.LEVEL_UP_BD -> Color(0xFFC084FC)
        PackageCategory.ID_SERVER_TOPUP -> Color(0xFFFCA5A5)
        PackageCategory.ID_LEVEL_UP -> Color(0xFFFDE047)
    }

    val customImageUrl = category.imageUrl?.trim()?.takeIf { it.isNotEmpty() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(gradientColors))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
    ) {
        if (customImageUrl != null) {
            AsyncImage(
                model = customImageUrl,
                contentDescription = category.title,
                placeholder = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                error = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1796201741072),
                contentDescription = null,
                alpha = 0.28f,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = category.deliveryBadge.ifBlank { "১০ সেকেন্ডে ডেলিভারি" },
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                )
            }

            if (customImageUrl == null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .border(1.dp, iconTint.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = category.title,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            Surface(
                color = CrimsonRed,
                shape = RoundedCornerShape(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = category.bannerLabel.ifBlank { category.title },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryGridSection(
    sectionTitle: String,
    categories: List<StoreCategory>,
    onCategoryClick: (StoreCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkCharcoal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        val rows = categories.chunked(3)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { category ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCategoryClick(category) }
                                .padding(bottom = 4.dp)
                                .testTag("category_card_${category.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CategoryThumbnailArtwork(
                                category = category,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = category.title,
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkCharcoal,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun SignInAccountGateCard(
    isSigningIn: Boolean,
    authError: String?,
    onSignInClick: () -> Unit,
    onTrackGuestOrderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, LightBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Sign in to view your account",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = DarkCharcoal,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sign in to see your orders, wallet, codes, and referrals.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
                textAlign = TextAlign.Center
            )

            if (!authError.isNullOrBlank()) {
                Surface(
                    color = SoftRedBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError,
                        fontSize = 12.sp,
                        color = CrimsonRed,
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSignInClick,
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkCharcoal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("gate_sign_in_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign in", fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedButton(
                    onClick = onSignInClick,
                    enabled = !isSigningIn,
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("gate_create_account_button")
                ) {
                    Text(
                        text = "Create account",
                        color = DarkCharcoal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ordered as a guest? Track it here ",
                    fontSize = 12.sp,
                    color = MutedText
                )
                Text(
                    text = "Track a guest order",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkCharcoal,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onTrackGuestOrderClick() }
                )
            }
        }
    }
}

@Composable
fun AhsanFooterSection(
    supportEmail: String,
    onComplaintClick: () -> Unit,
    onCopyEmail: (String) -> Unit,
    onInfoItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    storeName: String = "AHSAN TOPUP BD",
    taglineBn: String = "কম দামে ভালো সার্ভিস",
    logoUrl: String? = null
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 76.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HorizontalDivider(color = LightBorder)

        AhsanBrandHeaderBanner(
            compact = false,
            storeName = storeName,
            taglineBn = taglineBn,
            logoUrl = logoUrl
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = CardWhite,
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .size(40.dp)
                    .clickable { openExternalUrl(context, "https://wa.me/8801766154110") }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.ThumbUp,
                        contentDescription = "Facebook / Community",
                        tint = CrimsonRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Surface(
                color = CardWhite,
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onInfoItemClick("YouTube & Tutorials") }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "YouTube Channel",
                        tint = CrimsonRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Text(
            text = "Contact Us",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkCharcoal
        )

        Surface(
            color = SoftFieldBg,
            border = BorderStroke(1.dp, LightBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    copyToClipboard(context, "Support Email", supportEmail)
                    onCopyEmail("ইমেইল কপি করা হয়েছে: $supportEmail")
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = null,
                    tint = MutedText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = supportEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkCharcoal
                )
            }
        }

        Text(
            text = "ওয়েবসাইটে কোনো সমস্যা থাকলে এখানে অভিযোগ জানাতে পারেন।",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onComplaintClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("footer_complaint_button")
        ) {
            Text(
                text = "অভিযোগ এবং সমস্যা",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Contact Us",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkCharcoal,
                    modifier = Modifier.clickable { onInfoItemClick("Contact Us") }
                )
                Text(
                    text = "FAQ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkCharcoal,
                    modifier = Modifier.clickable { onInfoItemClick("FAQ") }
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Privacy Policy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkCharcoal,
                    modifier = Modifier.clickable { onInfoItemClick("Privacy Policy") }
                )
                Text(
                    text = "Terms of Service",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkCharcoal,
                    modifier = Modifier.clickable { onInfoItemClick("Terms of Service") }
                )
            }
        }

        Text(
            text = "ফ্রী ফায়ার ডায়মন্ড টপ আপ কম দামে ভালো সার্ভিস পেতে আহসান টপআপ বিডি ব্যবহার করুন। যেকোনো অর্ডার জনিত সমস্যায় সরাসরি মেসেঞ্জার/হোয়াটসঅ্যাপে অর্ডারের স্ক্রিনশট এবং পেমেন্টের ট্রানজেকশন আইডি দিয়ে মেসেজ দিন। ১৮ বছরের নিচে অভিভাবকের অনুমতি ছাড়া অর্ডার করা সম্পূর্ণভাবে নিষিদ্ধ।",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = MutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        HorizontalDivider(color = LightBorder)

        Text(
            text = "© 2026 ${storeName.ifBlank { "AHSAN TOPUP BD" }} | Buy Free Fire Diamonds in Bangladesh All rights reserved.",
            fontSize = 11.sp,
            color = MutedText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FloatingLiveChatButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = LiveChatBlue,
        contentColor = Color.White,
        shape = RoundedCornerShape(999.dp),
        shadowElevation = 6.dp,
        modifier = modifier.testTag("floating_live_chat_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "Live Chat",
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Live Chat",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LiveSupportDialog(
    whatsappNumber: String,
    supportEmail: String,
    isSignedIn: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitComplaint: (subject: String, message: String, orderId: String?, onDone: () -> Unit) -> Unit,
    onLoginRequested: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        titleContentColor = DarkCharcoal,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = null,
                    tint = CrimsonRed
                )
                Text("AHSAN TOPUP BD সাপোর্ট", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = SoftFieldBg,
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("WhatsApp / Support", fontSize = 11.sp, color = MutedText)
                            Text(whatsappNumber, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = {
                                copyToClipboard(context, "WhatsApp", whatsappNumber)
                                onFeedback("WhatsApp নম্বর কপি করা হয়েছে")
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            }
                            Button(
                                onClick = {
                                    val digits = whatsappNumber.filter { it.isDigit() }
                                    openExternalUrl(context, "https://wa.me/$digits")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Chat", fontSize = 12.sp)
                            }
                        }
                    }
                }

                Text(
                    text = "অভিযোগ বা অর্ডার সমস্যা পাঠান ($supportEmail)",
                    fontSize = 12.sp,
                    color = MutedText
                )

                if (!isSignedIn) {
                    Button(
                        onClick = {
                            onDismiss()
                            onLoginRequested()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("অভিযোগ পাঠাতে Login করুন")
                    }
                } else {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it.take(100) },
                        label = { Text("বিষয় (যেমন: ডায়মন্ড আসেনি)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it.take(500) },
                        label = { Text("বিস্তারিত লিখুন (UID ও TrxID সহ)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (subject.trim().length >= 2 && message.trim().length >= 4) {
                                onSubmitComplaint(subject, message, null) {
                                    onDismiss()
                                }
                            } else {
                                onFeedback("বিষয় ও বিস্তারিত সঠিকভাবে লিখুন")
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isSubmitting) "পাঠানো হচ্ছে..." else "অভিযোগ পাঠান")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন", color = DarkCharcoal)
            }
        }
    )
}

@Composable
fun StoreInfoModal(
    title: String,
    onDismiss: () -> Unit
) {
    val body = when (title) {
        "কিভাবে অর্ডার করবেন ?" -> """
            ১. আপনার পছন্দের Diamond বা Membership প্যাকেজ সিলেক্ট করুন।
            ২. আপনার সঠিক Free Fire Player UID দিন এবং Check বাটনে চাপ দিন।
            ৩. Instant Pay থেকে bKash, Nagad বা Rocket নম্বরে (01719503009) Send Money করুন।
            ৪. আপনার Sender নম্বর ও Transaction ID দিয়ে Submit Order চাপুন।
            ৫. সাধারণত ১০ সেকেন্ড থেকে কয়েক মিনিটের মধ্যে ডায়মন্ড ডেলিভারি হয়ে যায়।
        """.trimIndent()
        "FAQ" -> """
            • ডেলিভারি সময়: অটো ও ম্যানুয়াল ভেরিফিকেশনের মাধ্যমে সাধারণত ১০ সেকেন্ড - ৫ মিনিটে ডেলিভারি হয়।
            • সার্ভিস সময়: ২৪ ঘন্টাই অর্ডার নেওয়া হয়।
            • পেমেন্ট নম্বর: bKash, Nagad ও Rocket Personal - 01719503009।
            • হেল্প ডেস্ক WhatsApp: +8801766154110।
            • ভুল UID দিলে কর্তৃপক্ষ দায়ী থাকবে না।
        """.trimIndent()
        "Privacy Policy" -> """
            AHSAN TOPUP BD আপনার Google অ্যাকাউন্টের নাম, ইমেইল এবং প্রদত্ত Free Fire UID শুধুমাত্র আপনার অর্ডার সম্পন্ন ও ট্র্যাক করার জন্য ব্যবহার করে। কোনো ব্যক্তিগত পাসওয়ার্ড চাওয়া হয় না।
        """.trimIndent()
        "Terms of Service" -> """
            অর্ডার করার আগে আপনার Free Fire সার্ভার (BD বা Indonesia) এবং Player UID যাচাই করে নিন। ভুল সার্ভার বা ভুল UID-তে অর্ডার করলে রিফান্ড প্রযোজ্য হবে না। ১৮ বছরের নিচে অভিভাবকের অনুমতি ব্যতীত অর্ডার নিষিদ্ধ।
        """.trimIndent()
        else -> """
            AHSAN TOPUP BD হেল্প ডেস্ক ও সাপোর্ট
            • WhatsApp হেল্প ডেস্ক: +8801766154110
            • bKash / Nagad / Rocket পেমেন্ট: 01719503009
            • Email: admintopupbd.com@gmail.com
        """.trimIndent()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(title, fontWeight = FontWeight.Bold, color = DarkCharcoal)
        },
        text = {
            Text(body, style = MaterialTheme.typography.bodyMedium, color = DarkCharcoal)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ঠিক আছে", color = CrimsonRed, fontWeight = FontWeight.Bold)
            }
        }
    )
}
