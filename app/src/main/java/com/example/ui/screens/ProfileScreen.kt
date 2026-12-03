package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StoreSettings
import com.example.data.SupportTicket
import com.example.data.TicketStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AhsanFooterSection
import com.example.ui.components.SignInAccountGateCard
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.LightBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.SoftRedBg
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusAmberText
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenText

@Composable
fun ProfileScreen(
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    authError: String?,
    userName: String,
    userEmail: String,
    profileState: UiState<UserProfile?>,
    settingsState: UiState<StoreSettings>,
    ticketsState: UiState<List<SupportTicket>>,
    isOwnerAccount: Boolean,
    isSubmitting: Boolean,
    onSignInClick: () -> Unit,
    onSavePlayerUid: (String) -> Unit,
    onPublishStarterCatalog: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenSupportDialog: () -> Unit,
    onOpenInfoModal: (String) -> Unit,
    onCopyFeedback: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val settings = (settingsState as? UiState.Success)?.data ?: StoreSettings()
    val profile = (profileState as? UiState.Success)?.data
    val savedUid = profile?.defaultPlayerUid.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    var uidInput by remember(savedUid) { mutableStateOf(savedUid) }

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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (userName.firstOrNull() ?: 'U').uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName?.ifBlank { userName } ?: userName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCharcoal
                                )
                                Text(
                                    text = userEmail,
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                            }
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = CrimsonRed
                                )
                                Text(
                                    text = "ওয়ালেট ব্যালেন্স",
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkCharcoal
                                )
                            }
                            Text(
                                text = "৳${profile?.walletBalanceBdt ?: 0L}",
                                fontSize = 18.sp,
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
                                text = "সেভ করা Free Fire UID",
                                fontWeight = FontWeight.Bold,
                                color = DarkCharcoal
                            )
                            OutlinedTextField(
                                value = uidInput,
                                onValueChange = { uidInput = it.filter { c -> c.isDigit() }.take(16) },
                                label = { Text("Default Player UID") },
                                placeholder = { Text("৬–১৬ ডিজিটের UID") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("default_uid_input")
                            )
                            Button(
                                onClick = { onSavePlayerUid(uidInput) },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = DarkCharcoal),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_uid_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Default UID")
                            }
                        }
                    }
                }

                if (tickets.isNotEmpty()) {
                    item {
                        Text(
                            text = "আপনার সাপোর্ট ও অভিযোগ টিকেট",
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                    }
                    items(tickets.take(5), key = { it.id }) { ticket ->
                        val (bg, fg) = when (ticket.statusEnum) {
                            TicketStatus.REPLIED -> StatusGreenBg to StatusGreenText
                            else -> StatusAmberBg to StatusAmberText
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, LightBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = ticket.subject,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            text = ticket.statusEnum.label,
                                            fontSize = 11.sp,
                                            color = fg,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(ticket.message, fontSize = 12.sp, color = MutedText)
                                if (!ticket.adminReply.isNullOrBlank()) {
                                    Text(
                                        text = "Admin Reply: ${ticket.adminReply}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StatusGreenText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onOpenSupportDialog,
                        border = BorderStroke(1.dp, LightBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = CrimsonRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("অভিযোগ / সাপোর্ট টিকেট পাঠান", color = DarkCharcoal, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (isOwnerAccount) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SoftRedBg),
                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = CrimsonRed
                                    )
                                    Text(
                                        text = "Store Owner Admin Panel",
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoal
                                    )
                                }
                                Text(
                                    text = "এখান থেকে ক্যাটাগরি অ্যাড/এডিট, লোগো, ব্যানার, প্যাকেজ, পেমেন্ট নম্বর, অর্ডার ও ইউজার ওয়ালেট ম্যানেজ করুন।",
                                    fontSize = 12.sp,
                                    color = DarkCharcoal
                                )
                                Button(
                                    onClick = onOpenAdminPanel,
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkCharcoal),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("profile_open_admin_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Admin Panel খুলুন", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onPublishStarterCatalog,
                                    enabled = !isSubmitting,
                                    border = BorderStroke(1.dp, CrimsonRed),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("profile_seed_catalog_button")
                                ) {
                                    Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Publish / Sync Starter 6 Categories", color = CrimsonRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = CrimsonRed
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.sign_out_button),
                            color = CrimsonRed,
                            fontWeight = FontWeight.Bold
                        )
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
