package com.example.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.auth.AuthUiState
import com.example.auth.AuthViewModel
import com.example.components.GlassCard
import com.example.components.GlowButton
import com.example.components.GlowingTextField
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Fluid cosmic dust / floating micro-particles background
@Composable
fun AnimatedParticleBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "Particles")

    val offset1 by infiniteTransition.animateValue(
        initialValue = Offset(150f, 1800f),
        targetValue = Offset(300f, -100f),
        typeConverter = Offset.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "P1"
    )
    val offset2 by infiniteTransition.animateValue(
        initialValue = Offset(900f, 2100f),
        targetValue = Offset(700f, -150f),
        typeConverter = Offset.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "P2"
    )
    val offset3 by infiniteTransition.animateValue(
        initialValue = Offset(450f, 1400f),
        targetValue = Offset(950f, -100f),
        typeConverter = Offset.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "P3"
    )
    val offset4 by infiniteTransition.animateValue(
        initialValue = Offset(1000f, 1000f),
        targetValue = Offset(100f, -100f),
        typeConverter = Offset.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "P4"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Draw soft ambient glowing background orbs
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = 140f,
            center = offset1
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.04f),
            radius = 100f,
            center = offset2
        )
        drawCircle(
            color = GlowNeonLime.copy(alpha = 0.03f),
            radius = 160f,
            center = offset3
        )
        drawCircle(
            color = GlowSoftPurple.copy(alpha = 0.04f),
            radius = 200f,
            center = offset4
        )
    }
}

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepMatteBlack),
        contentAlignment = Alignment.Center
    ) {
        // Active visual particles
        AnimatedParticleBackground()

        // Soft center lighting glow
        Box(
            modifier = Modifier
                .size(350.dp)
                .blur(80.dp)
                .alpha(0.12f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlowSoftPurple, Color.Transparent),
                        radius = 450f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // VONIK Bespoke Logo branding
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF141414))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(32.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                // Custom drawn abstract sound letter symbol for VONIK logo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.15f, size.height * 0.15f)
                        lineTo(size.width * 0.50f, size.height * 0.85f)
                        lineTo(size.width * 0.85f, size.height * 0.15f)
                    }
                    drawPath(
                        path = p,
                        color = GlowNeonLime,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 12f,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                        )
                    )
                    // Draw digital glowing dot
                    drawCircle(
                        color = PureWhite,
                        radius = 8f,
                        center = Offset(size.width * 0.5f, size.height * 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Brand Titles
            Text(
                text = "VONIK | GANNY",
                color = PureWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Music",
                color = GlowNeonLime,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 8.bpxOffsetForLetterSpacingCorrection()) // Subtle nudge right
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Modern slogan
            Text(
                text = "“Sua música. Sua vibe. Seu universo.”",
                color = MutedText,
                fontSize = 15.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(80.dp))

            // ENTRAR Button
            GlowButton(
                text = "ENTRAR",
                onClick = onNavigateToLogin,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .testTag("enter_app_button")
            )
        }
    }
}

// Inline helper extension for subtle alignment correction
@Composable
private fun Int.bpxOffsetForLetterSpacingCorrection() = dp

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authState by viewModel.uiState.collectAsState()
    
    var isSignUpMode by remember { mutableStateOf(false) }
    
    // Form fields State
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    
    // Dialog overlays trigger states
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var showGoogleDialog by remember { mutableStateOf(false) }

    // Intercept active login state
    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            onLoginSuccess()
        } else if (authState is AuthUiState.Error) {
            Toast.makeText(context, (authState as AuthUiState.Error).message, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepMatteBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        AnimatedParticleBackground()

        // Top Gradient glow
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(250.dp)
                .blur(50.dp)
                .alpha(0.08f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GlowNeonLime, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header Mini Logo
            Text(
                text = "VONIK",
                color = PureWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Text(
                text = "EXPERIÊNCIA PREMIUM",
                color = MutedText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 48.dp)
            )

            // Glassmorphic Authentication Card Frame
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessLow))
            ) {
                Text(
                    text = if (isSignUpMode) "Criar Conta" else "Iniciar Sessão",
                    color = FrostWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                if (isSignUpMode) {
                    GlowingTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Nome completo",
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Nome", tint = MutedText) },
                        testTag = "name_input"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                GlowingTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "E-mail",
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "E-mail", tint = MutedText) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    testTag = "email_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                GlowingTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Senha",
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Senha", tint = MutedText) },
                    isPasswordField = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    testTag = "password_input"
                )

                // Forgot password trigger link
                if (!isSignUpMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Esqueceu sua senha?",
                            color = GlowNeonLime,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .testTag("forgot_password_link")
                                .clickable { showForgotPasswordDialog = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Primary submit Flow Button
                if (authState is AuthUiState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GlowNeonLime)
                    }
                } else {
                    GlowButton(
                        text = if (isSignUpMode) "CADASTRAR" else "ENTRAR",
                        onClick = {
                            if (isSignUpMode) {
                                viewModel.signUp(email, password, name)
                            } else {
                                viewModel.login(email, password)
                            }
                        },
                        testTag = "submit_auth_button"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Account sign-up selector toggle link
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSignUpMode) "Já tem conta? Faça Login" else "Não tem conta? Cadastre-se",
                        color = MutedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .testTag("auth_mode_toggle_link")
                            .clickable { isSignUpMode = !isSignUpMode }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Or separator line details
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0x22FFFFFF)))
                Text(
                    text = "OU",
                    color = MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0x22FFFFFF)))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Google Authentication Button Premium
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_login_button")
                    .clickable { showGoogleDialog = true },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Reusable official Google shape canvas to replace static public icon references
                    GoogleColorGlowIcon_Canvas(modifier = Modifier.size(24.dp))
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Continuar com o Google",
                        color = Color(0xFF1F1F1F),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Active Dialog overlays:
        // Dialog 1: Forgot Password Logic flow
        if (showForgotPasswordDialog) {
            ForgotPasswordFlowDialog(
                viewModel = viewModel,
                onDismiss = { showForgotPasswordDialog = false }
            )
        }

        // Dialog 2: Dialog simulation representing the real Google identity credentials pickup
        if (showGoogleDialog) {
            GoogleSignDialogSim(
                onGoogleSignIn = { googleEmail, googleName ->
                    showGoogleDialog = false
                    viewModel.loginGoogle(
                        email = googleEmail,
                        name = googleName,
                        photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150" // generic profile avatar unsplash
                    )
                },
                onDismiss = { showGoogleDialog = false }
            )
        }
    }
}

// Google Graphic Vector drawing cleanly
@Composable
fun GoogleColorGlowIcon_Canvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.width / 2
        // Draw elegant circular shape resembling Google icon path segments simply
        drawCircle(
            color = Color(0xFF4285F4),
            radius = radius * 0.9f
        )
        // Middle inner white letter "G" shape simple drawing
        drawRect(
            color = Color.White,
            topLeft = Offset(radius * 0.8f, radius * 0.8f),
            size = androidx.compose.ui.geometry.Size(radius * 0.7f, radius * 0.4f)
        )
    }
}

@Composable
fun ForgotPasswordFlowDialog(
    viewModel: AuthViewModel,
    onDismiss: () -> Unit
) {
    var resetEmail by remember { mutableStateOf("") }
    var recoverySentStatus by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }
    var inProgress by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, Color(0x33FFFFFF)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Recuperar Senha",
                    color = FrostWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (recoverySentStatus != null) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Sucesso",
                        tint = GlowNeonLime,
                        modifier = Modifier.size(56.dp).padding(bottom = 12.dp)
                    )
                    Text(
                        text = recoverySentStatus!!,
                        color = FrostWhite,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )
                    GlowButton(
                        text = "CONCLUÍDO",
                        onClick = onDismiss
                    )
                } else {
                    Text(
                        text = "Digite seu endereço de email para receber o link de recuperação do Firebase Auth.",
                        color = MutedText,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    GlowingTextField(
                        value = resetEmail,
                        onValueChange = { 
                            resetEmail = it
                            localError = null
                        },
                        placeholder = "E-mail de cadastro",
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = MutedText) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        testTag = "forgot_email_input"
                    )

                    if (localError != null) {
                        Text(
                            text = localError!!,
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fechar", color = MutedText)
                        }

                        Button(
                            onClick = {
                                if (resetEmail.isBlank()) {
                                    localError = "Por favor, digite o e-mail."
                                    return@Button
                                }
                                inProgress = true
                                coroutineScope.launch {
                                    viewModel.recoverPassword(
                                        email = resetEmail,
                                        onSent = { msg ->
                                            inProgress = false
                                            recoverySentStatus = msg
                                        },
                                        onError = { err ->
                                            inProgress = false
                                            localError = err
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .testTag("send_recovery_button"),
                            shape = RoundedCornerShape(24.dp),
                            enabled = !inProgress
                        ) {
                            if (inProgress) {
                                CircularProgressIndicator(color = DeepMatteBlack, modifier = Modifier.size(24.dp))
                            } else {
                                Text("REDEFINIR", color = DeepMatteBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleSignDialogSim(
    onGoogleSignIn: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    // Elegant, premium list of mock users to make login tactile instantly
    val mockGoogleUsers = listOf(
        Pair("suporte.vonik@gmail.com", "Suporte VONIK"),
        Pair("suporte.ganny@gmail.com", "Suporte GANNY")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Google Account picker header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    GoogleColorGlowIcon_Canvas(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fazer login com o Google",
                        color = Color(0xFF1F1F1F),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "Escolha uma conta para continuar para o aplicativo VONIK | GANNY Music:",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 18.dp)
                )

                mockGoogleUsers.forEach { (email, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onGoogleSignIn(email, name) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color(0xFFA5D6A7),
                            contentColor = Color.White
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = name.first().toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = name,
                                color = Color(0xFF1F1F1F),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = email,
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Cancelar", color = Color(0xFF1A73E8))
                }
            }
        }
    }
}
