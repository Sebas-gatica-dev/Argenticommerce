package com.sgdev.argenticommercemobile.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sgdev.argenticommercemobile.ui.components.ArgentiBackground
import com.sgdev.argenticommercemobile.ui.components.BrandWordmark
import com.sgdev.argenticommercemobile.ui.screens.HomeScreen
import com.sgdev.argenticommercemobile.ui.screens.LoginScreen
import com.sgdev.argenticommercemobile.ui.screens.PanelScreen
import com.sgdev.argenticommercemobile.ui.screens.PricingScreen
import com.sgdev.argenticommercemobile.ui.screens.RegisterScreen
import com.sgdev.argenticommercemobile.ui.screens.StorefrontScreen
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand3

@Composable
fun ArgentiApp(
    viewModel: ArgentiViewModel,
    onOpenExternalUrl: (String) -> Unit,
) {
    val uiState = viewModel.uiState

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(brush = Brush.horizontalGradient(listOf(ArgentiBrand3, ArgentiBrand))),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandWordmark()
                    if (uiState.panelLoading || uiState.actionLoading || uiState.storefront.loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        },
    ) { innerPadding ->
        ArgentiBackground {
            Column(modifier = Modifier.padding(innerPadding)) {
                NavigationRow(
                    isLogged = uiState.token != null,
                    current = uiState.destination,
                    onSelect = viewModel::selectDestination,
                )

                when (uiState.destination) {
                    MainDestination.HOME -> HomeScreen(
                        onGoRegister = { viewModel.selectDestination(MainDestination.REGISTER) },
                        onGoPricing = { viewModel.selectDestination(MainDestination.PRICING) },
                        onGoStore = {
                            viewModel.selectDestination(MainDestination.STOREFRONT)
                            viewModel.loadStorefront()
                        },
                    )

                    MainDestination.PRICING -> PricingScreen()

                    MainDestination.REGISTER -> RegisterScreen(
                        uiState = uiState,
                        onRegister = viewModel::registerSeller,
                    )

                    MainDestination.LOGIN -> LoginScreen(
                        uiState = uiState,
                        onLogin = viewModel::login,
                    )

                    MainDestination.PANEL -> PanelScreen(
                        viewModel = viewModel,
                        onGoStorefront = {
                            viewModel.selectDestination(MainDestination.STOREFRONT)
                            viewModel.loadStorefront()
                        },
                    )

                    MainDestination.STOREFRONT -> StorefrontScreen(
                        viewModel = viewModel,
                        onOpenUrl = onOpenExternalUrl,
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationRow(
    isLogged: Boolean,
    current: MainDestination,
    onSelect: (MainDestination) -> Unit,
) {
    val items = if (isLogged) {
        listOf(
            MainDestination.HOME,
            MainDestination.PRICING,
            MainDestination.PANEL,
            MainDestination.STOREFRONT,
            MainDestination.LOGIN,
        )
    } else {
        listOf(
            MainDestination.HOME,
            MainDestination.PRICING,
            MainDestination.REGISTER,
            MainDestination.LOGIN,
            MainDestination.STOREFRONT,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { destination ->
            val selected = destination == current
            val label = if (destination == MainDestination.LOGIN && isLogged) "Cuenta" else destination.label
            Button(
                onClick = { onSelect(destination) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) ArgentiBrand3 else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text(label)
            }
        }
    }
}
