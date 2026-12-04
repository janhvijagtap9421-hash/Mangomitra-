package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.agronomy.MangoAgronomyEngine
import com.example.data.model.AppLanguage
import com.example.data.model.FarmerProfile
import com.example.data.repository.MangoDataRepository
import com.example.localization.AppStrings
import com.example.localization.stringsFor
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MangoBadge
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    strings: AppStrings,
    onTimeout: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1200)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFF0E3A14)
                    )
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = strings.appName,
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(3.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(30.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            MangoBadge(
                text = strings.regionBadge,
                containerColor = Color.White.copy(alpha = 0.16f),
                contentColor = Color.White
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.secondary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val strings = stringsFor(currentLanguage)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = strings.chooseLanguageTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.chooseLanguageSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))

            val descriptions = mapOf(
                AppLanguage.MARATHI to "नाशिकमधील आंबा उत्पादक शेतकऱ्यांसाठी मराठीत संपूर्ण मार्गदर्शन",
                AppLanguage.HINDI to "नासिक के आम किसानों के लिए सरल हिंदी में संपूर्ण मार्गदर्शन",
                AppLanguage.ENGLISH to "Complete Nashik mango orchard advisory in clear English"
            )

            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == currentLanguage
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectLanguage(lang) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .testTag("select_language_${lang.code}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = descriptions[lang].orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("language_continue_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(strings.continueBtn, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinish: () -> Unit
) {
    val strings = stringsFor(language)
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val slides = listOf(
        Triple(strings.onboarding1Title, strings.onboarding1Desc, R.drawable.img_disease_banner),
        Triple(strings.onboarding2Title, strings.onboarding2Desc, R.drawable.img_farmer_onboarding),
        Triple(strings.onboarding3Title, strings.onboarding3Desc, R.drawable.img_orchard_hero)
    )

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguagePillSelector(selectedLanguage = language, onSelect = onSelectLanguage)
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(strings.skipBtn)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val (title, desc, imageRes) = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                repeat(3) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < 2) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onFinish()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (pagerState.currentPage < 2) strings.continueBtn else strings.getStartedBtn,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    language: AppLanguage,
    dataRepo: MangoDataRepository,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = stringsFor(language)
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Create Account
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Login state
    var loginUsername by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPwd by remember { mutableStateOf(false) }

    // Create Account state
    var signupUsername by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var signupConfirmPassword by remember { mutableStateOf("") }
    var showSignupPwd by remember { mutableStateOf(false) }

    val recoveryQuestions = listOf(
        "What is your home village name?",
        "What is your first mango variety?",
        "What is your favorite festival?"
    )
    var recoveryQuestion by remember { mutableStateOf(recoveryQuestions.first()) }
    var questionExpanded by remember { mutableStateOf(false) }
    var recoveryAnswer by remember { mutableStateOf("") }

    // Forgot Password dialog
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LanguagePillSelector(
                selectedLanguage = language,
                onSelect = onSelectLanguage
            )

            Spacer(Modifier.height(14.dp))
            Image(
                painter = painterResource(id = R.drawable.img_farmer_onboarding),
                contentDescription = strings.appName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(12.dp))
            MangoBadge(
                text = strings.regionBadge,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.authTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.authSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        errorMessage = null
                        infoMessage = null
                    },
                    text = { Text(strings.loginTabLabel, fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("auth_tab_login")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        errorMessage = null
                        infoMessage = null
                    },
                    text = { Text(strings.createAccountTabLabel, fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("auth_tab_create")
                )
            }

            Spacer(Modifier.height(14.dp))

            if (infoMessage != null) {
                Surface(
                    color = SuccessGreenContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = infoMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessGreen,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (selectedTab == 0) {
                // Login Form
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = loginUsername,
                        onValueChange = { loginUsername = it },
                        label = { Text(strings.usernameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )

                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text(strings.passwordLabel) },
                        singleLine = true,
                        visualTransformation = if (showLoginPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showLoginPwd = !showLoginPwd }) {
                                Icon(
                                    imageVector = if (showLoginPwd) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            isLoading = true
                            scope.launch {
                                val res = dataRepo.login(loginUsername, loginPassword)
                                isLoading = false
                                res.onFailure { err ->
                                    errorMessage = err.localizedMessage ?: "Login failed"
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.loginBtn, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            selectedTab = 1
                            errorMessage = null
                            infoMessage = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("switch_to_create_account_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.createAccountBtn, style = MaterialTheme.typography.titleMedium)
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier.testTag("forgot_password_help_button")
                        ) {
                            Text(strings.forgotPasswordHelp)
                        }
                    }
                }
            } else {
                // Create Account Form (focused credentials + recovery question; orchard profile follows next)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = signupUsername,
                        onValueChange = { signupUsername = it },
                        label = { Text(strings.usernameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_username_input")
                    )

                    OutlinedTextField(
                        value = signupPassword,
                        onValueChange = { signupPassword = it },
                        label = { Text(strings.passwordLabel) },
                        singleLine = true,
                        visualTransformation = if (showSignupPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showSignupPwd = !showSignupPwd }) {
                                Icon(
                                    imageVector = if (showSignupPwd) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_password_input")
                    )

                    OutlinedTextField(
                        value = signupConfirmPassword,
                        onValueChange = { signupConfirmPassword = it },
                        label = { Text(strings.confirmPasswordLabel) },
                        singleLine = true,
                        visualTransformation = if (showSignupPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_confirm_password_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = questionExpanded,
                        onExpandedChange = { questionExpanded = !questionExpanded }
                    ) {
                        OutlinedTextField(
                            value = recoveryQuestion,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.recoveryQuestionLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = questionExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("signup_recovery_question")
                        )
                        ExposedDropdownMenu(
                            expanded = questionExpanded,
                            onDismissRequest = { questionExpanded = false }
                        ) {
                            recoveryQuestions.forEach { q ->
                                DropdownMenuItem(
                                    text = { Text(q) },
                                    onClick = {
                                        recoveryQuestion = q
                                        questionExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = recoveryAnswer,
                        onValueChange = { recoveryAnswer = it },
                        label = { Text(strings.recoveryAnswerLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_recovery_answer")
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            isLoading = true
                            scope.launch {
                                val res = dataRepo.registerAccount(
                                    username = signupUsername,
                                    password = signupPassword,
                                    confirmPassword = signupConfirmPassword,
                                    recoveryQuestion = recoveryQuestion,
                                    recoveryAnswer = recoveryAnswer
                                )
                                isLoading = false
                                res.onFailure { err ->
                                    errorMessage = err.localizedMessage ?: "Account creation failed"
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("create_account_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(Icons.Default.PersonAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.createAccountBtn, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(
                            onClick = {
                                selectedTab = 0
                                errorMessage = null
                            },
                            modifier = Modifier.testTag("switch_to_login_button")
                        ) {
                            Text(strings.loginTabLabel)
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        ResetPasswordDialog(
            strings = strings,
            dataRepo = dataRepo,
            initialUsername = loginUsername,
            onDismiss = { showResetDialog = false },
            onPasswordReset = { updatedUser ->
                loginUsername = updatedUser
                loginPassword = ""
                showResetDialog = false
                infoMessage = strings.passwordResetSuccessMsg
            }
        )
    }
}

@Composable
private fun ResetPasswordDialog(
    strings: AppStrings,
    dataRepo: MangoDataRepository,
    initialUsername: String,
    onDismiss: () -> Unit,
    onPasswordReset: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf(initialUsername) }
    var loadedQuestion by remember { mutableStateOf<String?>(null) }
    var answer by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var isWorking by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.forgotPasswordDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (dialogError != null) {
                    Text(
                        text = dialogError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        loadedQuestion = null
                    },
                    label = { Text(strings.usernameLabel) },
                    singleLine = true,
                    modifier = Modifier.testTag("reset_username_input")
                )

                if (loadedQuestion == null) {
                    Button(
                        onClick = {
                            dialogError = null
                            isWorking = true
                            scope.launch {
                                val res = dataRepo.getRecoveryQuestionForUsername(username)
                                isWorking = false
                                res.onSuccess { q -> loadedQuestion = q }
                                res.onFailure { err -> dialogError = err.localizedMessage }
                            }
                        },
                        enabled = !isWorking && username.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_find_account_button")
                    ) {
                        Text(strings.checkUsernameBtn)
                    }
                } else {
                    Text(
                        text = loadedQuestion!!,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = answer,
                        onValueChange = { answer = it },
                        label = { Text(strings.recoveryAnswerLabel) },
                        singleLine = true,
                        modifier = Modifier.testTag("reset_answer_input")
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text(strings.newPasswordLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.testTag("reset_new_password_input")
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(strings.confirmNewPasswordLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.testTag("reset_confirm_password_input")
                    )
                }
            }
        },
        confirmButton = {
            if (loadedQuestion != null) {
                Button(
                    onClick = {
                        dialogError = null
                        isWorking = true
                        scope.launch {
                            val res = dataRepo.resetPassword(
                                username = username,
                                recoveryAnswer = answer,
                                newPassword = newPassword,
                                confirmNewPassword = confirmPassword
                            )
                            isWorking = false
                            res.onSuccess { onPasswordReset(username.trim()) }
                            res.onFailure { err -> dialogError = err.localizedMessage }
                        }
                    },
                    enabled = !isWorking,
                    modifier = Modifier.testTag("reset_submit_button")
                ) {
                    Text(strings.resetPasswordBtn)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeBtn)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerRegistrationScreen(
    initialProfile: FarmerProfile?,
    language: AppLanguage,
    isEditing: Boolean = false,
    onBackToLogin: (() -> Unit)? = null,
    onSave: (
        farmerName: String,
        mobile: String,
        village: String,
        district: String,
        preferredLang: AppLanguage,
        orchardArea: Double,
        variety: String,
        ageYears: Long
    ) -> Unit
) {
    val strings = stringsFor(language)

    var farmerName by remember(initialProfile) { mutableStateOf(initialProfile?.farmerName ?: "") }
    var mobileNumber by remember(initialProfile) { mutableStateOf(initialProfile?.mobileNumber ?: "") }
    var village by remember(initialProfile) { mutableStateOf(initialProfile?.village ?: "") }
    var district by remember(initialProfile) { mutableStateOf(initialProfile?.district?.ifBlank { "Nashik" } ?: "Nashik") }
    var orchardAreaText by remember(initialProfile) {
        mutableStateOf(initialProfile?.orchardAreaAcres?.toString() ?: "2.5")
    }
    var mangoVariety by remember(initialProfile) {
        mutableStateOf(initialProfile?.mangoVariety?.ifBlank { "Kesar" } ?: "Kesar")
    }
    var orchardAgeText by remember(initialProfile) {
        mutableStateOf((initialProfile?.orchardAgeYears ?: 6L).toString())
    }
    var preferredLang by remember(language, initialProfile) {
        mutableStateOf(
            if (initialProfile != null) AppLanguage.fromCode(initialProfile.preferredLanguage) else language
        )
    }
    var varietyExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Agriculture,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isEditing) strings.editProfileBtn else strings.orchardSetupTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.orchardSetupSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (validationError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = farmerName,
                onValueChange = { farmerName = it },
                label = { Text(strings.farmerNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_farmer_name")
            )

            OutlinedTextField(
                value = mobileNumber,
                onValueChange = { mobileNumber = it },
                label = { Text(strings.mobileLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_mobile")
            )

            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                label = { Text(strings.villageLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_village")
            )

            OutlinedTextField(
                value = district,
                onValueChange = { district = it },
                label = { Text(strings.districtLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_district")
            )

            ExposedDropdownMenuBox(
                expanded = varietyExpanded,
                onExpandedChange = { varietyExpanded = !varietyExpanded }
            ) {
                OutlinedTextField(
                    value = mangoVariety,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.mangoVarietyLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = varietyExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("reg_variety")
                )
                ExposedDropdownMenu(
                    expanded = varietyExpanded,
                    onDismissRequest = { varietyExpanded = false }
                ) {
                    MangoAgronomyEngine.mangoVarieties.forEach { variety ->
                        DropdownMenuItem(
                            text = { Text(variety) },
                            onClick = {
                                mangoVariety = variety
                                varietyExpanded = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = orchardAreaText,
                    onValueChange = { orchardAreaText = it },
                    label = { Text(strings.orchardAreaLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reg_area")
                )
                OutlinedTextField(
                    value = orchardAgeText,
                    onValueChange = { orchardAgeText = it },
                    label = { Text(strings.orchardAgeLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reg_age")
                )
            }

            Text(
                text = strings.preferredLanguageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            LanguagePillSelector(
                selectedLanguage = preferredLang,
                onSelect = { preferredLang = it }
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val area = orchardAreaText.toDoubleOrNull()
                    val age = orchardAgeText.toLongOrNull()
                    if (farmerName.trim().length < 2 || village.trim().isBlank() ||
                        area == null || area < 0.1 || area > 5000.0 ||
                        age == null || age < 0L || age > 150L
                    ) {
                        validationError = strings.validationRequiredField
                    } else {
                        validationError = null
                        onSave(
                            farmerName,
                            mobileNumber,
                            village,
                            district.ifBlank { "Nashik" },
                            preferredLang,
                            area,
                            mangoVariety,
                            age
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_orchard_profile_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(strings.saveProfileBtn, style = MaterialTheme.typography.titleMedium)
            }
            if (!isEditing && onBackToLogin != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = onBackToLogin,
                        modifier = Modifier.testTag("reg_back_to_login_button")
                    ) {
                        Text(strings.signOutBtn)
                    }
                }
            }
        }
    }
}
