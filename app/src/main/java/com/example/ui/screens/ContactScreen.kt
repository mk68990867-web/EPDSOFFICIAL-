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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.unit.dp
import com.example.data.InquiryType
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CoralError
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun ContactScreen(
    isCustomPricingDefault: Boolean,
    isSignedIn: Boolean,
    userEmail: String?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRequireAuth: () -> Unit,
    onSubmitMessage: (String, String, InquiryType) -> Unit,
    modifier: Modifier = Modifier
) {
    var inquiryType by remember(isCustomPricingDefault) {
        mutableStateOf(if (isCustomPricingDefault) InquiryType.CUSTOM_PRICING else InquiryType.GENERAL)
    }
    var subject by remember(isCustomPricingDefault) {
        mutableStateOf(if (isCustomPricingDefault) "Custom / Bulk Video Editing Quote" else "")
    }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("contact_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Contact EPD'S OFFICIAL", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        SectionHeader(
            eyebrow = "Direct Studio Form",
            title = "Start a Conversation",
            subtitle = "Message our editing team directly inside this app for custom quotes, bulk orders, or questions."
        )

        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            if (!isSignedIn) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Sign in with Google to send a message and receive team replies in your Dashboard.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(14.dp))
                GradientPrimaryButton(
                    text = "Sign in to Message Team",
                    onClick = onRequireAuth,
                    icon = Icons.Rounded.Lock,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "contact_signin_button"
                )
            } else {
                Text(
                    text = "Sending as $userEmail",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                Spacer(Modifier.height(12.dp))

                Text("Topic", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InquiryType.entries.forEach { type ->
                        val active = inquiryType == type
                        Surface(
                            onClick = { inquiryType = type },
                            shape = CircleShape,
                            color = if (active) DeepCyanContainer else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else ObsidianOutline),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) ElectricCyan else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it; validationError = null },
                    label = { Text("Subject") },
                    placeholder = { Text("e.g. Monthly 20 Shorts Package") },
                    singleLine = true,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_subject_input")
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it; validationError = null },
                    label = { Text("Message") },
                    placeholder = { Text("Share video count, target length, style references, and timeline...") },
                    minLines = 5,
                    maxLines = 8,
                    colors = epdsTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_message_input")
                )

                if (validationError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(validationError ?: "", style = MaterialTheme.typography.bodySmall, color = CoralError)
                }

                Spacer(Modifier.height(16.dp))

                if (isBusy) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                } else {
                    GradientPrimaryButton(
                        text = "Send Message",
                        onClick = {
                            when {
                                subject.trim().length < 2 -> validationError = "Please enter a short subject."
                                message.trim().length < 5 -> validationError = "Please write at least 5 characters."
                                else -> onSubmitMessage(subject.trim(), message.trim(), inquiryType)
                            }
                        },
                        icon = Icons.AutoMirrored.Rounded.Send,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "contact_send_button"
                    )
                }
            }
        }

        Text(
            text = "All communication is handled directly within EPD'S OFFICIAL. Active Pro Plan users also receive urgent email support in their Dashboard.",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary
        )
    }
}
