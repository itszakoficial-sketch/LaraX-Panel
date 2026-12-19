package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.ui.PanelOptionId
import com.example.ui.components.ChamferedStatusBar
import com.example.ui.components.GlossyPanelButton
import com.example.ui.components.LaraXHeroArtwork
import com.example.ui.components.MetallicWindowFrame
import com.example.ui.components.MinimizedPanelPill
import com.example.ui.components.PanelTitleBar
import com.example.ui.theme.PainelLaraXTheme
import kotlin.math.roundToInt

/**
 * Foreground overlay Service hosting the draggable floating Painel LaraX UI window
 * above other apps after explicit SYSTEM_ALERT_WINDOW user consent.
 */
class FloatingPanelService :
    Service(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var isMinimized by mutableStateOf(false)
    private var activeOptions by mutableStateOf(setOf(PanelOptionId.AIMBOT))

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Permita 'Sobrepor a outros apps' para abrir o painel flutuante.",
                Toast.LENGTH_LONG,
            ).show()
            stopSelf()
            return START_NOT_STICKY
        }

        startOverlayForeground()
        showOverlayIfNeeded()
        isMinimized = false
        return START_STICKY
    }

    private fun startOverlayForeground() {
        val channelId = CHANNEL_ID
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Painel Flutuante LaraX",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Mantém o painel flutuante visual ativo"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val stopIntent = Intent(this, FloatingPanelService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            1,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Painel LaraX ativo")
            .setContentText("Toque para abrir o app ou fechar o painel flutuante.")
            .setContentIntent(openPendingIntent)
            .addAction(0, "Fechar", stopPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun showOverlayIfNeeded() {
        if (overlayView != null) return

        val wm = windowManager ?: return
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 140
        }

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@FloatingPanelService)
            setViewTreeViewModelStoreOwner(this@FloatingPanelService)
            setViewTreeSavedStateRegistryOwner(this@FloatingPanelService)
            setContent {
                PainelLaraXTheme {
                    FloatingPanelOverlay(
                        isMinimized = isMinimized,
                        activeOptions = activeOptions,
                        onToggleOption = { option ->
                            activeOptions = if (option in activeOptions) {
                                activeOptions - option
                            } else {
                                activeOptions + option
                            }
                        },
                        onMinimize = { isMinimized = true },
                        onRestore = { isMinimized = false },
                        onClose = { stopSelf() },
                        onDrag = { dx, dy ->
                            updatePosition(dx, dy)
                        },
                    )
                }
            }
        }

        layoutParams = params
        overlayView = composeView

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        try {
            wm.addView(composeView, params)
        } catch (e: Exception) {
            overlayView = null
            stopSelf()
        }
    }

    private fun updatePosition(dx: Float, dy: Float) {
        val params = layoutParams ?: return
        val view = overlayView ?: return
        params.x += dx.roundToInt()
        params.y += dy.roundToInt()
        try {
            windowManager?.updateViewLayout(view, params)
        } catch (_: Exception) {
            // View may have been detached during stop
        }
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        overlayView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
                // Already detached
            }
        }
        overlayView = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "larax_overlay_channel"
        private const val NOTIFICATION_ID = 2002
        const val ACTION_START = "com.example.ACTION_START_OVERLAY"
        const val ACTION_STOP = "com.example.ACTION_STOP_OVERLAY"

        /**
         * Starts the floating overlay if overlay permission is granted; otherwise opens
         * the Android overlay permission screen so the user can grant access.
         */
        fun startOrRequestPermission(context: Context): Boolean {
            if (!Settings.canDrawOverlays(context)) {
                Toast.makeText(
                    context,
                    "Ative 'Sobrepor a outros apps' para exibir o painel flutuante.",
                    Toast.LENGTH_LONG,
                ).show()
                try {
                    val overlayIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}"),
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(overlayIntent)
                } catch (_: Exception) {
                    // Settings screen unavailable
                }
                return false
            }

            val intent = Intent(context, FloatingPanelService::class.java).apply {
                action = ACTION_START
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Não foi possível iniciar o painel flutuante.",
                    Toast.LENGTH_SHORT,
                ).show()
                false
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingPanelService::class.java).apply {
                action = ACTION_STOP
            }
            context.stopService(intent)
        }
    }
}

@Composable
private fun FloatingPanelOverlay(
    isMinimized: Boolean,
    activeOptions: Set<PanelOptionId>,
    onToggleOption: (PanelOptionId) -> Unit,
    onMinimize: () -> Unit,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
) {
    AnimatedContent(
        targetState = isMinimized,
        transitionSpec = {
            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
        },
        label = "floating_overlay_mode",
    ) { minimized ->
        if (minimized) {
            MinimizedPanelPill(
                activeCount = activeOptions.size,
                onRestore = onRestore,
                modifier = Modifier.pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                },
            )
        } else {
            MetallicWindowFrame(
                cornerRadius = 16.dp,
                modifier = Modifier
                    .width(384.dp)
                    .height(274.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Drag handle on top title bar
                    PanelTitleBar(
                        compact = true,
                        onMinimize = onMinimize,
                        onClose = onClose,
                        modifier = Modifier.pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onDrag(dragAmount.x, dragAmount.y)
                            }
                        },
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.51f)
                                .fillMaxHeight()
                                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
                        ) {
                            PanelOptionId.entries.forEach { option ->
                                GlossyPanelButton(
                                    option = option,
                                    isActive = option in activeOptions,
                                    showStatusPill = false,
                                    buttonHeight = 36.dp,
                                    onClick = { onToggleOption(option) },
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.49f)
                                .fillMaxHeight(),
                        ) {
                            LaraXHeroArtwork(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 32.dp),
                            )
                            ChamferedStatusBar(
                                compact = true,
                                onClick = onMinimize,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }
}
