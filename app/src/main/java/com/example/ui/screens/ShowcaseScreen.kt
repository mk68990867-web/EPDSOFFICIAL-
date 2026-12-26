package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PriceTier
import com.example.data.ProPlanType
import com.example.data.VideoType
import com.example.ui.components.EpdBrandLockup
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlineButton
import com.example.ui.components.GooglePayBadge
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandGradientBrush
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassStrokeSoft
import com.example.ui.theme.HeroScrimBrush
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianCardGlass
import com.example.ui.theme.ObsidianCardGlassStrong
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.ProGlowGradientBrush
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun ShowcaseScreen(
    isSignedIn: Boolean,
    userName: String?,
    firstVideoUsed: Boolean,
    isActivePro: Boolean,
    proUrgentEmail: String?,
    onOrderNow: (PriceTier) -> Unit,
    onSelectProPlan: (ProPlanType) -> Unit,
    onOpenContact: (Boolean) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var heroVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { heroVisible = true }

    fun scrollToIndex(index: Int) {
        scope.launch { listState.animateScrollToItem(index) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky glass navbar with EPD'S OFFICIAL logo
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ObsidianCardGlassStrong,
            tonalElevation = 0.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EpdBrandLockup(
                        logoSize = 34.dp,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = if (isSignedIn) onOpenDashboard else onOpenAuth,
                        modifier = Modifier
                            .testTag(if (isSignedIn) "nav_account_button" else "nav_signin_button")
                            .heightIn(min = 48.dp),
                        shape = CircleShape,
                        color = if (isSignedIn) DeepCyanContainer else DeepVioletContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isSignedIn) ElectricCyan.copy(alpha = 0.6f) else PlasmaViolet.copy(alpha = 0.7f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isSignedIn) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isSignedIn) ElectricCyan else NeonMagenta,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isSignedIn) {
                                    (userName?.substringBefore(" ")?.take(12) ?: "Account")
                                } else "Log In",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
                // Quick section jump pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val anchors = listOf(
                        "Services" to 1,
                        "Pricing" to 2,
                        "Pro Plan" to 3,
                        "Our Team" to 4,
                        "Contact" to 5
                    )
                    anchors.forEach { (label, targetIdx) ->
                        Surface(
                            onClick = { scrollToIndex(targetIdx) },
                            shape = CircleShape,
                            color = Color(0x18FFFFFF),
                            border = BorderStroke(1.dp, GlassStrokeSoft),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.7f))
            }
        }

        // Scrollable editorial agency body
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Item 0: HERO
            item(key = "hero") {
                AnimatedVisibility(
                    visible = heroVisible,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    HeroSection(
                        firstVideoUsed = firstVideoUsed,
                        onOrderNow = {
                            onOrderNow(if (firstVideoUsed) PriceTier.SHORT_2 else PriceTier.FIRST_FREE)
                        },
                        onViewPricing = { scrollToIndex(2) }
                    )
                }
            }

            // Item 1: SERVICES
            item(key = "services") {
                ServicesSection()
            }

            // Item 2: PRICING
            item(key = "pricing") {
                PricingSection(
                    firstVideoUsed = firstVideoUsed,
                    onSelectTier = onOrderNow,
                    onContactForPricing = { onOpenContact(true) }
                )
            }

            // Item 3: PRO PLAN
            item(key = "pro_plan") {
                ProPlanSection(
                    isActivePro = isActivePro,
                    proUrgentEmail = proUrgentEmail,
                    onSelectProPlan = onSelectProPlan
                )
            }

            // Item 4: OUR TEAM (strictly no member names or photos)
            item(key = "our_team") {
                OurTeamSection()
            }

            // Item 5: CONTACT (no WhatsApp / Instagram)
            item(key = "contact") {
                ContactSectionCta(
                    onOpenContactForm = { onOpenContact(false) },
                    onCustomPricing = { onOpenContact(true) }
                )
            }

            // Item 6: FOOTER with custom logo
            item(key = "footer") {
                AgencyFooter(
                    onJumpServices = { scrollToIndex(1) },
                    onJumpPricing = { scrollToIndex(2) },
                    onJumpPro = { scrollToIndex(3) },
                    onOpenContact = { onOpenContact(false) },
                    onOpenAdmin = onOpenAdmin
                )
            }
        }
    }
}

@Composable
private fun HeroSection(
    firstVideoUsed: Boolean,
    onOrderNow: () -> Unit,
    onViewPricing: () -> Unit
) {
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_epd_hero_banner)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, GlassBorderBrush, RoundedCornerShape(26.dp))
            .background(ObsidianCardGlass)
    ) {
        AsyncImage(
            model = R.drawable.img_epd_hero_banner,
            contentDescription = "EPD'S OFFICIAL dark video editing studio",
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(HeroScrimBrush)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmeraldContainer)
                        .border(1.dp, EmeraldFree.copy(alpha = 0.6f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (firstVideoUsed) "FAST TURNAROUND STUDIO" else "1ST VIDEO FREE OFFER",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldFree
                    )
                }
            }

            EpdBrandLockup(logoSize = 52.dp)

            Text(
                text = buildAnnotatedString {
                    append("Cinematic Video Editing That ")
                    withStyle(
                        SpanStyle(
                            brush = BrandGradientBrush,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("Commands Every Frame.")
                    }
                },
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 31.sp,
                    lineHeight = 36.sp
                ),
                color = TextPrimary
            )

            Text(
                text = "Gaming montages, YouTube stories, vlogs, Shorts, Reels, TikToks, and long-form edits — crafted by EPD'S OFFICIAL with sharp pacing, custom sound design, and creator-ready delivery.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientPrimaryButton(
                    text = "Order Now",
                    onClick = onOrderNow,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.weight(1f),
                    testTag = "hero_order_now_button"
                )
                GlassOutlineButton(
                    text = "View Pricing",
                    onClick = onViewPricing,
                    modifier = Modifier.weight(1f),
                    testTag = "hero_view_pricing_button"
                )
            }

            HorizontalDivider(color = GlassStrokeSoft)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroStat("ALL FORMATS", "7+ Styles")
                HeroStat("FIRST EDIT", "FREE")
                HeroStat("CHECKOUT", "Google Pay")
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = ElectricCyan
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary
        )
    }
}

@Composable
private fun ServicesSection() {
    val previewShowcase = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_epd_services_showcase)
    } else null

    val serviceIcons = mapOf(
        VideoType.GAMING to Icons.Rounded.SportsEsports,
        VideoType.YOUTUBE to Icons.Rounded.PlayCircle,
        VideoType.VLOG to Icons.Rounded.Videocam,
        VideoType.SHORT to Icons.Rounded.Bolt,
        VideoType.REEL to Icons.Rounded.Whatshot,
        VideoType.TIKTOK to Icons.Rounded.AutoAwesome,
        VideoType.LONG_FORM to Icons.Rounded.MovieCreation
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            eyebrow = "Services",
            title = "We Edit Every Type of Video",
            subtitle = "From viral 30-second vertical hooks to full-length storytelling mastercuts — one studio built for all creators."
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, GlassBorderBrush, RoundedCornerShape(22.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_epd_services_showcase,
                contentDescription = "Creative video editing visual showcase",
                placeholder = previewShowcase,
                error = previewShowcase,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC090B12))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "ALL-IN-ONE POST-PRODUCTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Text(
                    text = "Color Grading · Motion Graphics · SFX · Captions",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VideoType.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { type ->
                        val icon: ImageVector = serviceIcons[type] ?: Icons.Rounded.MovieCreation
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (type.ordinal % 2 == 0) DeepCyanContainer else DeepVioletContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = type.label,
                                    tint = if (type.ordinal % 2 == 0) ElectricCyan else NeonMagenta,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = type.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                minLines = 2
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PricingSection(
    firstVideoUsed: Boolean,
    onSelectTier: (PriceTier) -> Unit,
    onContactForPricing: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            eyebrow = "Transparent Pricing",
            title = "Simple Rates. Studio Impact.",
            subtitle = "Zero hidden fees. Pay securely with Google Pay and track every edit live in your dashboard."
        )

        PriceTier.entries.forEach { tier ->
            val isFree = tier == PriceTier.FIRST_FREE
            val isLocked = isFree && firstVideoUsed
            val borderBrush = when {
                isFree && !isLocked -> Brush.linearGradient(listOf(EmeraldFree, ElectricCyan))
                tier == PriceTier.LONG_6 -> BrandGradientBrush
                else -> GlassBorderBrush
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = borderBrush,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tier.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            if (isFree) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isLocked) Color(0x28FFFFFF) else EmeraldContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (isLocked) "USED" else "NEW CLIENT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLocked) TextSecondary else EmeraldFree
                                    )
                                }
                            } else if (tier == PriceTier.LONG_6) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(DeepVioletContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "FULL EDIT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonMagenta
                                    )
                                }
                            }
                        }
                        Text(
                            text = tier.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = tier.priceDisplay,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp),
                        color = when {
                            isFree -> EmeraldFree
                            tier == PriceTier.LONG_6 -> NeonMagenta
                            else -> ElectricCyan
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                GradientPrimaryButton(
                    text = when {
                        isLocked -> "1st Free Video Already Used"
                        isFree -> "Claim Free 1st Video"
                        else -> "Order ${tier.title} (${tier.priceDisplay})"
                    },
                    enabled = !isLocked,
                    onClick = { onSelectTier(tier) },
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                    brush = if (isFree) {
                        Brush.horizontalGradient(listOf(EmeraldFree, ElectricCyan))
                    } else {
                        Brush.horizontalGradient(listOf(ElectricCyan, PlasmaViolet))
                    },
                    testTag = "pricing_tier_${tier.name.lowercase()}_button"
                )
            }
        }

        // Custom / Bulk work card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.horizontalGradient(listOf(PlasmaViolet, ElectricCyan)),
            containerColor = DeepVioletContainer.copy(alpha = 0.45f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = "Custom or Bulk Editing Packages",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Need monthly retainers, multi-episode series, or bulk creator shorts? Reach out directly for tailored team rates.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            GlassOutlineButton(
                text = "Contact Us For Pricing",
                onClick = onContactForPricing,
                icon = Icons.Rounded.MailOutline,
                accentColor = NeonMagenta,
                modifier = Modifier.fillMaxWidth(),
                testTag = "contact_for_pricing_button"
            )
        }

        GooglePayBadge(
            amountLabel = "G Pay",
            subtitle = "Google Pay is our supported payment option for paid orders and Pro Plan upgrades."
        )
    }
}

@Composable
private fun ProPlanSection(
    isActivePro: Boolean,
    proUrgentEmail: String?,
    onSelectProPlan: (ProPlanType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            eyebrow = "Pro Plan",
            title = "Fast Reply. Priority Queue.",
            subtitle = "Upgrade to Pro for accelerated response times, priority support, and our direct urgent email address unlocked after joining."
        )

        if (isActivePro) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.horizontalGradient(listOf(EmeraldFree, ElectricCyan)),
                containerColor = EmeraldContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = EmeraldFree)
                    Text(
                        text = "PRO MEMBERSHIP ACTIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldFree
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Urgent Support Email Unlocked",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = proUrgentEmail?.ifBlank { "Priority email active in your Dashboard" }
                        ?: "Check your Dashboard for live urgent support contact details.",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = ElectricCyan
                )
            }
        }

        ProPlanType.entries.forEach { plan ->
            val featured = plan == ProPlanType.YEARLY
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = if (featured) ProGlowGradientBrush else GlassBorderBrush,
                containerColor = if (featured) Color(0xE01A1436) else ObsidianCardGlass
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            if (plan.highlightTag != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (featured) DeepVioletContainer else DeepCyanContainer)
                                        .border(
                                            1.dp,
                                            if (featured) NeonMagenta.copy(alpha = 0.7f) else ElectricCyan.copy(alpha = 0.6f),
                                            CircleShape
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = plan.highlightTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (featured) NeonMagenta else ElectricCyan
                                    )
                                }
                            }
                        }
                        Text(
                            text = plan.cadenceNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = plan.priceDisplay,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (featured) NeonMagenta else ElectricCyan
                    )
                }

                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProPerkRow(Icons.Rounded.Bolt, "Fast reply & priority editing queue")
                    ProPerkRow(Icons.Rounded.SupportAgent, "Dedicated priority support")
                    ProPerkRow(Icons.Rounded.MailOutline, "Unlocks direct urgent contact email")
                }

                Spacer(Modifier.height(12.dp))

                GradientPrimaryButton(
                    text = if (isActivePro) "Switch to ${plan.title} (${plan.priceDisplay})" else "Get ${plan.title} Pro (${plan.priceDisplay})",
                    onClick = { onSelectProPlan(plan) },
                    brush = if (featured) ProGlowGradientBrush else Brush.horizontalGradient(listOf(PlasmaViolet, ElectricCyan)),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pro_plan_${plan.name.lowercase()}_button"
                )
            }
        }
    }
}

@Composable
private fun ProPerkRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun OurTeamSection() {
    val previewTeam = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_epd_team_studio)
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            eyebrow = "Studio",
            title = "Our Team"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, GlassBorderBrush, RoundedCornerShape(24.dp))
                .background(ObsidianCardGlass)
        ) {
            AsyncImage(
                model = R.drawable.img_epd_team_studio,
                contentDescription = "Our Team editing studio placeholder",
                placeholder = previewTeam,
                error = previewTeam,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x55090B12), Color(0xDD090B12))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(DeepVioletContainer.copy(alpha = 0.85f))
                        .border(1.dp, GlassBorderBrush, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = "Our Team",
                        tint = ElectricCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Talented editors joining soon",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "We are assembling our next wave of specialist motion designers, colorists, and montage editors.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ContactSectionCta(
    onOpenContactForm: () -> Unit,
    onCustomPricing: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderBrush = BrandGradientBrush,
        contentPadding = PaddingValues(20.dp)
    ) {
        SectionHeader(
            eyebrow = "Direct Contact",
            title = "Message EPD'S OFFICIAL",
            subtitle = "Reach our editing team directly inside this app — no third-party messaging redirects. Ask about custom packages, bulk work, or active orders."
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GradientPrimaryButton(
                text = "Open Contact Form",
                onClick = onOpenContactForm,
                icon = Icons.AutoMirrored.Rounded.Send,
                modifier = Modifier.weight(1f),
                testTag = "open_contact_form_button"
            )
            GlassOutlineButton(
                text = "Custom Quote",
                onClick = onCustomPricing,
                modifier = Modifier.weight(1f),
                accentColor = NeonMagenta,
                testTag = "open_custom_quote_button"
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
            Text(
                text = "All messages sync straight to your client Dashboard.",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}

@Composable
private fun AgencyFooter(
    onJumpServices: () -> Unit,
    onJumpPricing: () -> Unit,
    onJumpPro: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianCardGlassStrong)
            .border(1.dp, ObsidianOutline, RoundedCornerShape(22.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EpdBrandLockup(logoSize = 40.dp)
        Text(
            text = "Professional video editing agency for gaming, YouTube, vlogs, Shorts, Reels, TikToks, and long-form creators.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FooterLink("Services", onJumpServices)
            FooterLink("Pricing", onJumpPricing)
            FooterLink("Pro Plan", onJumpPro)
            FooterLink("Contact", onOpenContact)
        }
        HorizontalDivider(color = ObsidianOutline)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "© 2026 EPD'S OFFICIAL",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Surface(
                onClick = onOpenAdmin,
                shape = CircleShape,
                color = Color(0x18FFFFFF),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("footer_admin_access_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Team Admin Access",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
        color = ElectricCyan,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    )
}
