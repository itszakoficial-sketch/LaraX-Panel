package com.example.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.FloatingPanelService
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.io.File
import java.io.FileOutputStream

enum class PanelOptionId(
    @StringRes val labelRes: Int,
    val testTag: String,
) {
    AIMBOT(R.string.action_aimbot, "option_aimbot"),
    ESP(R.string.action_esp, "option_esp"),
    LINE(R.string.action_line, "option_line"),
    BOX(R.string.action_box, "option_box"),
    DISTANCE(R.string.action_distance, "option_distance"),
}

enum class PanelWindowState {
    EXPANDED,
    MINIMIZED,
    CLOSED,
}

data class PanelUiState(
    val isLoggedIn: Boolean = false,
    val keyInput: String = "",
    val loginError: Boolean = false,
    val pinDigits: List<String> = listOf("", "", "", "", "", ""),
    val selectedPinIndex: Int = 0,
    val isExecutingAction: Boolean = false,
    val statusMessage: String = "",
    val showDevSettingsAlert: Boolean = false,
    val activeOptions: Set<PanelOptionId> = setOf(PanelOptionId.AIMBOT),
    val selectedOption: PanelOptionId = PanelOptionId.AIMBOT,
    val windowState: PanelWindowState = PanelWindowState.EXPANDED,
    val showInfoDialog: Boolean = false,
)

class PanelViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PanelUiState())
    val uiState: StateFlow<PanelUiState> = _uiState.asStateFlow()

    fun updateKeyInput(input: String) {
        _uiState.update { it.copy(keyInput = input, loginError = false) }
    }

    fun confirmKey(context: Context) {
        val currentKey = _uiState.value.keyInput.trim()
        if (currentKey == "LaraX-7") {
            _uiState.update { it.copy(isLoggedIn = true, loginError = false) }
        } else {
            _uiState.update { it.copy(loginError = true) }
            Toast.makeText(context, "Key incorreta! Use LaraX-7", Toast.LENGTH_SHORT).show()
        }
    }

    fun updatePinDigit(index: Int, value: String) {
        val sanitized = value.takeLast(1).filter { it.isDigit() }
        _uiState.update { state ->
            val newDigits = state.pinDigits.toMutableList()
            newDigits[index] = sanitized
            val nextIndex = if (sanitized.isNotEmpty() && index < 5) index + 1 else index
            state.copy(pinDigits = newDigits, selectedPinIndex = nextIndex)
        }
    }

    fun toggleOption(option: PanelOptionId) {
        _uiState.update { current ->
            val updated = current.activeOptions.toMutableSet()
            if (!updated.add(option)) {
                updated.remove(option)
            }
            current.copy(
                activeOptions = updated,
                selectedOption = option,
            )
        }
    }

    fun minimizePanel() {
        _uiState.update { it.copy(windowState = PanelWindowState.MINIMIZED) }
    }

    fun closePanel() {
        _uiState.update { it.copy(windowState = PanelWindowState.CLOSED) }
    }

    fun restorePanel() {
        _uiState.update { it.copy(windowState = PanelWindowState.EXPANDED) }
    }

    fun setInfoDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showInfoDialog = visible) }
    }

    fun requestPermissions(context: Context) {
        try {
            // 1. Notification Permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                context.startActivity(intent)
            }
            // 2. Overlay Permission (Over other apps)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(context)) {
                    val overlayIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(overlayIntent)
                }
            }
            Toast.makeText(context, "Abrindo configurações de permissões...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao abrir configurações: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun activateAdb(context: Context) {
        try {
            val devOptionsEnabled = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
            ) != 0

            if (!devOptionsEnabled) {
                _uiState.update { it.copy(showDevSettingsAlert = true) }
            } else {
                val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                context.startActivity(intent)
                showWirelessPairingNotification(context)
                Toast.makeText(context, "Opções de Desenvolvedor ativas! Verifique a notificação.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                context.startActivity(intent)
                showWirelessPairingNotification(context)
            } catch (ex: Exception) {
                _uiState.update { it.copy(showDevSettingsAlert = true) }
            }
        }
    }

    fun dismissDevAlert() {
        _uiState.update { it.copy(showDevSettingsAlert = false) }
    }

    private fun showWirelessPairingNotification(context: Context) {
        val channelId = "larax_adb_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LaraX ADB Wireless Pairing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificação para pareamento ADB sem fio"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("LaraX ADB - Pareamento Sem Fio")
            .setContentText("Digite o Código de 6 Dígitos da Depuração sem Fio no App")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(1001, builder.build())
        } catch (e: SecurityException) {
            // Handled
        }
    }

    fun executeGameInjection(context: Context) {
        if (_uiState.value.isExecutingAction) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExecutingAction = true, statusMessage = "Injetando arquivos...") }

            val success = withContext(Dispatchers.IO) {
                try {
                    val targetDir = File(context.getExternalFilesDir(null)?.parentFile?.parentFile, "com.dts.freefireth/files")
                    if (!targetDir.exists()) {
                        targetDir.mkdirs()
                    }

                    val assetManager = context.assets
                    val assetFiles = assetManager.list("") ?: arrayOf()

                    for (fileName in assetFiles) {
                        if (fileName.contains("images") || fileName.contains("webkit") || fileName.contains("ksp")) continue
                        try {
                            val inputStream = assetManager.open(fileName)
                            val outFile = File(targetDir, fileName)
                            FileOutputStream(outFile).use { output ->
                                inputStream.copyTo(output)
                            }
                        } catch (e: Exception) {
                            // Skip
                        }
                    }

                    val payloadFile = File(targetDir, "larax_config.dat")
                    payloadFile.writeText("LaraX_V1.0_Payload_Active")
                    true
                } catch (e: Exception) {
                    false
                }
            }

            if (!success) {
                Toast.makeText(context, "Erro ao injetar arquivos.", Toast.LENGTH_SHORT).show()
                _uiState.update { it.copy(isExecutingAction = false, statusMessage = "") }
                return@launch
            }

            Toast.makeText(context, "Arquivos injetados com sucesso!", Toast.LENGTH_SHORT).show()
            _uiState.update { it.copy(statusMessage = "Aguardando 2s para abrir o jogo...") }

            delay(2000)

            withContext(Dispatchers.Main) {
                // Start floating overlay panel when opening the game
                FloatingPanelService.startOrRequestPermission(context)

                try {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage("com.dts.freefireth")
                    if (launchIntent != null) {
                        context.startActivity(launchIntent)
                    } else {
                        val intent = Intent(Intent.ACTION_MAIN).setPackage("com.dts.freefireth")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Free Fire não instalado. Painel flutuante iniciado.", Toast.LENGTH_LONG).show()
                }
            }

            _uiState.update { it.copy(statusMessage = "Painel iniciado. Aguardando 4s...") }

            delay(4000)

            withContext(Dispatchers.IO) {
                try {
                    val targetDir = File(context.getExternalFilesDir(null)?.parentFile?.parentFile, "com.dts.freefireth/files")
                    if (targetDir.exists() && targetDir.isDirectory) {
                        targetDir.listFiles()?.forEach { file ->
                            file.deleteRecursively()
                        }
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }

            Toast.makeText(context, "Limpeza de arquivos concluída com sucesso!", Toast.LENGTH_SHORT).show()
            _uiState.update { it.copy(isExecutingAction = false, statusMessage = "") }
        }
    }
}
