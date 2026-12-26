package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ProPlanType
import com.example.ui.components.GlassCard
import com.example.ui.components.GooglePayBadge
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ProGlowGradientBrush
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProCheckoutDialog(
    initialPlan: ProPlanType,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmPro: (ProPlanType, String) -> Unit
) {
    var selectedPlan by remember { mutableStateOf(initialPlan) }
    var paymentRef by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(26.dp),
            borderBrush = ProGlowGradientBrush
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
                            text = "EPD'S OFFICIAL Pro",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "PRIORITY SUPPORT & URGENT EMAIL",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonMagenta
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("pro_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Pro checkout", tint = TextSecondary)
                    }
                }

                // Plan switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProPlanType.entries.forEach { plan ->
                        val active = plan == selectedPlan
                        Surface(
                            onClick = { selectedPlan = plan },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) DeepVioletContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) NeonMagenta else ObsidianOutline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 64.dp)
                                .testTag("pro_checkout_${plan.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) TextPrimary else TextSecondary
                                )
                                Text(
                                    text = plan.priceDisplay,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) NeonMagenta else ElectricCyan,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Text("Fast reply on all editing orders", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Text("Priority support directly from our team", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(18.dp))
                        Text("Urgent contact email unlocked immediately after activation", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }

                GooglePayBadge(
                    amountLabel = selectedPlan.priceDisplay,
                    subtitle = "Pay for ${selectedPlan.title} Pro via Google Pay."
                )

                OutlinedTextField(
                    value = paymentRef,
                    onValueChange = { paymentRef = it },
                    label = { Text("Google Pay Transaction Reference (Optional)") },
                    placeholder = { Text("Add your GPay reference for quick verification") },
                    singleLine = true,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pro_gpay_ref_input")
                )

                if (isBusy) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonMagenta)
                    }
                } else {
                    GradientPrimaryButton(
                        text = "Activate ${selectedPlan.title} Pro · Google Pay",
                        onClick = { onConfirmPro(selectedPlan, paymentRef.trim()) },
                        icon = Icons.Rounded.Star,
                        brush = ProGlowGradientBrush,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pro_confirm_button"
                    )
                }
            }
        }
    }
}
