package com.focusguard.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import com.focusguard.app.FocusGuardApp
import com.focusguard.app.domain.entity.BlockMode
import com.focusguard.app.domain.entity.UnlockSession
import com.focusguard.app.domain.repository.BlockingRepository
import com.focusguard.app.domain.usecase.blocking.BlockingAction
import com.focusguard.app.presentation.blocking.BlockingOverlayContent
import com.focusguard.app.service.worker.UnblockScheduler
import com.focusguard.app.ui.theme.FocusGuardTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.time.Instant
import javax.inject.Inject

@AndroidEntryPoint
class BlockingOverlayService : Service() {
    @Inject lateinit var blockingRepository: BlockingRepository
    @Inject lateinit var unblockScheduler: UnblockScheduler

    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        @Suppress("DEPRECATION")
        val action = intent?.getSerializableExtra(EXTRA_ACTION) as? BlockingAction ?: return START_NOT_STICKY
        val pkg = intent.getStringExtra(EXTRA_PACKAGE) ?: return START_NOT_STICKY
        startForeground(NOTIFICATION_ID, buildNotification())
        showOverlay(action, pkg)
        return START_REDELIVER_INTENT
    }

    private fun showOverlay(action: BlockingAction, pkg: String) {
        windowManager = getSystemService(WindowManager::class.java)
        val lco = ServiceLifecycleOwner().also { it.start() }
        overlayView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lco)
            setViewTreeSavedStateRegistryOwner(lco)
            setContent { FocusGuardTheme { BlockingOverlayContent(action) { handleUnlock(pkg, action) } } }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager?.addView(overlayView, params)
    }

    private fun handleUnlock(pkg: String, action: BlockingAction) {
        scope.launch {
            val minutes = when (action) {
                is BlockingAction.ShowNormalOverlay   -> action.unlockDurationMinutes.toLong()
                is BlockingAction.ShowModerateOverlay -> action.unlockDurationMinutes.toLong()
                else -> return@launch
            }
            val now = Instant.now()
            blockingRepository.createUnlockSession(UnlockSession(pkg, now, now.plusSeconds(minutes * 60), BlockMode.NORMAL))
            unblockScheduler.scheduleReblock(pkg, minutes)
            stopSelf()
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, FocusGuardApp.CHANNEL_BLOCKING)
            .setContentTitle("Focus mode active")
            .setContentText("FocusGuard is blocking distracting apps")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true).build()

    override fun onDestroy() { overlayView?.let { runCatching { windowManager?.removeView(it) } }; scope.cancel(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val EXTRA_ACTION  = "extra_action"
        private const val EXTRA_PACKAGE = "extra_package"
        const val NOTIFICATION_ID = 1001
        fun createIntent(ctx: Context, action: BlockingAction, pkg: String) =
            Intent(ctx, BlockingOverlayService::class.java).apply { putExtra(EXTRA_ACTION, action); putExtra(EXTRA_PACKAGE, pkg) }
    }
}

class ServiceLifecycleOwner : SavedStateRegistryOwner {
    private val lifecycleRegistry    = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
    fun start() { savedStateController.performRestore(null); lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START) }
}
