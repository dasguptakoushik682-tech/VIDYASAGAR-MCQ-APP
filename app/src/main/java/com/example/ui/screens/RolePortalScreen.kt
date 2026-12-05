package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InstituteSettings
import com.example.data.model.UserRole
import com.example.ui.components.VidyasagarBrandEmblem
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldPass
import com.example.ui.theme.HeroNavyGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBlueMuted
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RolePortalScreen(
    settings: InstituteSettings,
    examCount: Int,
    studentCount: Int,
    isCloudConnected: Boolean = false,
    cloudEmail: String? = null,
    cloudRole: UserRole? = null,
    isSigningIn: Boolean = false,
    onGoogleSignIn: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    onSelectRole: (UserRole) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroNavyGlow.copy(alpha = 0.9f),
                            ObsidianSurface.copy(alpha = 0.7f),
                            ObsidianBlack
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.34f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    )
                )
            }
            .systemBarsPadding()
    ) {
        val isWideScreen = maxWidth >= 840.dp
        val showFullTopLinks = maxWidth >= 560.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navbar matching reference landing screen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1220.dp)
                    .padding(horizontal = if (isWideScreen) 32.dp else 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                VidyasagarBrandEmblem(
                    instituteName = settings.instituteName.substringBefore(" ").ifBlank { "VIDYASAGAR" },
                    subtitle = "INSTITUTE"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (showFullTopLinks) 8.dp else 4.dp)
                ) {
                    if (showFullTopLinks) {
                        TextButton(
                            onClick = { onSelectRole(UserRole.STUDENT) },
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonOutline,
                                contentDescription = "Student Quick Access",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Student", color = TextPrimary)
                        }
                        TextButton(
                            onClick = { onSelectRole(UserRole.TEACHER) },
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Teacher Quick Access",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Teacher", color = TextPrimary)
                        }
                    }

                    OutlinedButton(
                        onClick = { if (isCloudConnected) onGoogleSignOut() else onGoogleSignIn() },
                        enabled = !isSigningIn,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCloudConnected) EmeraldPass.copy(alpha = 0.6f) else ObsidianBorder
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .pointerHoverIcon(PointerIcon.Hand)
                            .testTag("google_cloud_sync_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = SkyBlueBright,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isCloudConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = if (isCloudConnected) "Cloud Sync Connected" else "Connect Google Cloud Sync",
                                tint = if (isCloudConnected) EmeraldPass else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isSigningIn -> "Connecting..."
                                isCloudConnected -> cloudRole?.label?.take(7) ?: "Synced"
                                else -> "Cloud Sign-In"
                            },
                            color = if (isCloudConnected) EmeraldPass else TextPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = { onSelectRole(UserRole.ADMIN) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Admin Portal",
                            tint = SkyBlueBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Admin",
                            color = SkyBlueBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.4f))

            // Centered Hero & Responsive Role Portal Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1160.dp)
                    .padding(
                        horizontal = if (isWideScreen) 32.dp else 18.dp,
                        vertical = if (isWideScreen) 44.dp else 26.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Pill Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SkyBlueMuted.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SkyBlueBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "AI-Powered Examination Platform",
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyBlueBright
                        )
                    }
                }

                // Hero Headline
                val heroText = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) {
                        append("The Future of ")
                    }
                    withStyle(SpanStyle(color = SkyBluePrimary)) {
                        append("Examinations")
                    }
                    withStyle(SpanStyle(color = TextPrimary)) {
                        append(" is Here")
                    }
                }

                Text(
                    text = heroText,
                    fontSize = if (isWideScreen) 46.sp else 32.sp,
                    lineHeight = if (isWideScreen) 54.sp else 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 780.dp)
                )

                Text(
                    text = "Create exams from PDFs, images, or camera scans. Automatic evaluation, anti-cheating protection, dual-language support, and real-time monitoring — all in one professional platform.",
                    style = if (isWideScreen) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 680.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortalFeatureChip(Icons.Filled.AutoAwesome, "$examCount Exams Ready")
                    PortalFeatureChip(Icons.Filled.School, "$studentCount Scholars")
                    PortalFeatureChip(Icons.Filled.Translate, "EN & বাংলা Bilingual")
                    if (isCloudConnected && !cloudEmail.isNullOrBlank()) {
                        PortalFeatureChip(Icons.Filled.CloudDone, "Cloud: $cloudEmail")
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Role Cards: 3 Columns on Laptop (>= 840dp), Stacked vertically on Mobile
                if (isWideScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RoleSelectionCard(
                            title = "Student Portal",
                            subtitle = "Enter directly with zero sign-in. Choose English or বাংলা, take timed exams, and view results & performance charts.",
                            icon = Icons.Filled.School,
                            accentColor = SkyBluePrimary,
                            isProtected = false,
                            testTag = "portal_student_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onSelectRole(UserRole.STUDENT) }
                        )
                        RoleSelectionCard(
                            title = "Teacher Portal",
                            subtitle = "Passcode protected. Create exams manually or from PDF/Camera OCR, sync bilingual EN/বাংলা drafts & publish.",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accentColor = EmeraldPass,
                            isProtected = true,
                            testTag = "portal_teacher_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onSelectRole(UserRole.TEACHER) }
                        )
                        RoleSelectionCard(
                            title = "Administrator Portal",
                            subtitle = "Passcode protected. Manage exams, monitor violations, override marks with audit logs, analytics & PDF/Excel exports.",
                            icon = Icons.Filled.AdminPanelSettings,
                            accentColor = AmberWarn,
                            isProtected = true,
                            testTag = "portal_admin_button",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onSelectRole(UserRole.ADMIN) }
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoleSelectionCard(
                            title = "Student Portal",
                            subtitle = "Register name & semester with no sign-in, choose English or বাংলা, take timed exams, and view results & charts.",
                            icon = Icons.Filled.School,
                            accentColor = SkyBluePrimary,
                            isProtected = false,
                            testTag = "portal_student_button",
                            onClick = { onSelectRole(UserRole.STUDENT) }
                        )
                        RoleSelectionCard(
                            title = "Teacher Portal",
                            subtitle = "Passcode protected. Build exams manually or extract via PDF & Camera OCR, sync bilingual drafts & publish.",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accentColor = EmeraldPass,
                            isProtected = true,
                            testTag = "portal_teacher_button",
                            onClick = { onSelectRole(UserRole.TEACHER) }
                        )
                        RoleSelectionCard(
                            title = "Administrator Portal",
                            subtitle = "Passcode protected. Full institute control: live monitor, unlock/fail violations, marks override, charts & exports.",
                            icon = Icons.Filled.AdminPanelSettings,
                            accentColor = AmberWarn,
                            isProtected = true,
                            testTag = "portal_admin_button",
                            onClick = { onSelectRole(UserRole.ADMIN) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSelectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isProtected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (isProtected) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Passcode Protected",
                            tint = accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Enter $title",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PortalFeatureChip(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SkyBlueBright,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}
