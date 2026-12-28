package com.martorell.albert.meteomartocompose.ui.screens.city

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalAsyncImagePreviewHandler
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.martorell.albert.meteomartocompose.R
import com.martorell.albert.meteomartocompose.domain.cityweather.RainWindow
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmAtmosphericBackdrop
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDevicePreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialog
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmDialogPreviewLayout
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmLoadingOverlay
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPreview
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmPrimaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmScaffold
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmSecondaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmTertiaryButton
import com.martorell.albert.meteomartocompose.ui.designsystem.components.MmText
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.MeteoMartoTheme
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.RainPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import com.martorell.albert.meteomartocompose.ui.mappers.toUiText
import com.martorell.albert.meteomartocompose.ui.model.CityForecastUiModel
import com.martorell.albert.meteomartocompose.utils.AppConstants
import com.martorell.albert.meteomartocompose.utils.previewAsyncImageCoil

/**
 * Stateful entry point for the Current Location forecast screen.
 * Collects [CityWeatherViewModel.state] lifecycle-aware, triggers passive startup via [LaunchedEffect], and wires
 * `STARTED`-scoped temperature alert delivery, top-bar nested scroll, and runtime permission requests.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CityWeatherScreen(
    viewModel: CityWeatherViewModel,
    modifier: Modifier = Modifier,
    nestedScrollConnection: NestedScrollConnection? = null,
    isTopBarCollapsed: () -> Boolean = { false },
    goToLogin: () -> Unit,
    goToHighTempAlert: (Double) -> Unit,
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestGoToHighTempAlert by rememberUpdatedState(goToHighTempAlert)

    LaunchedEffect(viewModel) {
        viewModel.onStart()
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { alert ->
                viewModel.onHighTempAlertDelivered(alert.cityName)
                latestGoToHighTempAlert(alert.currentTemperature)
            }
        }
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

    val locationRationale = permissionState.permissions.any {
        (((it.permission == AppConstants.PERMISSION_FINE_LOCATION) ||
            (it.permission == AppConstants.PERMISSION_COARSE_LOCATION)) &&
            ((it.status as? PermissionStatus.Denied)?.shouldShowRationale == true))
    }
    val notificationRationale = permissionState.permissions.any {
        ((it.permission == AppConstants.PERMISSION_POST_NOTIFICATIONS) &&
            ((it.status as? PermissionStatus.Denied)?.shouldShowRationale == true))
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
        drawOwnBackdrop = false,
        showLoadingOverlay = false,
        isTopBarCollapsed = isTopBarCollapsed,
    )
}

/**
 * Stateless UI content for the Current Location forecast screen, wrapped in `MeteoMartoTheme(palette = state.palette)`.
 * Renders atmospheric forecast success, neutral [DayBaselinePalette] error/location recovery, and palette-inherited dialogs,
 * drawing its own backdrop and loading scrim when `drawOwnBackdrop` and `showLoadingOverlay` are enabled outside the shared navigation shell.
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
    drawOwnBackdrop: Boolean = true,
    showLoadingOverlay: Boolean = true,
    isTopBarCollapsed: () -> Boolean = { false },
) {
    MeteoMartoTheme(palette = state.palette) {
        MmScaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = if (drawOwnBackdrop) {
                MeteoMartoTheme.colors.background
            } else {
                Color.Transparent
            },
        ) {
            when (val content = state.content) {
                is CityWeatherViewModel.CityContent.Initial -> Unit

                is CityWeatherViewModel.CityContent.NeedsLocation -> {
                    ForecastErrorContent(
                        title = stringResource(R.string.location_request_title),
                        description = stringResource(R.string.location_request_explanation),
                        retryLabel = stringResource(R.string.update_forecast),
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                        drawOwnBackdrop = drawOwnBackdrop,
                        isTopBarCollapsed = isTopBarCollapsed,
                    )
                }

                is CityWeatherViewModel.CityContent.Success -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (drawOwnBackdrop) {
                            MmAtmosphericBackdrop(modifier = Modifier.matchParentSize())
                        }

                        ForecastSuccessBody(
                            forecast = content.forecast,
                            isOffline = state.isOffline,
                            modifier = Modifier.fillMaxSize(),
                            showBottomFabClearance = true,
                            isTopBarCollapsed = isTopBarCollapsed,
                            actionButton = {
                                MmPrimaryButton(
                                    onClick = onRefresh,
                                    enabled = !state.isLoading && !state.isRefreshing,
                                    modifier = Modifier.widthIn(min = MeteoMartoTheme.dimensions.buttonMinWidth),
                                ) {
                                    MmText.LabelLarge(text = stringResource(R.string.update_forecast))
                                }
                            },
                        )

                        val loadingDescription = stringResource(R.string.loading_content_description)
                        AnimatedVisibility(
                            visible = state.isRefreshing,
                            enter = fadeIn(FndMotion.SurfaceFadeSpec),
                            exit = fadeOut(FndMotion.SurfaceFadeSpec),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(),
                            label = REFRESH_INDICATOR_LABEL,
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { contentDescription = loadingDescription },
                                color = MeteoMartoTheme.colors.primary,
                                trackColor = MeteoMartoTheme.colors.surfaceContainerHigh,
                            )
                        }
                    }
                }

                is CityWeatherViewModel.CityContent.Error -> {
                    ForecastErrorContent(
                        title = stringResource(R.string.forecast_error_title),
                        description = content.error.toUiText().asString(),
                        retryLabel = stringResource(R.string.update_forecast),
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                        drawOwnBackdrop = drawOwnBackdrop,
                        isTopBarCollapsed = isTopBarCollapsed,
                    )
                }
            }

            if (state.isLogoutDialogVisible) {
                LogoutConfirmationDialog(
                    onConfirm = { if (!state.isLoading) onLogoutConfirm() },
                    onDismiss = onLogoutCancel,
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
                    title = {
                        MmText.HeadlineSmall(
                            text = stringResource(titleRes),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = { MmText.BodyMedium(stringResource(contentRes)) },
                    confirmButton = {
                        MmSecondaryButton(
                            onClick = {
                                onOpenSettings()
                                onHideRationale()
                            },
                        ) {
                            MmText.LabelLarge(stringResource(R.string.permissions_rationale_action))
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = onHideRationale) {
                            MmText.LabelLarge(stringResource(R.string.location_rationale_cancel))
                        }
                    },
                )
            }

            if (state.locationChecked && state.showGPSDialog) {
                MmDialog(
                    onDismissRequest = onHideGpsDialog,
                    title = {
                        MmText.HeadlineSmall(
                            text = stringResource(R.string.location_request_title),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = { MmText.BodyMedium(stringResource(R.string.location_request_explanation)) },
                    confirmButton = {
                        MmSecondaryButton(
                            onClick = {
                                onOpenLocationSettings()
                                onHideGpsDialog()
                            },
                        ) {
                            MmText.LabelLarge(stringResource(R.string.location_request_action))
                        }
                    },
                    dismissButton = {
                        MmTertiaryButton(onClick = onHideGpsDialog) {
                            MmText.LabelLarge(stringResource(R.string.location_request_cancel))
                        }
                    },
                )
            }

            if (showLoadingOverlay && state.isLoading) {
                MmLoadingOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

private fun previewForecast(
    palette: SimpleWeatherPalette,
    description: String = "broken clouds",
    isHighTempAlertActive: Boolean = false,
    lastUpdatedTimestamp: String? = null,
): CityForecastUiModel = CityForecastUiModel(
    cityName = "Mountain View",
    weatherDescription = description,
    weatherIconUrl = "https://openweathermap.org/img/wn/04d@2x.png",
    temperature = if (isHighTempAlertActive) "38.5" else "28.3",
    temperatureMax = if (isHighTempAlertActive) "40.2" else "28.4",
    temperatureMin = if (isHighTempAlertActive) "26.1" else "28.3",
    pressure = "1007",
    rain = if (palette == RainPalette) "2.4" else "0.0",
    rainWindow = if (palette == RainPalette) RainWindow.LAST_HOUR else null,
    isFavorite = false,
    isNight = palette == NightPalette,
    isHighTempAlertActive = isHighTempAlertActive,
    palette = palette,
    lastUpdatedTimestamp = lastUpdatedTimestamp,
)

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun PreviewCityWeatherSuccess(
    palette: SimpleWeatherPalette,
    description: String = "broken clouds",
    isHighTempAlertActive: Boolean = false,
    isOffline: Boolean = false,
    isRefreshing: Boolean = false,
    lastUpdatedTimestamp: String? = null,
) {
    val state = CityWeatherViewModel.UiState(
        content = CityWeatherViewModel.CityContent.Success(
            forecast = previewForecast(
                palette = palette,
                description = description,
                isHighTempAlertActive = isHighTempAlertActive,
                lastUpdatedTimestamp = lastUpdatedTimestamp,
            ),
        ),
        isHighTempAlertActive = isHighTempAlertActive,
        isOffline = isOffline,
        isRefreshing = isRefreshing,
    )

    MeteoMartoTheme(palette = palette) {
        CompositionLocalProvider(
            LocalInspectionMode provides true,
            LocalAsyncImagePreviewHandler provides previewAsyncImageCoil,
        ) {
            CityWeatherContent(
                state = state,
                locationRationale = false,
                notificationRationale = false,
                onOpenSettings = {},
                onOpenLocationSettings = {},
                onRefresh = {},
                onHideGpsDialog = {},
                onHideRationale = {},
                onLogoutConfirm = {},
                onLogoutCancel = {},
            )
        }
    }
}

@MmPreview
@MmDevicePreview
@Composable
private fun CityWeatherDayBaselinePreview() {
    PreviewCityWeatherSuccess(palette = DayBaselinePalette)
}

@MmPreview
@Composable
private fun CityWeatherSunnyPreview() {
    PreviewCityWeatherSuccess(
        palette = SunnyPalette,
        description = "clear sky",
    )
}

@MmPreview
@Composable
private fun CityWeatherRainPreview() {
    PreviewCityWeatherSuccess(
        palette = RainPalette,
        description = "light rain",
    )
}

@MmPreview
@Composable
private fun CityWeatherNightPreview() {
    PreviewCityWeatherSuccess(
        palette = NightPalette,
        description = "clear night",
    )
}

@MmPreview
@Composable
private fun CityWeatherNightRefreshingPreview() {
    PreviewCityWeatherSuccess(
        palette = NightPalette,
        description = "clear night",
        isRefreshing = true,
    )
}

@MmPreview
@MmDevicePreview
@Composable
private fun CityWeatherExtremeAlertPreview() {
    PreviewCityWeatherSuccess(
        palette = ExtremeAlertPalette,
        description = "clear sky",
        isHighTempAlertActive = true,
    )
}

@MmPreview
@Composable
private fun CityWeatherOfflinePreview() {
    PreviewCityWeatherSuccess(
        palette = SunnyPalette,
        description = "clear sky",
        isOffline = true,
        lastUpdatedTimestamp = "11/14/23, 10:13 AM",
    )
}

@MmPreview
@MmDevicePreview
@Composable
private fun CityWeatherErrorPreview() {
    MeteoMartoTheme {
        CityWeatherContent(
            state = CityWeatherViewModel.UiState(
                content = CityWeatherViewModel.CityContent.Error(DomainError.Network.NoInternet),
            ),
            locationRationale = false,
            notificationRationale = false,
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onRefresh = {},
            onHideGpsDialog = {},
            onHideRationale = {},
            onLogoutConfirm = {},
            onLogoutCancel = {},
        )
    }
}

@MmPreview
@Composable
private fun CityWeatherNeedsLocationPreview() {
    MeteoMartoTheme {
        CityWeatherContent(
            state = CityWeatherViewModel.UiState(
                content = CityWeatherViewModel.CityContent.NeedsLocation,
            ),
            locationRationale = false,
            notificationRationale = false,
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onRefresh = {},
            onHideGpsDialog = {},
            onHideRationale = {},
            onLogoutConfirm = {},
            onLogoutCancel = {},
        )
    }
}

@MmPreview
@Composable
private fun CityWeatherLoadingPreview() {
    MeteoMartoTheme {
        CityWeatherContent(
            state = CityWeatherViewModel.UiState(isLoading = true),
            locationRationale = false,
            notificationRationale = false,
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onRefresh = {},
            onHideGpsDialog = {},
            onHideRationale = {},
            onLogoutConfirm = {},
            onLogoutCancel = {},
        )
    }
}

@MmPreview
@Composable
private fun LogoutDialogPalettesPreview() {
    MeteoMartoTheme {
        Column(verticalArrangement = Arrangement.spacedBy(MeteoMartoTheme.spacing.medium)) {
            listOf(DayBaselinePalette, NightPalette, ExtremeAlertPalette).forEach { palette ->
                MeteoMartoTheme(palette = palette) {
                    Surface(color = MeteoMartoTheme.colors.background) {
                        Surface(
                            shape = MeteoMartoTheme.shapes.dialog,
                            color = MeteoMartoTheme.colors.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MeteoMartoTheme.spacing.medium),
                        ) {
                            MmDialogPreviewLayout(
                                modifier = Modifier.padding(MeteoMartoTheme.spacing.large),
                                title = {
                                    MmText.HeadlineSmall(
                                        text = stringResource(R.string.logout_title),
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                text = {
                                    MmText.BodyMedium(
                                        text = stringResource(R.string.logout_explanation),
                                    )
                                },
                                confirmButton = {
                                    MmSecondaryButton(onClick = {}) {
                                        MmText.LabelLarge(text = stringResource(R.string.logout_accept))
                                    }
                                },
                                dismissButton = {
                                    MmTertiaryButton(onClick = {}) {
                                        MmText.LabelLarge(text = stringResource(R.string.logout_cancel))
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val REFRESH_INDICATOR_LABEL = "RefreshIndicatorAnimation"
