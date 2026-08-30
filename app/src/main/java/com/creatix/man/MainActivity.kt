package com.creatix.man

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.creatix.man.share.DeepLinkParser
import com.creatix.man.ui.CreatixManApp
import com.creatix.man.ui.theme.CreatixTheme
import kotlinx.coroutines.flow.MutableSharedFlow

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val incomingLinks = MutableSharedFlow<String>(extraBufferCapacity = 4)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialAnimationId = DeepLinkParser.extract(intent?.dataString)
        setContent {
            CreatixTheme {
                CreatixManApp(
                    viewModel = viewModel,
                    initialAnimationId = initialAnimationId,
                    incomingLinks = incomingLinks,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeepLinkParser.extract(intent.dataString)?.let(incomingLinks::tryEmit)
    }
}
