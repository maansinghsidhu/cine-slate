package com.northfield.cineslate

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.cineslate.ui.CineSlateRoot
import com.northfield.cineslate.ui.state.CineSlateViewModel
import com.northfield.cineslate.ui.state.FieldClipboardTab

class MainActivity : ComponentActivity() {
    private val viewModel: CineSlateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        routeLaunchIntent(intent)

        setContent {
            CineSlateRoot(
                viewModel = viewModel,
                onEnterPipRequested = ::enterTeleprompterPip,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeLaunchIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onHostResumed()
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setPipActive(isInPictureInPictureMode)
    }

    private fun routeLaunchIntent(launchIntent: Intent?) {
        when (launchIntent?.action) {
            ACTION_LAUNCH_SLATE -> viewModel.selectTab(FieldClipboardTab.SLATE)
            ACTION_LAUNCH_OPTICS -> viewModel.selectTab(FieldClipboardTab.OPTICS)
            ACTION_LAUNCH_PROMPTER -> viewModel.selectTab(FieldClipboardTab.PROMPTER)
            ACTION_LAUNCH_SHOTS -> viewModel.selectTab(FieldClipboardTab.SHOTS)
        }
    }

    private fun enterTeleprompterPip() {
        val supportsPip = packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        if (supportsPip) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { enterPictureInPictureMode(params) }
        }
    }

    companion object {
        const val ACTION_LAUNCH_SHOTS = "com.northfield.cineslate.action.LAUNCH_SHOTS"
        const val ACTION_LAUNCH_SLATE = "com.northfield.cineslate.action.LAUNCH_SLATE"
        const val ACTION_LAUNCH_OPTICS = "com.northfield.cineslate.action.LAUNCH_OPTICS"
        const val ACTION_LAUNCH_PROMPTER = "com.northfield.cineslate.action.LAUNCH_PROMPTER"
    }
}
