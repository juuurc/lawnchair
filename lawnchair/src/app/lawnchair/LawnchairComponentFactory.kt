package app.lawnchair

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.UserManager
import androidx.core.app.CoreComponentFactory
import androidx.core.content.ContextCompat

class LawnchairComponentFactory : CoreComponentFactory() {
    override fun instantiateActivity(
        cl: ClassLoader,
        className: String,
        intent: Intent?,
    ): Activity {
        if (className == LawnchairLauncher::class.java.name &&
            LawnchairApp.instance.getSystemService(UserManager::class.java)?.isUserUnlocked == false
        ) {
            return LockedHomeActivity()
        }
        return super.instantiateActivity(cl, className, intent)
    }
}

// Keep the same HOME component while credential-encrypted storage is locked.
private class LockedHomeActivity : Activity() {
    private var waitingForUnlock = false
    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            openLauncherIfUnlocked()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContextCompat.registerReceiver(
            this,
            unlockReceiver,
            IntentFilter(Intent.ACTION_USER_UNLOCKED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        waitingForUnlock = true
        openLauncherIfUnlocked()
    }

    private fun openLauncherIfUnlocked() {
        if (waitingForUnlock && getSystemService(UserManager::class.java)?.isUserUnlocked == true) {
            stopWaitingForUnlock()
            recreate()
        }
    }

    private fun stopWaitingForUnlock() {
        if (waitingForUnlock) {
            unregisterReceiver(unlockReceiver)
            waitingForUnlock = false
        }
    }

    override fun onDestroy() {
        stopWaitingForUnlock()
        super.onDestroy()
    }
}
