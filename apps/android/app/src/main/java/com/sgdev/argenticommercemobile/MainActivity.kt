package com.sgdev.argenticommercemobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgdev.argenticommercemobile.data.AuthTokenStore
import com.sgdev.argenticommercemobile.data.network.NetworkModule
import com.sgdev.argenticommercemobile.data.repository.ArgentiRepository
import com.sgdev.argenticommercemobile.ui.app.ArgentiApp
import com.sgdev.argenticommercemobile.ui.app.ArgentiViewModel
import com.sgdev.argenticommercemobile.ui.theme.ArgentiCommerceMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ArgentiCommerceMobileTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    ArgentiCommerceRoot()
                }
            }
        }
    }
}

@Composable
private fun ArgentiCommerceRoot() {
    val context = LocalContext.current
    val repository = remember { ArgentiRepository(NetworkModule.api) }
    val tokenStore = remember { AuthTokenStore(context.applicationContext) }

    val viewModel: ArgentiViewModel = viewModel(
        factory = ArgentiViewModel.Factory(
            repository = repository,
            tokenStore = tokenStore,
        ),
    )

    ArgentiApp(
        viewModel = viewModel,
        onOpenExternalUrl = { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        },
    )
}
