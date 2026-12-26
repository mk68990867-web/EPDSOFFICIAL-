package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AdminMember
import com.example.data.ContactMessage
import com.example.data.EditingOrder
import com.example.data.InquiryType
import com.example.data.MessageStatus
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.PriceTier
import com.example.data.ProSubscription
import com.example.data.ProSupportConfig
import com.example.data.UiState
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    currentUid: String,
    currentEmail: String,
    ordersState: UiState<List<EditingOrder>>,
    proSubsState: UiState<List<ProSubscription>>,
    messagesState: UiState<List<ContactMessage>>,
    adminsState: UiState<List<AdminMember>>,
    proSupportConfig: ProSupportConfig?,
    isBusy: Boolean,
    onUpdateOrder: (String, OrderStatus, PaymentStatus, String, String, () -> Unit) -> Unit,
    onUpdateProStatus: (String, String) -> Unit,
    onUpdateMessage: (String, MessageStatus, String, () -> Unit) -> Unit,
    onSaveSupportConfig: (String, String) -> Unit,
    onAddAdmin: (String, String, () -> Unit) -> Unit,
    onRemoveAdmin: (String) -> Unit,
    onCopiedNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (!isAdmin) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier.widthIn(max = 520.dp),
                contentPadding = PaddingValues(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(DeepVioletContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = NeonMagenta)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Team Admin Access Required",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Only authorized EPD'S OFFICIAL team Google accounts can open the Admin Panel. Share your UID below with the team owner to get access.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Account: $currentEmail",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianElevated)
                        .padding(12.dp)
                ) {
                    Text(
                        text = currentUid,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(14.dp))
                GlassOutlineButton(
                    text = "Copy My UID",
                    onClick = {
                        copyToClipboard(context, "EPD Admin UID Request", currentUid)
                        onCopiedNotice("UID copied — share with the team owner.")
                    },
                    icon = Icons.Rounded.ContentCopy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_copy_my_uid_button"
                )
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingOrder by remember { mutableStateOf<EditingOrder?>(null) }
    var editingMessage by remember { mutableStateOf<ContactMessage?>(null) }

    val orderList = (ordersState as? UiState.Success)?.data ?: emptyList()
    val proList = (proSubsState as? UiState.Success)?.data ?: emptyList()
    val msgList = (messagesState as? UiState.Success)?.data ?: emptyList()
    val adminList = (adminsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "admin_header") {
            SectionHeader(
                eyebrow = "Team Control Room",
                title = "EPD'S OFFICIAL Admin Panel",
                subtitle = "Manage orders, delivery times, team remarks, Pro members, inquiries, and team access."
            )
        }

        // KPI strip
        item(key = "admin_kpis") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminKpiCard("Orders", "${orderList.size}", ElectricCyan, Modifier.weight(1f))
                AdminKpiCard(
                    "Active",
                    "${orderList.count { it.status == "PENDING" || it.status == "IN_PROGRESS" }}",
                    NeonMagenta,
                    Modifier.weight(1f)
                )
                AdminKpiCard(
                    "Pro",
                    "${proList.count { it.planStatus == "ACTIVE" }}",
                    EmeraldFree,
                    Modifier.weight(1f)
                )
                AdminKpiCard(
                    "New Msgs",
                    "${msgList.count { it.msgStatus == "NEW" }}",
                    ElectricCyan,
                    Modifier.weight(1f)
                )
            }
        }

        // Tab Pills
        item(key = "admin_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Orders", "Pro Users", "Messages", "Team & Support").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = CircleShape,
                        color = if (active) DeepCyanContainer else ObsidianElevated,
                        border = BorderStroke(1.dp, if (active) ElectricCyan else ObsidianOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_tab_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) ElectricCyan else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> { // ORDERS
                if (ordersState is UiState.Loading) {
                    item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = ElectricCyan) } }
                } else if (ordersState is UiState.Error) {
                    item { Text(ordersState.message, color = CoralError) }
                } else if (orderList.isEmpty()) {
                    item { GlassCard(Modifier.fillMaxWidth()) { Text("No orders submitted yet.", color = TextSecondary) } }
                } else {
                    items(orderList, key = { "adm_ord_${it.id}" }) { order ->
                        AdminOrderCard(order = order, onEdit = { editingOrder = order })
                    }
                }
            }

            1 -> { // PRO USERS
                if (proSubsState is UiState.Loading) {
                    item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = NeonMagenta) } }
                } else if (proSubsState is UiState.Error) {
                    item { Text(proSubsState.message, color = CoralError) }
                } else if (proList.isEmpty()) {
                    item { GlassCard(Modifier.fillMaxWidth()) { Text("No Pro Plan subscribers yet.", color = TextSecondary) } }
                } else {
                    items(proList, key = { "adm_pro_${it.id}" }) { sub ->
                        AdminProCard(
                            sub = sub,
                            onSetStatus = { status -> onUpdateProStatus(sub.userId, status) }
                        )
                    }
                }
            }

            2 -> { // CONTACT MESSAGES
                if (messagesState is UiState.Loading) {
                    item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = ElectricCyan) } }
                } else if (messagesState is UiState.Error) {
                    item { Text(messagesState.message, color = CoralError) }
                } else if (msgList.isEmpty()) {
                    item { GlassCard(Modifier.fillMaxWidth()) { Text("No contact messages received yet.", color = TextSecondary) } }
                } else {
                    items(msgList, key = { "adm_msg_${it.id}" }) { msg ->
                        AdminMessageCard(msg = msg, onReply = { editingMessage = msg })
                    }
                }
            }

            3 -> { // TEAM ADMINS & PRO SUPPORT EMAIL
                item(key = "admin_support_config") {
                    AdminSupportConfigCard(
                        proSupportConfig = proSupportConfig,
                        defaultEmail = currentEmail,
                        isBusy = isBusy,
                        onSave = onSaveSupportConfig
                    )
                }
                item(key = "admin_add_member") {
                    AddAdminMemberCard(isBusy = isBusy, onAddAdmin = onAddAdmin)
                }
                items(adminList, key = { "adm_mem_${it.adminUid}" }) { member ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ElectricCyan)
                                Column {
                                    Text(member.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        member.adminUid,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onRemoveAdmin(member.adminUid) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove admin", tint = CoralError)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    editingOrder?.let { target ->
        AdminEditOrderDialog(
            order = target,
            isBusy = isBusy,
            onDismiss = { editingOrder = null },
            onSave = { status, payStatus, delivery, remarks ->
                onUpdateOrder(target.id, status, payStatus, delivery, remarks) {
                    editingOrder = null
                }
            }
        )
    }

    editingMessage?.let { target ->
        AdminEditMessageDialog(
            msg = target,
            isBusy = isBusy,
            onDismiss = { editingMessage = null },
            onSave = { status, note ->
                onUpdateMessage(target.id, status, note) {
                    editingMessage = null
                }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun AdminOrderCard(
    order: EditingOrder,
    onEdit: () -> Unit
) {
    val status = OrderStatus.fromRaw(order.status)
    val videoType = VideoType.fromRaw(order.videoType)
    val tier = PriceTier.fromRaw(order.priceTier)

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${order.clientName} · ${videoType.label}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(order.clientEmail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                    "${tier.title} (${tier.priceDisplay}) · ${order.paymentStatus} ${if (order.paymentRef.isNotBlank()) "· Ref: ${order.paymentRef}" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
            OrderStatusChip(status)
        }
        Spacer(Modifier.height(8.dp))
        Text(order.details, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text("Link: ${order.videoLink}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = ObsidianOutline)
        Spacer(Modifier.height(8.dp))
        Text("Delivery Time: ${order.deliveryTime.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        Text("Team Remarks: ${order.teamRemarks.ifBlank { "None yet" }}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formatTimestamp(order.createdAt), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            GradientPrimaryButton(
                text = "Update Order",
                onClick = onEdit,
                icon = Icons.Rounded.Edit,
                testTag = "admin_edit_order_${order.id}"
            )
        }
    }
}

@Composable
private fun AdminProCard(
    sub: ProSubscription,
    onSetStatus: (String) -> Unit
) {
    val active = sub.planStatus == "ACTIVE"
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = if (active) EmeraldFree else TextTertiary, modifier = Modifier.size(16.dp))
                    Text(sub.userName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Text(sub.userEmail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("${sub.planType} · ${sub.priceDisplay} · Google Pay", style = MaterialTheme.typography.labelSmall, color = NeonMagenta)
                if (sub.paymentRef.isNotBlank()) {
                    Text("Ref: ${sub.paymentRef}", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (active) EmeraldContainer else ObsidianElevated)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(sub.planStatus, style = MaterialTheme.typography.labelSmall, color = if (active) EmeraldFree else TextSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ACTIVE", "EXPIRED", "CANCELLED").forEach { status ->
                val isCurrent = sub.planStatus == status
                Surface(
                    onClick = { onSetStatus(status) },
                    shape = CircleShape,
                    color = if (isCurrent) DeepCyanContainer else ObsidianElevated,
                    border = BorderStroke(1.dp, if (isCurrent) ElectricCyan else ObsidianOutline),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(status, style = MaterialTheme.typography.labelSmall, color = if (isCurrent) ElectricCyan else TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMessageCard(
    msg: ContactMessage,
    onReply: () -> Unit
) {
    val type = InquiryType.fromRaw(msg.inquiryType)
    val status = MessageStatus.fromRaw(msg.msgStatus)
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(msg.subject, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("${msg.senderName} (${msg.senderEmail}) · ${type.label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            MessageStatusChip(status)
        }
        Spacer(Modifier.height(8.dp))
        Text(msg.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        if (msg.adminNote.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text("Saved reply: ${msg.adminNote}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
        }
        Spacer(Modifier.height(10.dp))
        GlassOutlineButton(
            text = "Reply / Update Status",
            onClick = onReply,
            icon = Icons.Rounded.Edit,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AdminSupportConfigCard(
    proSupportConfig: ProSupportConfig?,
    defaultEmail: String,
    isBusy: Boolean,
    onSave: (String, String) -> Unit
) {
    var urgentEmail by remember(proSupportConfig?.urgentEmail) {
        mutableStateOf(proSupportConfig?.urgentEmail?.ifBlank { defaultEmail } ?: defaultEmail)
    }
    var slaNote by remember(proSupportConfig?.slaNote) {
        mutableStateOf(proSupportConfig?.slaNote?.ifBlank { "Priority response under 2 hours" } ?: "Priority response under 2 hours")
    }
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Text("Pro Plan Urgent Support Email", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text("Revealed strictly to active Pro Plan users and admins.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = urgentEmail,
            onValueChange = { urgentEmail = it },
            label = { Text("Urgent Email Address") },
            singleLine = true,
            colors = epdsTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = slaNote,
            onValueChange = { slaNote = it },
            label = { Text("Priority SLA Note") },
            singleLine = true,
            colors = epdsTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        GradientPrimaryButton(
            text = "Save Support Email",
            enabled = !isBusy,
            onClick = { onSave(urgentEmail, slaNote) },
            icon = Icons.Rounded.Save,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AddAdminMemberCard(
    isBusy: Boolean,
    onAddAdmin: (String, String, () -> Unit) -> Unit
) {
    var targetUid by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Text("Grant Team Admin Access", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text("Paste a teammate's Account UID (found in their Dashboard) to give them Admin Panel access.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = targetUid,
            onValueChange = { targetUid = it },
            label = { Text("Teammate Google UID") },
            singleLine = true,
            colors = epdsTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Role / Label (e.g. Video Editor)") },
            singleLine = true,
            colors = epdsTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        GradientPrimaryButton(
            text = "Add Team Admin",
            enabled = !isBusy,
            onClick = {
                onAddAdmin(targetUid, label) {
                    targetUid = ""
                    label = ""
                }
            },
            icon = Icons.Rounded.PersonAdd,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AdminEditOrderDialog(
    order: EditingOrder,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (OrderStatus, PaymentStatus, String, String) -> Unit
) {
    var status by remember { mutableStateOf(OrderStatus.fromRaw(order.status)) }
    var payStatus by remember { mutableStateOf(PaymentStatus.fromRaw(order.paymentStatus)) }
    var deliveryTime by remember { mutableStateOf(order.deliveryTime) }
    var remarks by remember { mutableStateOf(order.teamRemarks) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Update Order Status", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }
                Text("Changes automatically appear in ${order.clientName}'s Order History.", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)

                Text("Order Status", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrderStatus.entries.forEach { option ->
                        val active = option == status
                        Surface(
                            onClick = { status = option },
                            shape = CircleShape,
                            color = if (active) DeepCyanContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else ObsidianOutline),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(option.label, style = MaterialTheme.typography.labelLarge, color = if (active) ElectricCyan else TextSecondary)
                            }
                        }
                    }
                }

                Text("Payment Status", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentStatus.entries.forEach { option ->
                        val active = option == payStatus
                        Surface(
                            onClick = { payStatus = option },
                            shape = CircleShape,
                            color = if (active) DeepVioletContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) NeonMagenta else ObsidianOutline),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(option.label, style = MaterialTheme.typography.labelLarge, color = if (active) NeonMagenta else TextSecondary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = deliveryTime,
                    onValueChange = { deliveryTime = it },
                    label = { Text("Delivery Time") },
                    placeholder = { Text("e.g. 24 Hours or Dec 28, 6:00 PM") },
                    singleLine = true,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_delivery_time_input")
                )

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Team Remarks for Client") },
                    placeholder = { Text("Write progress updates, notes, or delivery link info...") },
                    minLines = 3,
                    maxLines = 5,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_remarks_input")
                )

                GradientPrimaryButton(
                    text = if (isBusy) "Saving..." else "Save & Sync to Client",
                    enabled = !isBusy,
                    onClick = { onSave(status, payStatus, deliveryTime, remarks) },
                    icon = Icons.Rounded.Save,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_save_order_button"
                )
            }
        }
    }
}

@Composable
private fun AdminEditMessageDialog(
    msg: ContactMessage,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (MessageStatus, String) -> Unit
) {
    var status by remember { mutableStateOf(MessageStatus.fromRaw(msg.msgStatus)) }
    var note by remember { mutableStateOf(msg.adminNote) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reply to Inquiry", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MessageStatus.entries.forEach { option ->
                        val active = option == status
                        Surface(
                            onClick = { status = option },
                            shape = CircleShape,
                            color = if (active) DeepCyanContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else ObsidianOutline),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(option.label, style = MaterialTheme.typography.labelLarge, color = if (active) ElectricCyan else TextSecondary)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Team Reply Note") },
                    placeholder = { Text("Write your quote or answer for ${msg.senderName}...") },
                    minLines = 3,
                    maxLines = 5,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.width(1.dp))
                GradientPrimaryButton(
                    text = if (isBusy) "Saving..." else "Save Reply",
                    enabled = !isBusy,
                    onClick = { onSave(status, note) },
                    icon = Icons.Rounded.Save,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
