package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PriceTier
import com.example.data.VideoType
import com.example.ui.components.GlassCard
import com.example.ui.components.GooglePayBadge
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.CoralError
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OrderCheckoutDialog(
    initialTier: PriceTier,
    firstVideoUsed: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (VideoType, PriceTier, String, String, String) -> Unit
) {
    val safeInitialTier = if (initialTier == PriceTier.FIRST_FREE && firstVideoUsed) {
        PriceTier.SHORT_2
    } else initialTier

    var selectedType by remember { mutableStateOf(VideoType.YOUTUBE) }
    var selectedTier by remember { mutableStateOf(safeInitialTier) }
    var videoLink by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var paymentRef by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Place Editing Order",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "EPD'S OFFICIAL Studio Queue",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("order_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close order form", tint = TextSecondary)
                    }
                }

                // Video Type selector
                Text(
                    text = "Video Type",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoType.entries.forEach { type ->
                        val active = type == selectedType
                        Surface(
                            onClick = { selectedType = type },
                            shape = CircleShape,
                            color = if (active) DeepCyanContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else ObsidianOutline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("order_type_${type.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = if (active) ElectricCyan else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Pricing Tier selector
                Text(
                    text = "Package Price",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriceTier.entries.forEach { tier ->
                        val disabled = tier == PriceTier.FIRST_FREE && firstVideoUsed
                        val active = tier == selectedTier && !disabled
                        Surface(
                            onClick = { if (!disabled) selectedTier = tier },
                            enabled = !disabled,
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                disabled -> ObsidianElevated.copy(alpha = 0.45f)
                                active && tier == PriceTier.FIRST_FREE -> EmeraldContainer
                                active -> DeepVioletContainer
                                else -> ObsidianElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    active && tier == PriceTier.FIRST_FREE -> EmeraldFree
                                    active -> NeonMagenta
                                    else -> ObsidianOutline
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 64.dp)
                                .testTag("order_tier_${tier.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = tier.priceDisplay,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = when {
                                        disabled -> TextSecondary
                                        tier == PriceTier.FIRST_FREE -> EmeraldFree
                                        else -> ElectricCyan
                                    }
                                )
                                Text(
                                    text = if (disabled) "Used" else tier.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = videoLink,
                    onValueChange = { videoLink = it; validationError = null },
                    label = { Text("Raw Video Link (Drive / YouTube / Dropbox)") },
                    placeholder = { Text("https://drive.google.com/...") },
                    singleLine = true,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_video_link_input")
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it; validationError = null },
                    label = { Text("Editing Details & Style Notes") },
                    placeholder = { Text("Describe pacing, captions, music vibe, timestamps, or references...") },
                    minLines = 3,
                    maxLines = 5,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_details_input")
                )

                // Google Pay Checkout option
                GooglePayBadge(
                    amountLabel = selectedTier.priceDisplay,
                    subtitle = if (selectedTier == PriceTier.FIRST_FREE) {
                        "No charge — Google Pay method saved for future orders."
                    } else {
                        "Complete via Google Pay (${selectedTier.priceDisplay}) and add your transaction reference below."
                    }
                )

                if (selectedTier != PriceTier.FIRST_FREE) {
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = { Text("Google Pay Reference / Transaction ID (Optional)") },
                        placeholder = { Text("e.g. UPI / GPay Txn ID for fast verification") },
                        singleLine = true,
                        colors = epdsTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_gpay_ref_input")
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError
                    )
                }

                if (isBusy) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                } else {
                    GradientPrimaryButton(
                        text = if (selectedTier == PriceTier.FIRST_FREE) {
                            "Submit FREE 1st Video Order"
                        } else {
                            "Confirm Order · Google Pay (${selectedTier.priceDisplay})"
                        },
                        onClick = {
                            val cleanLink = videoLink.trim()
                            val cleanDetails = details.trim()
                            when {
                                !cleanLink.startsWith("http://") && !cleanLink.startsWith("https://") ->
                                    validationError = "Please enter a valid video URL starting with https:// or http://"
                                cleanDetails.length < 5 ->
                                    validationError = "Please include at least 5 characters of editing instructions."
                                else -> onSubmit(selectedType, selectedTier, cleanLink, cleanDetails, paymentRef.trim())
                            }
                        },
                        icon = Icons.Rounded.CheckCircle,
                        brush = if (selectedTier == PriceTier.FIRST_FREE) {
                            Brush.horizontalGradient(listOf(EmeraldFree, ElectricCyan))
                        } else {
                            Brush.horizontalGradient(listOf(ElectricCyan, PlasmaViolet))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "order_submit_button"
                    )
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun epdsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = ObsidianOutline,
    focusedLabelColor = ElectricCyan,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = ElectricCyan,
    focusedContainerColor = Color(0xFF0E1322),
    unfocusedContainerColor = Color(0xFF0E1322)
)
