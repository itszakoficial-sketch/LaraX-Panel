package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.AndroidRobotIcon
import com.example.ui.components.BellIcon
import com.example.ui.components.CyberChromeFrame
import com.example.ui.components.LoginScreen
import com.example.ui.components.PinDigitInputRow
import com.example.ui.components.PowerSymbolIcon
import com.example.ui.theme.ChromeBright
import com.example.ui.theme.ChromeMid
import com.example.ui.theme.Exo2FontFamily
import com.example.ui.theme.PainelLaraXTheme
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VoidBlack

@Composable
fun PainelLaraXRoute(
    viewModel: PanelViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    PainelLaraXScreen(
        uiState = uiState,
        onKeyChange = viewModel::updateKeyInput,
        onConfirmKey = { viewModel.confirmKey(context) },
        onExecuteInjection = { viewModel.executeGameInjection(context) },
        onRequestPermissions = { viewModel.requestPermissions(context) },
        onActivateAdb = { viewModel.activateAdb(context) },
        onPinDigitChanged = viewModel::updatePinDigit,
        onDismissDevAlert = viewModel::dismissDevAlert,
    )
}

@Composable
fun PainelLaraXScreen(
    uiState: PanelUiState,
    onKeyChange: (String) -> Unit,
    onConfirmKey: () -> Unit,
    onExecuteInjection: () -> Unit,
    onRequestPermissions: () -> Unit,
    onActivateAdb: () -> Unit,
    onPinDigitChanged: (Int, String) -> Unit,
    onDismissDevAlert: () -> Unit,
) {
    AnimatedContent(
        targetState = uiState.isLoggedIn,
        transitionSpec = {
            fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "screen_switch",
    ) { isLoggedIn ->
        if (!isLoggedIn) {
            LoginScreen(
                keyInput = uiState.keyInput,
                loginError = uiState.loginError,
                onKeyChange = onKeyChange,
                onConfirm = onConfirmKey,
            )
        } else {
            FullScreenHome(
                uiState = uiState,
                onExecuteInjection = onExecuteInjection,
                onRequestPermissions = onRequestPermissions,
                onActivateAdb = onActivateAdb,
                onPinDigitChanged = onPinDigitChanged,
            )
        }
    }

    if (uiState.showDevSettingsAlert) {
        AlertDialog(
            onDismissRequest = onDismissDevAlert,
            containerColor = PanelBg,
            titleContentColor = PureWhite,
            textContentColor = SoftWhite,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .border(1.2.dp, ChromeMid, RoundedCornerShape(16.dp))
                .testTag("dev_alert_dialog"),
            title = {
                Text(
                    text = "Opções do Desenvolvedor Desativadas",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = Exo2FontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                )
            },
            text = {
                Text(
                    text = "As Opções do Desenvolvedor e a Depuração sem Fio precisam estar ativadas no seu dispositivo para usar o sistema ADB. Por favor, vá em Configurações > Sobre o telefone > Toque 7 vezes em 'Número da versão' para ativar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissDevAlert,
                    modifier = Modifier.testTag("dev_alert_ok"),
                ) {
                    Text(
                        text = "OK",
                        color = ChromeBright,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
    }
}

/**
 * Full-screen Home screen matching Image 2 pixel-for-pixel:
 * No floating panel window or title bar — full edge-to-edge vertical chrome & smoke art
 * with the 4 octagonal chamfered controls centered below the crown and masked character.
 */
@Composable
private fun FullScreenHome(
    uiState: PanelUiState,
    onExecuteInjection: () -> Unit,
    onRequestPermissions: () -> Unit,
    onActivateAdb: () -> Unit,
    onPinDigitChanged: (Int, String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .testTag("home_fullscreen"),
    ) {
        // Full-bleed background artwork (crown, masked character, smoke plumes, chrome borders)
        Image(
            painter = painterResource(id = R.drawable.home_bg_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )

        // Interactive chamfered cyber-chrome controls overlaid seamlessly inside the safe zone
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isLandscape = maxWidth > maxHeight
            val topSpacerHeight = maxHeight * (if (isLandscape) 0.14f else 0.28f)
            val controlsMaxWidth = if (isLandscape) 460.dp else 440.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Keep crown + masked character clearly visible above the controls
                Spacer(modifier = Modifier.height(topSpacerHeight))

                Column(
                    modifier = Modifier
                        .widthIn(max = controlsMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // 1. Large central Power button (double-beveled octagon)
                    CyberChromeFrame(
                        height = 136.dp,
                        cutSize = 28.dp,
                        doubleBevel = true,
                        isAccent = true,
                        enabled = !uiState.isExecutingAction,
                        onClick = onExecuteInjection,
                        modifier = Modifier.testTag("central_power_button"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(94.dp)
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0x66FFFFFF), Color.Transparent),
                                        ),
                                        shape = RoundedCornerShape(47.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                PowerSymbolIcon(
                                    tint = PureWhite,
                                    modifier = Modifier.size(72.dp),
                                )
                            }
                            if (uiState.statusMessage.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uiState.statusMessage,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ChromeBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // 2. Pedir permissão Notificação
                    CyberChromeFrame(
                        height = 78.dp,
                        cutSize = 20.dp,
                        doubleBevel = true,
                        isAccent = false,
                        onClick = onRequestPermissions,
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.testTag("permission_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BellIcon(
                                tint = PureWhite,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(36.dp)
                                    .background(PureWhite.copy(alpha = 0.85f)),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "Pedir permissão Notificação",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = Exo2FontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 15.5.sp,
                                    color = PureWhite,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // 3. Ativar ADB
                    CyberChromeFrame(
                        height = 80.dp,
                        cutSize = 20.dp,
                        doubleBevel = true,
                        isAccent = false,
                        onClick = onActivateAdb,
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.testTag("adb_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AndroidRobotIcon(
                                tint = PureWhite,
                                modifier = Modifier.size(38.dp),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(34.dp)
                                    .background(PureWhite.copy(alpha = 0.85f)),
                            )
                            Spacer(modifier = Modifier.width(20.dp))
                            Text(
                                text = "Ativar ADB",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = Exo2FontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 24.sp,
                                    letterSpacing = 0.5.sp,
                                    color = PureWhite,
                                ),
                                maxLines = 1,
                            )
                        }
                    }

                    // 4. 6-digit pairing code boxes inside a single chamfered chrome frame
                    PinDigitInputRow(
                        digits = uiState.pinDigits,
                        selectedIndex = uiState.selectedPinIndex,
                        onDigitChanged = onPinDigitChanged,
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 915)
@Composable
private fun FullScreenLoginPreview() {
    PainelLaraXTheme {
        LoginScreen(
            keyInput = "",
            onKeyChange = {},
            onConfirm = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 915)
@Composable
private fun FullScreenHomePreview() {
    PainelLaraXTheme {
        FullScreenHome(
            uiState = PanelUiState(isLoggedIn = true),
            onExecuteInjection = {},
            onRequestPermissions = {},
            onActivateAdb = {},
            onPinDigitChanged = { _, _ -> },
        )
    }
}
