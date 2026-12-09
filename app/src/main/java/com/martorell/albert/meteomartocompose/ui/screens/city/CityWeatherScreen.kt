package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalAsyncImagePreviewHandler
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmWeatherInfo
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.AppConstants
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Stateful entry point for the unified City Forecast screen covering both Current Location and Favorite Detail modes.
 * Collects [CityWeatherViewModel.state] lifecycle-aware, triggers passive startup via [LaunchedEffect], and scopes
 * temperature alert events, FAB visibility updates, and runtime permission requests strictly to Current Location mode.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CityWeatherScreen(
    viewModel: CityWeatherViewModel,
    modifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    goToLogin: () -> Unit,
    goToHighTempAlert: (Double) -> Unit,
    setFabVisibility: (isVisible: Boolean) -> Unit,
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val latestGoToHighTempAlert by rememberUpdatedState(goToHighTempAlert)
    val latestSetFabVisibility by rememberUpdatedState(setFabVisibility)

    LaunchedEffect(viewModel) {
        viewModel.onStart()
    }

    val locationRationale: Boolean
    val notificationRationale: Boolean
    if (!uiState.isFavoriteDetail) {
        LaunchedEffect(viewModel) {
            viewModel.events.collect { alert ->
                latestGoToHighTempAlert(alert.currentTemperature)
            }
        }

        LaunchedEffect(uiState.showFab) {
            latestSetFabVisibility(uiState.showFab)
        }

        val permissionsToRequest = remember(viewModel) { viewModel.getRequiredPermissions() }
        val permissionState = rememberMultiplePermissionsState(permissions = permissionsToRequest)

        LaunchedEffect(uiState.locationChecked, permissionState.allPermissionsGranted) {
            if (uiState.locationChecked) {
                if (permissionState.allPermissionsGranted) {
                    if (!uiState.permissionsGranted) {
                        viewModel.onRefresh()
                    }
                } else if (!uiState.showRationale && !uiState.showGPSDialog) {
                    if (permissionState.shouldShowRationale) {
                        viewModel.rationaleDialogShowed()
                    } else {
                        permissionState.launchMultiplePermissionRequest()
                    }
                }
            }
        }

        locationRationale = permissionState.permissions.any {
            (((it.permission == AppConstants.PERMISSION_FINE_LOCATION) ||
                (it.permission == AppConstants.PERMISSION_COARSE_LOCATION)) &&
                ((it.status as? PermissionStatus.Denied)?.shouldShowRationale == true))
        }
        notificationRationale = permissionState.permissions.any {
            ((it.permission == AppConstants.PERMISSION_POST_NOTIFICATIONS) &&
                ((it.status as? PermissionStatus.Denied)?.shouldShowRationale == true))
        }
    } else {
        locationRationale = false
        notificationRationale = false
    }

    CityWeatherContent(
        state = uiState,
        locationRationale = locationRationale,
        notificationRationale = notificationRationale,
        onOpenSettings = viewModel::onOpenAppSettingsClicked,
        onOpenLocationSettings = viewModel::onOpenLocationSettingsClicked,
        onRefresh = viewModel::onRefresh,
        onHideGpsDialog = viewModel::gpsDialogHid,
        onHideRationale = viewModel::rationaleDialogHid,
        onLogoutConfirm = {
            viewModel.onLogOutClicked()
            goToLogin()
        },
        onLogoutCancel = viewModel::hideLogOutDialog,
        modifier = modifier.then(
            if (nestedScrollConnection != null) Modifier.nestedScroll(nestedScrollConnection) else Modifier,
        ),
    )
}

/**
 * Stateless UI content for the unified City Forecast screen, wrapped in [MeteoMartoTheme] using `state.palette`.
 * Renders mutually exclusive forecast phases from [state] alongside additive logout, GPS, and permission dialogs
 * without internal side effects.
 */
@Composable
fun CityWeatherContent(
    state: CityWeatherViewModel.UiState,
    locationRationale: Boolean,
    notificationRationale: Boolean,
    onOpenSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRefresh: () -> Unit,
    onHideGpsDialog: () -> Unit,
    onHideRationale: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onLogoutCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MeteoMartoTheme(palette = state.palette) {
        MmScaffold(modifier = modifier.fillMaxSize()) {
            // 1. Main Content Management (Mutually Exclusive Phases)
            when (val content = state.content) {
                is CityWeatherViewModel.CityContent.Initial -> {
                    // Empty or splash placeholder
                }

                is CityWeatherViewModel.CityContent.NeedsLocation -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(MeteoMartoTheme.spacing.medium),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MmText.HeadlineMedium(
                            text = stringResource(R.string.location_request_title),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(MeteoMartoTheme.spacing.small))
                        MmText.BodyMedium(
                            text = stringResource(R.string.location_request_explanation),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(MeteoMartoTheme.spacing.large))
                        RefreshButton(onRefresh)
                    }
                }

                is CityWeatherViewModel.CityContent.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MmWeatherInfo(
                            forecast = content.forecast,
                            modifier = Modifier.fillMaxWidth(),
                            titleFontWeight = if (state.isFavoriteDetail) FontWeight.Bold else FontWeight.Normal,
                        )
                        if (!state.isFavoriteDetail) {
                            RefreshButton(onRefresh)
                        }
                    }
                }

                is CityWeatherViewModel.CityContent.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MmText.HeadlineMedium(
                            text = content.error.toUiText().asString(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(MeteoMartoTheme.spacing.medium),
                        )
                        RefreshButton(onRefresh)
                    }
                }
            }

            // 2. Additive UI Layers (Dialogs)
            if (state.isLogoutDialogVisible) {
                MmDialog(
                    onDismissRequest = onLogoutCancel,
                    title = { MmText.HeadlineMedium(stringResource(R.string.logout_title)) },
                    text = { MmText.BodyMedium(stringResource(R.string.logout_explanation)) },
                    confirmButton = {
                        MmSecondaryButton(onClick = onLogoutConfirm) {
                            MmText.BodyLarge(stringResource(R.string.logout_accept))
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = onLogoutCancel) {
                            MmText.BodyLarge(stringResource(R.string.logout_cancel))
                        }
                    },
                )
            }

            if (state.locationChecked && state.showRationale) {
                val titleRes = when {
                    locationRationale && notificationRationale -> R.string.generic_rationale_title
                    locationRationale -> R.string.location_rationale_title
                    notificationRationale -> R.string.notification_rationale_title
                    else -> R.string.generic_rationale_title
                }
                val contentRes = when {
                    locationRationale && notificationRationale -> R.string.generic_rationale_explanation
                    locationRationale -> R.string.location_rationale_explanation
                    notificationRationale -> R.string.notification_rationale_explanation
                    else -> R.string.generic_rationale_explanation
                }

                MmDialog(
                    onDismissRequest = onHideRationale,
                    title = { MmText.HeadlineMedium(stringResource(titleRes)) },
                    text = { MmText.BodyMedium(stringResource(contentRes)) },
                    confirmButton = {
                        MmSecondaryButton(
                            onClick = {
                                onOpenSettings()
                                onHideRationale()
                            },
                        ) {
                            MmText.BodyLarge(stringResource(R.string.permissions_rationale_action))
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = onHideRationale) {
                            MmText.BodyLarge(stringResource(R.string.location_rationale_cancel))
                        }
                    },
                )
            }

            if (state.locationChecked && state.showGPSDialog) {
                MmDialog(
                    onDismissRequest = onHideGpsDialog,
                    title = { MmText.HeadlineMedium(stringResource(R.string.location_request_title)) },
                    text = { MmText.BodyMedium(stringResource(R.string.location_request_explanation)) },
                    confirmButton = {
                        MmSecondaryButton(
                            onClick = {
                                onOpenLocationSettings()
                                onHideGpsDialog()
                            },
                        ) {
                            MmText.BodyLarge(stringResource(R.string.location_request_action))
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = onHideGpsDialog) {
                            MmText.BodyLarge(stringResource(R.string.location_request_cancel))
                        }
                    },
                )
            }

            if (state.isLoading) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun RefreshButton(onRefresh: () -> Unit) {
    MmPrimaryButton(
        onClick = onRefresh,
        modifier = Modifier.padding(MeteoMartoTheme.spacing.medium)
    ) {
        MmText.BodyLarge(text = stringResource(R.string.update_forecast))
    }
    Spacer(Modifier.height(MeteoMartoTheme.spacing.medium))
}

@OptIn(ExperimentalCoilApi::class)
@MmPreview
@MmDevicePreview
@Composable
private fun CityWeatherScreenPreview() {
    val dummyState = CityWeatherViewModel.UiState(
        content = CityWeatherViewModel.CityContent.Success(
            forecast = CityForecastUiModel(
                cityName = "Sabadell",
                weatherDescription = "Sunny",
                weatherIconUrl = "https://openweathermap.org/img/wn/01d@2x.png",
                temperature = "30.5",
                temperatureMax = "32.0",
                temperatureMin = "22.0",
                pressure = "1012",
                rain = "0.0",
                isFavorite = false,
                isHighTempAlertActive = true,
                palette = ExtremeAlertPalette,
            ),
        ),
        isHighTempAlertActive = true,
    )

    MeteoMartoTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewAsyncImageCoil) {
            CityWeatherContent(
                state = dummyState,
                locationRationale = false,
                notificationRationale = false,
                onOpenSettings = {},
                onOpenLocationSettings = {},
                onRefresh = {},
                onHideGpsDialog = {},
                onHideRationale = {},
                onLogoutConfirm = {},
                onLogoutCancel = {}
            )
        }
    }
}
