package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactMessage
import com.example.data.EditingOrder
import com.example.data.InquiryType
import com.example.data.MessageStatus
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.PriceTier
import com.example.data.ProPlanType
import com.example.data.ProSubscription
import com.example.data.ProSupportConfig
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoType
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlineButton
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.MessageStatusChip
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.CoralError
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ProGlowGradientBrush
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun DashboardScreen(
    userUid: String,
    userName: String,
    userEmail: String,
    userProfile: UserProfile?,
    ordersState: UiState<List<EditingOrder>>,
    messagesState: UiState<List<ContactMessage>>,
    proSub: ProSubscription?,
    proSupportConfig: ProSupportConfig?,
    onNewOrder: (PriceTier) -> Unit,
    onCancelOrder: (String) -> Unit,
    onUpgradePro: (ProPlanType) -> Unit,
    onOpenContact: () -> Unit,
    onSignOut: () -> Unit,
    onCopiedNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val firstVideoUsed = userProfile?.firstVideoUsed ?: false
    val isActivePro = proSub?.planStatus == "ACTIVE"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Profile header
        item(key = "profile_header") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "CLIENT DASHBOARD",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                        Text(
                            text = userName.ifBlank { userEmail.substringBefore("@") },
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("dashboard_sign_out_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = CoralError
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientPrimaryButton(
                        text = if (firstVideoUsed) "New Order" else "Claim Free 1st Edit",
                        onClick = { onNewOrder(if (firstVideoUsed) PriceTier.SHORT_2 else PriceTier.FIRST_FREE) },
                        icon = Icons.Rounded.Add,
                        modifier = Modifier.weight(1f),
                        testTag = "dashboard_new_order_button"
                    )
                    GlassOutlineButton(
                        text = "Copy UID",
                        onClick = {
                            copyToClipboard(context, "EPD Account UID", userUid)
                            onCopiedNotice("Account UID copied to clipboard.")
                        },
                        icon = Icons.Rounded.ContentCopy,
                        modifier = Modifier.weight(0.65f),
                        testTag = "dashboard_copy_uid_button"
                    )
                }
            }
        }

        // Pro Status Card
        item(key = "pro_status") {
            if (isActivePro && proSub != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderBrush = Brush.horizontalGradient(listOf(EmeraldFree, ElectricCyan)),
                    containerColor = EmeraldContainer.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = EmeraldFree)
                            Text(
                                text = "PRO ${proSub.planType} ACTIVE",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldFree
                            )
                        }
                        Text(
                            text = proSub.priceDisplay,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Urgent Priority Support Email",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    val urgentEmail = proSupportConfig?.urgentEmail?.takeIf { it.isNotBlank() }
                        ?: "Configured by team admin — check back shortly"
                    val slaNote = proSupportConfig?.slaNote?.takeIf { it.isNotBlank() }
                        ?: "Fast reply & priority editing queue active"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianElevated)
                            .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = urgentEmail,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ElectricCyan
                            )
                            Text(
                                text = slaNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (proSupportConfig?.urgentEmail?.isNotBlank() == true) {
                            IconButton(
                                onClick = {
                                    copyToClipboard(context, "EPD Pro Support Email", urgentEmail)
                                    onCopiedNotice("Urgent support email copied.")
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy urgent email", tint = ElectricCyan)
                            }
                        }
                    }
                }
            } else {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderBrush = ProGlowGradientBrush,
                    containerColor = DeepVioletContainer.copy(alpha = 0.35f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = NeonMagenta)
                        Text(
                            text = "Unlock Priority Support & Urgent Email",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pro members get fast reply, priority queue placement, and our direct urgent contact email. Plans start at $2/week.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = "Explore Pro Plans",
                        onClick = { onUpgradePro(ProPlanType.MONTHLY) },
                        brush = ProGlowGradientBrush,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "dashboard_upgrade_pro_button"
                    )
                }
            }
        }

        // Order History Header
        item(key = "orders_header") {
            SectionHeader(
                eyebrow = "Order History",
                title = "Your Editing Orders",
                subtitle = "Live status, delivery time, and remarks from our team appear here automatically."
            )
        }

        when (ordersState) {
            is UiState.Loading -> {
                item(key = "orders_loading") {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "orders_error") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = ordersState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralError
                        )
                    }
                }
            }
            is UiState.Success -> {
                val orders = ordersState.data
                if (orders.isEmpty()) {
                    item(key = "orders_empty") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(DeepCyanContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.MovieCreation, contentDescription = null, tint = ElectricCyan)
                                }
                                Text(
                                    text = "No orders yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (firstVideoUsed) {
                                        "Ready for your next edit? Tap New Order to get started."
                                    } else {
                                        "Your very first video edit is FREE. Place an order to test our studio!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        ClientOrderCard(
                            order = order,
                            onCancel = { onCancelOrder(order.id) }
                        )
                    }
                }
            }
        }

        // Messages Section
        item(key = "messages_header") {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Contact Messages",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Surface(
                    onClick = onOpenContact,
                    shape = CircleShape,
                    color = DeepCyanContainer,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text("New Message", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    }
                }
            }
        }

        when (messagesState) {
            is UiState.Success -> {
                if (messagesState.data.isEmpty()) {
                    item(key = "messages_empty") {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No messages sent yet. Use the Contact form for custom or bulk pricing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(messagesState.data, key = { "msg_${it.id}" }) { msg ->
                        ClientMessageCard(msg)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "messages_error") {
                    Text(messagesState.message, style = MaterialTheme.typography.bodySmall, color = CoralError)
                }
            }
            is UiState.Loading -> {}
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ClientOrderCard(
    order: EditingOrder,
    onCancel: () -> Unit
) {
    val status = OrderStatus.fromRaw(order.status)
    val videoType = VideoType.fromRaw(order.videoType)
    val tier = PriceTier.fromRaw(order.priceTier)
    val paymentStatus = PaymentStatus.fromRaw(order.paymentStatus)

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = videoType.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${tier.title} · ${tier.priceDisplay} · Google Pay",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (tier == PriceTier.FIRST_FREE) EmeraldFree else ElectricCyan
                )
            }
            OrderStatusChip(status = status)
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = order.details,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(16.dp))
            Text(
                text = order.videoLink,
                style = MaterialTheme.typography.bodySmall,
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = ObsidianOutline)
        Spacer(Modifier.height(10.dp))

        // Delivery Time & Team Remarks synced automatically from Admin Panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                    Text("DELIVERY TIME", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                Text(
                    text = order.deliveryTime.ifBlank { "Awaiting estimate" },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (order.deliveryTime.isBlank()) TextSecondary else TextPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("PAYMENT", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                Text(
                    text = paymentStatus.label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                if (order.paymentRef.isNotBlank()) {
                    Text(
                        text = "Ref: ${order.paymentRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (order.teamRemarks.isNotBlank()) DeepVioletContainer.copy(alpha = 0.5f) else ObsidianElevated)
                .border(
                    1.dp,
                    if (order.teamRemarks.isNotBlank()) NeonMagenta.copy(alpha = 0.45f) else ObsidianOutline,
                    RoundedCornerShape(12.dp)
                )
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Comment, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(14.dp))
                Text("TEAM REMARKS", style = MaterialTheme.typography.labelSmall, color = NeonMagenta)
            }
            Text(
                text = order.teamRemarks.ifBlank { "No remarks from our team yet. Updates appear here automatically." },
                style = MaterialTheme.typography.bodySmall,
                color = if (order.teamRemarks.isBlank()) TextSecondary else TextPrimary
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Placed ${formatTimestamp(order.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            if (status == OrderStatus.PENDING) {
                Surface(
                    onClick = onCancel,
                    shape = CircleShape,
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge, color = CoralError)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientMessageCard(msg: ContactMessage) {
    val type = InquiryType.fromRaw(msg.inquiryType)
    val status = MessageStatus.fromRaw(msg.msgStatus)

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(msg.subject, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(type.label, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
            }
            MessageStatusChip(status)
        }
        Spacer(Modifier.height(6.dp))
        Text(msg.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        if (msg.adminNote.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepCyanContainer.copy(alpha = 0.55f))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Team reply: ${msg.adminNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
