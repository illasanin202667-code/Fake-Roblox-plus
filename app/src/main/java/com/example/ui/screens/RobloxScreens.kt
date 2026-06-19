package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.viewmodel.RobloxViewModel
import kotlinx.coroutines.delay
import kotlin.math.sin

// Theme Colors for Custom styling
object RobloxColors {
    val DeepGray = Color(0xFF0C0E12)
    val CardBg = Color(0xFF1E232E)
    val CardBorder = Color(0xFF2E3547)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA0A5B5)
    
    val RobuxGold = Color(0xFFFFB300)
    val PremiumPurple = Color(0xFFC054FF)
    
    val KidsBlue = Color(0xFF00E5FF)
    val SelectOrange = Color(0xFFFF7D00)
    val VerifyGold = Color(0xFFFFD700)
}

// Draw custom 2.5D Roblox blocky avatar on Canvas
@Composable
fun RobloxAvatarCanvas(
    user: UserEntity,
    modifier: Modifier = Modifier,
    animationOffset: Float = 0f,
    scale: Float = 1f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f + (sin(animationOffset) * 4f) // Gentle floating animation

        val torsoColor = Color(android.graphics.Color.parseColor(user.torsoColorHex))
        val limbColor = Color(android.graphics.Color.parseColor(user.limbColorHex))
        val headColor = Color(0xFFFFD54F) // Classic yellow Roblox head

        // Scaling factor
        val unit = h / 10f * scale

        // 1. Draw Shadow
        drawOval(
            color = Color(0x3B000000),
            topLeft = Offset(centerX - unit * 2f, h - unit * 1.5f),
            size = androidx.compose.ui.geometry.Size(unit * 4f, unit * 0.8f)
        )

        // 2. Draw Legs
        val legLeftOffset = sin(animationOffset) * unit * 0.3f
        val legRightOffset = -sin(animationOffset) * unit * 0.3f

        // Left Leg
        drawRect(
            color = limbColor,
            topLeft = Offset(centerX - unit * 1.1f, centerY + unit * 1.2f + legLeftOffset),
            size = androidx.compose.ui.geometry.Size(unit * 0.9f, unit * 1.8f)
        )
        // Right Leg
        drawRect(
            color = limbColor,
            topLeft = Offset(centerX + unit * 0.2f, centerY + unit * 1.2f + legRightOffset),
            size = androidx.compose.ui.geometry.Size(unit * 0.9f, unit * 1.8f)
        )

        // 3. Draw Torso
        drawRect(
            color = torsoColor,
            topLeft = Offset(centerX - unit * 1.25f, centerY - unit * 1.2f),
            size = androidx.compose.ui.geometry.Size(unit * 2.5f, unit * 2.4f)
        )

        // Shirt style details
        when (user.shirtStyle) {
            "HOODIE" -> {
                drawRect(
                    color = Color(0xFF222222),
                    topLeft = Offset(centerX - unit * 1.25f, centerY - unit * 1.2f),
                    size = androidx.compose.ui.geometry.Size(unit * 2.5f, unit * 0.3f)
                )
                drawCircle(
                    color = Color.White,
                    radius = unit * 0.1f,
                    center = Offset(centerX - unit * 0.2f, centerY - unit * 0.5f)
                )
                drawCircle(
                    color = Color.White,
                    radius = unit * 0.1f,
                    center = Offset(centerX + unit * 0.2f, centerY - unit * 0.5f)
                )
            }
            "TUXEDO" -> {
                val tuxPath = Path().apply {
                    moveTo(centerX - unit * 0.5f, centerY - unit * 1.2f)
                    lineTo(centerX, centerY - unit * 0.2f)
                    lineTo(centerX + unit * 0.5f, centerY - unit * 1.2f)
                    close()
                }
                drawPath(path = tuxPath, color = Color.White)
                // Bowtie
                drawCircle(color = Color.Red, radius = unit * 0.15f, center = Offset(centerX, centerY - unit * 0.8f))
            }
            else -> {
                // Classic standard decals
                drawRect(
                    color = Color.White,
                    topLeft = Offset(centerX - unit * 0.6f, centerY - unit * 0.7f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.2f, unit * 0.6f)
                )
                drawRect(
                    color = Color.Red,
                    topLeft = Offset(centerX - unit * 0.4f, centerY - unit * 0.5f),
                    size = androidx.compose.ui.geometry.Size(unit * 0.8f, unit * 0.2f)
                )
            }
        }

        // 4. Draw Arms
        // Left Arm
        val armLeftSwing = -sin(animationOffset) * unit * 0.4f
        drawRect(
            color = limbColor,
            topLeft = Offset(centerX - unit * 2.15f, centerY - unit * 1.2f + armLeftSwing),
            size = androidx.compose.ui.geometry.Size(unit * 0.8f, unit * 2.2f)
        )
        // Right Arm
        val armRightSwing = sin(animationOffset) * unit * 0.4f
        drawRect(
            color = limbColor,
            topLeft = Offset(centerX + unit * 1.35f, centerY - unit * 1.2f + armRightSwing),
            size = androidx.compose.ui.geometry.Size(unit * 0.8f, unit * 2.2f)
        )

        // 5. Draw Neck
        drawRect(
            color = headColor,
            topLeft = Offset(centerX - unit * 0.35f, centerY - unit * 1.7f),
            size = androidx.compose.ui.geometry.Size(unit * 0.7f, unit * 0.5f)
        )

        // 6. Draw Head
        drawRoundRect(
            color = headColor,
            topLeft = Offset(centerX - unit * 0.75f, centerY - unit * 2.8f),
            size = androidx.compose.ui.geometry.Size(unit * 1.5f, unit * 1.2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.2f, unit * 0.2f)
        )

        // 7. Draw Face Styles
        val faceEyeY = centerY - unit * 2.4f
        val faceMouthY = centerY - unit * 2.0f
        when (user.faceStyle) {
            "COOL" -> {
                // Sunglasses
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(centerX - unit * 0.5f, faceEyeY - unit * 0.1f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.0f, unit * 0.3f)
                )
                drawCircle(color = Color.White, radius = unit * 0.05f, center = Offset(centerX - unit * 0.3f, faceEyeY))
                drawCircle(color = Color.White, radius = unit * 0.05f, center = Offset(centerX + unit * 0.3f, faceEyeY))
                // Smile line
                drawArc(
                    color = Color.Black,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centerX - unit * 0.2f, faceMouthY),
                    size = androidx.compose.ui.geometry.Size(unit * 0.4f, unit * 0.2f),
                    style = Stroke(width = unit * 0.07f)
                )
            }
            "DERP" -> {
                // Wide derp eyes
                drawCircle(color = Color.White, radius = unit * 0.2f, center = Offset(centerX - unit * 0.3f, faceEyeY))
                drawCircle(color = Color.White, radius = unit * 0.2f, center = Offset(centerX + unit * 0.3f, faceEyeY))
                drawCircle(color = Color.Black, radius = unit * 0.06f, center = Offset(centerX - unit * 0.25f, faceEyeY + unit * 0.05f))
                drawCircle(color = Color.Black, radius = unit * 0.06f, center = Offset(centerX + unit * 0.35f, faceEyeY - unit * 0.05f))
                // Simple straight line mouth
                drawLine(
                    color = Color.Black,
                    start = Offset(centerX - unit * 0.2f, faceMouthY),
                    end = Offset(centerX + unit * 0.2f, faceMouthY),
                    strokeWidth = unit * 0.08f
                )
            }
            "CAT" -> {
                // Blinking eyes
                drawLine(
                    color = Color.Black,
                    start = Offset(centerX - unit * 0.4f, faceEyeY),
                    end = Offset(centerX - unit * 0.2f, faceEyeY),
                    strokeWidth = unit * 0.06f
                )
                drawLine(
                    color = Color.Black,
                    start = Offset(centerX + unit * 0.2f, faceEyeY),
                    end = Offset(centerX + unit * 0.4f, faceEyeY),
                    strokeWidth = unit * 0.06f
                )
                // Cat mouth :3
                val pathCat = Path().apply {
                    moveTo(centerX - unit * 0.15f, faceMouthY)
                    quadraticTo(centerX - unit * 0.08f, faceMouthY + unit * 0.1f, centerX, faceMouthY)
                    quadraticTo(centerX + unit * 0.08f, faceMouthY + unit * 0.1f, centerX + unit * 0.15f, faceMouthY)
                }
                drawPath(path = pathCat, color = Color.Black, style = Stroke(width = unit * 0.06f))
            }
            else -> { // "SMILE" - Classic smile
                drawCircle(color = Color.Black, radius = unit * 0.08f, center = Offset(centerX - unit * 0.3f, faceEyeY))
                drawCircle(color = Color.Black, radius = unit * 0.08f, center = Offset(centerX + unit * 0.3f, faceEyeY))
                // Standard happy smile arc
                drawArc(
                    color = Color.Black,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centerX - unit * 0.4f, faceMouthY - unit * 0.2f),
                    size = androidx.compose.ui.geometry.Size(unit * 0.8f, unit * 0.4f)
                )
            }
        }

        // 8. Draw Accessories
        when (user.headAccessory) {
            "VALKYRIE" -> {
                // Gold crown with cyan glow visual
                drawArc(
                    color = Color(0xFFFFD54F),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centerX - unit * 0.85f, centerY - unit * 3.1f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.7f, unit * 0.6f)
                )
                // Left wing
                val wingPathLeft = Path().apply {
                    moveTo(centerX - unit * 0.7f, centerY - unit * 2.8f)
                    lineTo(centerX - unit * 1.6f, centerY - unit * 3.6f)
                    lineTo(centerX - unit * 1.1f, centerY - unit * 2.4f)
                    close()
                }
                drawPath(path = wingPathLeft, color = Color.White)
                // Right wing
                val wingPathRight = Path().apply {
                    moveTo(centerX + unit * 0.7f, centerY - unit * 2.8f)
                    lineTo(centerX + unit * 1.6f, centerY - unit * 3.6f)
                    lineTo(centerX + unit * 1.1f, centerY - unit * 2.4f)
                    close()
                }
                drawPath(path = wingPathRight, color = Color.White)
            }
            "DOMINUS" -> {
                // Cyber dark hood outline
                drawRoundRect(
                    color = Color(0xFF1E232E),
                    topLeft = Offset(centerX - unit * 0.95f, centerY - unit * 3.0f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.9f, unit * 1.5f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.4f, unit * 0.4f)
                )
                // Inner dark void
                drawCircle(
                    color = Color(0xFF030508),
                    radius = unit * 0.45f,
                    center = Offset(centerX, centerY - unit * 2.2f)
                )
                // Glowing eyes inside void
                drawCircle(color = Color.Red, radius = unit * 0.06f, center = Offset(centerX - unit * 0.18f, centerY - unit * 2.2f))
                drawCircle(color = Color.Red, radius = unit * 0.06f, center = Offset(centerX + unit * 0.18f, centerY - unit * 2.2f))
            }
            "FEDORA" -> {
                // Flat cap brim and top cylinder
                drawRect(
                    color = Color(0xFF222222),
                    topLeft = Offset(centerX - unit * 1.0f, centerY - unit * 2.9f),
                    size = androidx.compose.ui.geometry.Size(unit * 2.0f, unit * 0.15f)
                )
                drawRect(
                    color = Color(0xFF222222),
                    topLeft = Offset(centerX - unit * 0.6f, centerY - unit * 3.4f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.2f, unit * 0.5f)
                )
                // red band
                drawRect(
                    color = Color.Red,
                    topLeft = Offset(centerX - unit * 0.6f, centerY - unit * 3.0f),
                    size = androidx.compose.ui.geometry.Size(unit * 1.2f, unit * 0.1f)
                )
            }
            else -> {
                // Hair styles
                when (user.hairStyle) {
                    "SPIKY" -> {
                        val hairPath = Path().apply {
                            moveTo(centerX - unit * 0.8f, centerY - unit * 2.7f)
                            lineTo(centerX - unit * 0.9f, centerY - unit * 3.2f)
                            lineTo(centerX - unit * 0.4f, centerY - unit * 2.9f)
                            lineTo(centerX, centerY - unit * 3.4f)
                            lineTo(centerX + unit * 0.4f, centerY - unit * 2.9f)
                            lineTo(centerX + unit * 0.9f, centerY - unit * 3.2f)
                            lineTo(centerX + unit * 0.8f, centerY - unit * 2.7f)
                            close()
                        }
                        drawPath(path = hairPath, color = Color(0xFFFFB300)) // Yellow spiky
                    }
                    "BEAUTIFUL" -> {
                        val brownHair = Color(0xFF5D4037)
                        drawRoundRect(
                            color = brownHair,
                            topLeft = Offset(centerX - unit * 0.85f, centerY - unit * 2.9f),
                            size = androidx.compose.ui.geometry.Size(unit * 1.7f, unit * 0.8f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.3f, unit * 0.3f)
                        )
                        // Left bang side extension
                        drawRect(
                            color = brownHair,
                            topLeft = Offset(centerX - unit * 0.9f, centerY - unit * 2.3f),
                            size = androidx.compose.ui.geometry.Size(unit * 0.25f, unit * 0.8f)
                        )
                        // Right bang side extension
                        drawRect(
                            color = brownHair,
                            topLeft = Offset(centerX + unit * 0.65f, centerY - unit * 2.3f),
                            size = androidx.compose.ui.geometry.Size(unit * 0.25f, unit * 0.8f)
                        )
                    }
                    "BLOCKY" -> {
                        // High-tech gray cube hat
                        drawRoundRect(
                            color = Color(0xFF455A64),
                            topLeft = Offset(centerX - unit * 0.85f, centerY - unit * 3.3f),
                            size = androidx.compose.ui.geometry.Size(unit * 1.7f, unit * 0.7f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.05f, unit * 0.05f)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. AGE CHECK / WELCOME ONBOARD
// -------------------------------------------------------------
@Composable
fun AgeCheckScreen(viewModel: RobloxViewModel) {
    var ageValue by remember { mutableStateOf(10f) }
    
    val selectedTierLabel = when {
        ageValue < 9f -> "Roblox Kids (5-8)"
        ageValue < 18f -> "Roblox Select (9-17)"
        else -> "Roblox Verify 18+"
    }
    
    val selectedTierDesc = when {
        ageValue < 9f -> "🎈 Safe environment, full safety, free 200 Robux starting reward, no text chats."
        ageValue < 18f -> "🚀 Moderate text conversations inside active dynamic public places."
        else -> "👑 Verified 18+. Unlock full Text Discussion & high-frequency Voice sound waves!"
    }

    val boxColor = when {
        ageValue < 9f -> RobloxColors.KidsBlue
        ageValue < 18f -> RobloxColors.SelectOrange
        else -> RobloxColors.VerifyGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141922), RobloxColors.DeepGray)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header Image
            Image(
                painter = painterResource(id = R.drawable.roblox_sim_logo),
                contentDescription = "Roblox Premium Logo",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(3.dp, boxColor, RoundedCornerShape(32.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ROBLOX SIMULATOR",
                color = Color.White,
                fontSize = 28.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Secure Sandbox Sandbox & Play Zone Platforms",
                color = RobloxColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Age selector card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                border = BorderStroke(1.dp, RobloxColors.CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "HOW OLD ARE YOU?",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${ageValue.toInt()} YEARS OLD",
                        color = boxColor,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Slider(
                        value = ageValue,
                        onValueChange = { ageValue = it },
                        valueRange = 5f..100f,
                        steps = 95,
                        colors = SliderDefaults.colors(
                            thumbColor = boxColor,
                            activeTrackColor = boxColor,
                            inactiveTrackColor = RobloxColors.CardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Animated badge displaying selection details
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(boxColor.copy(alpha = 0.15f))
                            .border(1.dp, boxColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (ageValue < 9f) Icons.Default.Face else if (ageValue < 18f) Icons.Default.RocketLaunch else Icons.Default.Verified,
                                    contentDescription = "Badge icon",
                                    tint = boxColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedTierLabel,
                                    color = boxColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = selectedTierDesc,
                                color = Color.White,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.setAge(ageValue.toInt()) },
                colors = ButtonDefaults.buttonColors(containerColor = boxColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "CONTINUE TO REGISTRATION",
                    color = if (boxColor == RobloxColors.VerifyGold) Color.Black else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 2. ACCOUNT CREATION & LOGIN
// -------------------------------------------------------------
@Composable
fun LoginRegistrationScreen(viewModel: RobloxViewModel) {
    val username by viewModel.usernameInput.collectAsState()
    val password by viewModel.passwordInput.collectAsState()
    val errorMsg by viewModel.formError.collectAsState()
    
    val selectedAge by viewModel.selectedAge.collectAsState()
    val selectedTier by viewModel.selectedTier.collectAsState()

    val boxColor = when (selectedTier) {
        RobloxTier.KIDS -> RobloxColors.KidsBlue
        RobloxTier.SELECT -> RobloxColors.SelectOrange
        else -> RobloxColors.VerifyGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RobloxColors.DeepGray)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.align(Alignment.Start)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back age selection",
                    tint = Color.White
                )
            }

            Text(
                text = "CREATE ACCOUNT",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Tuned for users aged ${selectedAge ?: 10} (${selectedTier?.label ?: ""})",
                color = boxColor,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                border = BorderStroke(1.dp, RobloxColors.CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Registration warning criteria block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "🔒 SECURITY REQUIREMENTS:",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• English characters only\n• Must contain at least one number (0-9)\n• Must include a symbol (e.g., !, @, #, \$, %)",
                                color = RobloxColors.TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    // Username Input
                    OutlinedTextField(
                        value = username,
                        onValueChange = { viewModel.setUsername(it) },
                        label = { Text("Username") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = boxColor,
                            unfocusedBorderColor = RobloxColors.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = boxColor,
                            unfocusedLabelColor = RobloxColors.TextSecondary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.setPassword(it) },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = boxColor,
                            unfocusedBorderColor = RobloxColors.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = boxColor,
                            unfocusedLabelColor = RobloxColors.TextSecondary
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { viewModel.registerOrLogin() }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg ?: "",
                            color = Color(0xFFFF5252),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { viewModel.registerOrLogin() },
                        colors = ButtonDefaults.buttonColors(containerColor = boxColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "REGISTER & CUSTOMIZE AVATAR",
                            color = if (boxColor == RobloxColors.VerifyGold) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 3. AVATAR CREATION
// -------------------------------------------------------------
@Composable
fun AvatarCreatorScreen(viewModel: RobloxViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val boxColor = when (currentUser?.tier) {
        "KIDS" -> RobloxColors.KidsBlue
        "SELECT" -> RobloxColors.SelectOrange
        else -> RobloxColors.VerifyGold
    }

    // Temporary customization states
    var torsoColor by remember { mutableStateOf("#3080ff") }
    var limbColor by remember { mutableStateOf("#e0e0e0") }
    var faceStyle by remember { mutableStateOf("SMILE") }
    var hairStyle by remember { mutableStateOf("SPIKY") }
    var bodyType by remember { mutableStateOf("R6") }

    // Floating animation offset
    val infiniteTransition = rememberInfiniteTransition(label = "avatar")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = Math.PI.toFloat() * 2,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "avatar_walk"
    )

    // Option colors list
    val torsoColorsList = listOf("#3080ff", "#2ecc71", "#e74c3c", "#f1c40f", "#34495e", "#9b59b6")
    val limbColorsList = listOf("#e0e0e0", "#f8f9fa", "#2c3e50", "#e67e22", "#1abc9c")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RobloxColors.DeepGray)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CUSTOMIZE YOUR AVATAR",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Design your virtual Roblox gaming character",
                color = RobloxColors.TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
            )

            // Current rendered canvas preview
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF141922))
                    .border(2.dp, boxColor, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Mock user object for reactive Canvas preview
                val previewUser = UserEntity(
                    username = currentUser?.username ?: "Player",
                    passwordHash = "",
                    age = 10,
                    tier = "SELECT",
                    torsoColorHex = torsoColor,
                    limbColorHex = limbColor,
                    faceStyle = faceStyle,
                    hairStyle = hairStyle,
                    bodyType = bodyType
                )
                RobloxAvatarCanvas(user = previewUser, modifier = Modifier.fillMaxSize(), animationOffset = waveOffset, scale = 1.2f)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Custom controls
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                border = BorderStroke(1.dp, RobloxColors.CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Torso blocky color selector
                    Column {
                        Text("Torso Block Color", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            torsoColorsList.forEach { colHex ->
                                val active = torsoColor == colHex
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(android.graphics.Color.parseColor(colHex)))
                                        .border(
                                            if (active) 2.dp else 1.dp,
                                            if (active) Color.White else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { torsoColor = colHex }
                                )
                            }
                        }
                    }

                    // Limbs color selector
                    Column {
                        Text("Limbs Color", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            limbColorsList.forEach { colHex ->
                                val active = limbColor == colHex
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(android.graphics.Color.parseColor(colHex)))
                                        .border(
                                            if (active) 2.dp else 1.dp,
                                            if (active) Color.White else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { limbColor = colHex }
                                )
                            }
                        }
                    }

                    // Facial styles
                    Column {
                        Text("Facial Expression Decal", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("SMILE", "COOL", "CAT", "DERP").forEach { style ->
                                val active = faceStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) boxColor else Color.White.copy(alpha = 0.05f))
                                        .clickable { faceStyle = style }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = style,
                                        color = if (active) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Hair style
                    Column {
                        Text("Default Hair Style", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("SPIKY", "BEAUTIFUL", "BLOCKY").forEach { style ->
                                val active = hairStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) boxColor else Color.White.copy(alpha = 0.05f))
                                        .clickable { hairStyle = style }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = style,
                                        color = if (active) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Body type package
                    Column {
                        Text("Default Package / Sizing Dimensions", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf("R6" to "R6 Blocky (Traditional)", "R15" to "R15 High-Definition").forEach { (typeKey, label) ->
                                val active = bodyType == typeKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) boxColor else Color.White.copy(alpha = 0.05f))
                                        .clickable { bodyType = typeKey }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) Color.Black else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.saveAvatarCustomization(
                        torsoColor, limbColor, faceStyle, hairStyle, bodyType
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = boxColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "SAVE & GO TO DASHBOARD",
                    color = if (boxColor == RobloxColors.VerifyGold) Color.Black else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 4. MAIN DASHBOARD / PROFILE / SHOP
// -------------------------------------------------------------
@Composable
fun DashboardScreen(viewModel: RobloxViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val scrollState = rememberScrollState()

    val boxColor = when (currentUser?.tier) {
        "KIDS" -> RobloxColors.KidsBlue
        "SELECT" -> RobloxColors.SelectOrange
        else -> RobloxColors.VerifyGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RobloxColors.DeepGray)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Profile & Balance Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(boxColor.copy(alpha = 0.15f), Color.Transparent)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Tiny user circular avatar
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF141922))
                                .border(1.5.dp, boxColor, CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            currentUser?.let {
                                RobloxAvatarCanvas(user = it, modifier = Modifier.fillMaxSize())
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentUser?.username ?: "Player",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (currentUser?.isPremium == true) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Stars,
                                        contentDescription = "Premium Status Indicator",
                                        tint = RobloxColors.PremiumPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            // Tier info display
                            Badge(
                                containerColor = boxColor.copy(alpha = 0.2f),
                                contentColor = boxColor
                            ) {
                                Text(
                                    text = when (currentUser?.tier) {
                                        "KIDS" -> "Roblox Kids 🧸"
                                        "SELECT" -> "Roblox Select ⭐"
                                        else -> "Roblox Verify (18+ Verified)"
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Logout Button
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Exit to onboarding screen",
                            tint = Color.White
                        )
                    }
                }
            }

            // Robux balance display panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                border = BorderStroke(1.dp, RobloxColors.CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("CURRENT BALANCE", color = RobloxColors.TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            // Custom drawn Robux Hexagon icon
                            Canvas(modifier = Modifier.size(24.dp)) {
                                val gold = RobloxColors.RobuxGold
                                val path = Path().apply {
                                    moveTo(size.width / 2f, 0f)
                                    lineTo(size.width, size.height * 0.25f)
                                    lineTo(size.width, size.height * 0.75f)
                                    lineTo(size.width / 2f, size.height)
                                    lineTo(0f, size.height * 0.75f)
                                    lineTo(0f, size.height * 0.25f)
                                    close()
                                }
                                drawPath(path = path, color = gold)
                                drawCircle(color = Color.Black, radius = size.width * 0.25f, center = center)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${currentUser?.robux ?: 0} ROBUX",
                                color = RobloxColors.RobuxGold,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Row {
                        // Gift Kids 200 Robux warning
                        if (currentUser?.tier == "KIDS") {
                            Button(
                                onClick = { viewModel.addRobuxFree(200) },
                                colors = ButtonDefaults.buttonColors(containerColor = RobloxColors.KidsBlue),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("Get +200 🎁", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.addRobuxFree(100) },
                                colors = ButtonDefaults.buttonColors(containerColor = RobloxColors.CardBorder),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("Add +100", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // ROBLOX PREMIUM SIMULATOR AD
            if (currentUser?.isPremium == false) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF2E0854), Color(0xFF140528))
                            )
                        )
                        .border(1.5.dp, RobloxColors.PremiumPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable { viewModel.buyRobuxPremium() }
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = "Subscription Shield Icon",
                                    tint = RobloxColors.PremiumPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "ROBLOX PREMIUM",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Subscribe for $4.99/mo to get active exclusive benefits:\n• 1,000 Robux instantly\n• Distinct premium username crown 🌟",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RobloxColors.PremiumPurple),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "JOIN NOW",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                // Active subscription confirmation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(RobloxColors.PremiumPurple.copy(alpha = 0.15f))
                        .border(1.dp, RobloxColors.PremiumPurple, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Premium verified",
                            tint = RobloxColors.PremiumPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "🌟 ROBLOX PREMIUM MEMBER: active across sandbox simulators!",
                            color = RobloxColors.PremiumPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // SHOPPING VIRTUAL CATALOG
            Text(
                text = "AVATAR CATALOG STORE",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 22.dp, top = 20.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                viewModel.shopItems.forEach { item ->
                    val hasItem = when (item.id) {
                        "valk" -> currentUser?.headAccessory == "VALKYRIE"
                        "dom" -> currentUser?.headAccessory == "DOMINUS"
                        "fed" -> currentUser?.headAccessory == "FEDORA"
                        "speed" -> currentUser?.hasSpeedCoil == true
                        "grav" -> currentUser?.hasGravityCoil == true
                        "vip" -> currentUser?.hasVipPass == true
                        else -> false
                    }

                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                        border = BorderStroke(1.dp, if (hasItem) boxColor else RobloxColors.CardBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Mini Item Icon placeholder
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (item.id) {
                                        "valk" -> Icons.Default.Shield
                                        "dom" -> Icons.Default.Face
                                        "fed" -> Icons.Default.DirectionsRun
                                        "speed" -> Icons.Default.Bolt
                                        "grav" -> Icons.Default.VerticalAlignTop
                                        else -> Icons.Default.Stars
                                    },
                                    contentDescription = "Gear Item icon drawing",
                                    tint = if (hasItem) boxColor else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = item.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = item.description,
                                color = RobloxColors.TextSecondary,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.height(24.dp).padding(top = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (hasItem) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(boxColor.copy(alpha = 0.2f))
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("EQUIPPED", color = boxColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.purchaseShopItem(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RobloxColors.RobuxGold),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${item.price} R$",
                                        color = Color.Black,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // PLACES TO PLAY EXPLORE
            Text(
                text = "PRACTICAL PLAY CLANS",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 22.dp, top = 24.dp, bottom = 8.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                viewModel.playablePlaces.forEach { place ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.enterPlace(place) },
                        colors = CardDefaults.cardColors(containerColor = RobloxColors.CardBg),
                        border = BorderStroke(1.dp, RobloxColors.CardBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Icon Card
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(android.graphics.Color.parseColor(place.colorHex))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (place.id) {
                                        "adopt" -> Icons.Default.Pets
                                        "disaster" -> Icons.Default.Storm
                                        "murder" -> Icons.Default.Gavel
                                        else -> Icons.Default.Thunderstorm
                                    },
                                    contentDescription = "Place Symbol image",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = place.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = place.description,
                                    color = RobloxColors.TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.People,
                                        contentDescription = "Active players count multiplier",
                                        tint = RobloxColors.TextSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${(1450..9200).random()} playing • Reward: ${place.coinsToReward} R$",
                                        color = RobloxColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Launch play zone simulator",
                                tint = Color.Green,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 5. GAME ENGINE / ACTIVE PLACE ENVIRONMENT SCREEN
// -------------------------------------------------------------
@Composable
fun PlaceActiveScreen(viewModel: RobloxViewModel, onExit: () -> Unit) {
    val currentUser by viewModel.currentUser.collectAsState()
    val place by viewModel.activePlace.collectAsState()
    val chatHistory by viewModel.chatMessages.collectAsState()
    val isMicEnabled by viewModel.isMicEnabled.collectAsState()

    var chatInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    val boxColor = when (currentUser?.tier) {
        "KIDS" -> RobloxColors.KidsBlue
        "SELECT" -> RobloxColors.SelectOrange
        else -> RobloxColors.VerifyGold
    }

    // Canvas character position variables
    var playerX by remember { mutableStateOf(150f) }
    var playerY by remember { mutableStateOf(200f) }
    var scoreCoins by remember { mutableStateOf(0) }

    // Spawn parameters for Collectable Stars
    var starX by remember { mutableStateOf(400f) }
    var starY by remember { mutableStateOf(120f) }

    // Spawn meteor (Natural Disaster only)
    var meteorX by remember { mutableStateOf(300f) }
    var meteorY by remember { mutableStateOf(0f) }
    var showExplosionAlert by remember { mutableStateOf(false) }

    // Spawn chaser NPC (Murder Mystery only)
    var chaserX by remember { mutableStateOf(50f) }
    var chaserY by remember { mutableStateOf(50f) }

    // Gear modifiers
    val runVelocity = if (currentUser?.hasSpeedCoil == true) 18f else 10f
    val verticalMultiplier = if (currentUser?.hasGravityCoil == true) 25f else 15f

    // Stagger animation walking float
    var walkTimer by remember { mutableStateOf(0f) }

    // Game logic loop update ticks
    LaunchedEffect(place) {
        while (true) {
            delay(50)
            walkTimer += 0.35f

            // A. Move stars collision detection
            val dx = playerX - starX
            val dy = playerY - starY
            val distance = Math.sqrt((dx * dx + dy * dy).toDouble())
            if (distance < 38.0) {
                scoreCoins += 5
                starX = (80..520).random().toFloat()
                starY = (60..280).random().toFloat()
            }

            // B. Natural Disaster Meteor hazard updates
            if (place?.id == "disaster") {
                meteorY += 12f
                if (meteorY > 360f) {
                    meteorY = 0f
                    meteorX = (50..550).random().toFloat()
                }

                // Check meteor impact collision
                val mDx = playerX - meteorX
                val mDy = playerY - meteorY
                val mDistance = Math.sqrt((mDx * mDx + mDy * mDy).toDouble())
                if (mDistance < 40.0) {
                    // Exploded! Show alert splash
                    showExplosionAlert = true
                    playerX = 150f
                    playerY = 200f
                    meteorY = 0f
                    delay(800)
                    showExplosionAlert = false
                }
            }

            // C. Murder Mystery Chaser follow algorithm
            if (place?.id == "murder") {
                val speedMm = 4.2f
                if (chaserX < playerX) chaserX += speedMm else chaserX -= speedMm
                if (chaserY < playerY) chaserY += speedMm else chaserY -= speedMm

                // Collision checking
                val cDx = playerX - chaserX
                val cDy = playerY - chaserY
                val cDistance = Math.sqrt((cDx * cDx + cDy * cDy).toDouble())
                if (cDistance < 32.0) {
                    showExplosionAlert = true
                    playerX = 150f
                    playerY = 200f
                    chaserX = 50f
                    chaserY = 50f
                    delay(800)
                    showExplosionAlert = false
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RobloxColors.DeepGray)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExit) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit active simulator gameplay", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = place?.name ?: "Game Place",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Score Coin: $scoreCoins",
                            color = RobloxColors.RobuxGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Speed Coil and Gravity Coil visual indicators
                    if (currentUser?.hasSpeedCoil == true) {
                        Icon(Icons.Default.Bolt, contentDescription = "Speed Active", tint = Color.Cyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    if (currentUser?.hasGravityCoil == true) {
                        Icon(Icons.Default.VerticalAlignTop, contentDescription = "Gravity jump active", tint = Color.Green, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("LEAVE GAME", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Game Sandbox Engine Arena (Canvas)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(Color(0xFF13151D))
                    .border(2.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw environment grids
                    val gridSpace = 40f
                    for (i in 0..(size.width / gridSpace).toInt()) {
                        drawLine(
                            color = Color(0x0CFFFFFF),
                            start = Offset(i * gridSpace, 0f),
                            end = Offset(i * gridSpace, size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (i in 0..(size.height / gridSpace).toInt()) {
                        drawLine(
                            color = Color(0x0CFFFFFF),
                            start = Offset(0f, i * gridSpace),
                            end = Offset(size.width, i * gridSpace),
                            strokeWidth = 1f
                        )
                    }

                    // 1. Draw Simulated target bonus Star to fetch
                    drawCircle(color = RobloxColors.RobuxGold, radius = 14f, center = Offset(starX, starY))
                    drawCircle(color = Color.White, radius = 6f, center = Offset(starX, starY))

                    // 2. Draw Natural Disaster hazards
                    if (place?.id == "disaster") {
                        drawCircle(
                            color = Color(0xFFE65100),
                            radius = 24f,
                            center = Offset(meteorX, meteorY)
                        )
                    }

                    // 3. Draw Murder chaser NPC
                    if (place?.id == "murder") {
                        drawCircle(color = Color(0xFFC34A36), radius = 15f, center = Offset(chaserX, chaserY))
                        // Drawn glowing devil eyes of murderer
                        drawCircle(color = Color.Black, radius = 4f, center = Offset(chaserX - 4f, chaserY - 2f))
                        drawCircle(color = Color.Black, radius = 4f, center = Offset(chaserX + 4f, chaserY - 2f))
                    }
                }

                // Render dynamic visual splash notifications
                if (showExplosionAlert) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Red.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (place?.id == "disaster") "💥 METEOR IMPACT EXPLOSION!" else "💀 HUNTED DOWN!",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Render customized user avatar inside Canvas coordinate position
                currentUser?.let { user ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (playerX / 600f * 320f).dp,  // Simple normalized coordinates mapping
                                y = (playerY / 400f * 200f).dp
                            )
                            .size(60.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                user.username,
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                            // Speak bubble animation in Verify Voice Chat
                            if (isMicEnabled && user.tier == "VERIFY") {
                                Row(
                                    modifier = Modifier
                                        .background(Color.Green, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Mic, "Talking indicators", tint = Color.Black, modifier = Modifier.size(8.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("SPEAKING", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            RobloxAvatarCanvas(
                                user = user,
                                modifier = Modifier.size(40.dp),
                                animationOffset = walkTimer
                            )
                        }
                    }
                }
            }

            // Control joystick DPAD and Active Chat System Split Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF0F1218))
            ) {
                // Left Column: Virtual Controller
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "JOYSTICK PAD",
                        color = RobloxColors.TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // D-PAD Controller layout
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { playerY = (playerY - runVelocity).coerceAtLeast(10f) },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move player up", tint = Color.White)
                        }

                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            IconButton(
                                onClick = { playerX = (playerX - runVelocity).coerceAtLeast(10f) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .size(36.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Move player left", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(36.dp))
                            IconButton(
                                onClick = { playerX = (playerX + runVelocity).coerceAtMost(560f) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .size(36.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Move player right", tint = Color.White)
                            }
                        }

                        IconButton(
                            onClick = { playerY = (playerY + runVelocity).coerceAtMost(340f) },
                            modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .size(36.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move player down", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // JUMP BUTTON (Simulates gravity jumps!)
                    Button(
                        onClick = {
                            playerY = (playerY - verticalMultiplier).coerceAtLeast(10f)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = boxColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        Text("VIRTUAL JUMP ⇧", color = if (boxColor == RobloxColors.VerifyGold) Color.Black else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(Color.White.copy(alpha = 0.08f))
                )

                // Right Column: Dynamic Realtime Chat Zone
                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxHeight()
                        .padding(8.dp)
                ) {
                    val tier = currentUser?.tier ?: "SELECT"
                    
                    if (tier == "KIDS") {
                        // Roblox Kids disabled chat screen safeguard
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.03f))
                                .clip(RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Child privacy lock",
                                    tint = RobloxColors.KidsBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "🔒 Text chat is disabled for Roblox Kids safety.",
                                    color = RobloxColors.KidsBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Active Chat Window (For SELECT or VERIFY)
                        Column(modifier = Modifier.fillMaxSize()) {
                            
                            // Headers for Active Communication channels
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "PUBLIC SERVER CHAT",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                // Roblox Verify Custom voice feature toggler
                                if (tier == "VERIFY") {
                                    IconButton(
                                        onClick = { viewModel.toggleVoiceMic() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                                            contentDescription = "Toggle secure voice channel",
                                            tint = if (isMicEnabled) Color.Green else Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Scrolling messages
                            val listState = rememberLazyListState()
                            LaunchedEffect(chatHistory.size) {
                                if (chatHistory.isNotEmpty()) {
                                    listState.animateScrollToItem(chatHistory.size - 1)
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                items(chatHistory) { msg ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "[${msg.sender}]: ",
                                            color = if (msg.isUser) boxColor else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = msg.text,
                                            color = RobloxColors.TextSecondary,
                                            fontSize = 9.sp,
                                            lineHeight = 11.sp
                                        )
                                        if (msg.isVoiceActive && tier == "VERIFY") {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.VolumeUp,
                                                contentDescription = "User is active on mic channel",
                                                tint = Color.Green,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Send Input
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text("Chat here...", fontSize = 10.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = boxColor,
                                        unfocusedBorderColor = RobloxColors.CardBorder,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedLabelColor = boxColor,
                                        unfocusedLabelColor = RobloxColors.TextSecondary
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        viewModel.sendChatMessage(chatInput)
                                        chatInput = ""
                                        keyboardController?.hide()
                                    })
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        viewModel.sendChatMessage(chatInput)
                                        chatInput = ""
                                        keyboardController?.hide()
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(boxColor)
                                        .size(34.dp)
                                ) {
                                    Icon(Icons.Default.Send, "submit chat message", tint = Color.Black, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 6. BLOCKED SCREEN OVERLAY (AUTHENTIC ROBLOX BAN NOTIFICATION)
// -------------------------------------------------------------
@Composable
fun BlockedAccountScreen(viewModel: RobloxViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0C))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24)),
            border = BorderStroke(2.dp, Color.Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Red Warning Triangle
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Violation warning indicator symbol",
                        tint = Color.Red,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MEMBERSHIP TERMINED / BLOCKED",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Your account has been blocked for violating the rules.",
                    color = Color(0xFFFF8A80),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Divider(color = Color.White.copy(alpha = 0.1f))

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "User offending login: ${currentUser?.username ?: "TerminatedPlayer"}",
                        color = RobloxColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Roblox Tier applied: ${currentUser?.tier ?: "SELECT"}",
                        color = RobloxColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Violation: Inappropriate language detected. Roblox Simulator maintains strict, secure chat guardrail channels for younger users.",
                        color = RobloxColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "I UNDERSTAND, LOG OUT & RETRY",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
