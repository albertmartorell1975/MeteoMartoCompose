package com.martorell.albert.meteomartocompose.ui.screens.favorites

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndMotion

@OptIn(ExperimentalSharedTransitionApi::class)
internal val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

internal val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

internal enum class FavoriteHeroAnchor {
    CONTAINER,
    TITLE,
    ICON,
    TEMPERATURE,
}

internal data class FavoriteHeroKey(
    val cityKey: String,
    val anchor: FavoriteHeroAnchor,
)

/**
 * Normalizes city keys and filters out blank or colliding entries so shared-element keys match
 * trimmed navigation route arguments without throwing duplicate-key errors.
 */
internal object FavoriteHeroKeys {
    fun normalize(rawCityKey: String?): String? =
        rawCityKey?.trim()?.takeIf { it.isNotEmpty() }

    fun keyFor(rawCityKey: String?, anchor: FavoriteHeroAnchor): FavoriteHeroKey? =
        normalize(rawCityKey)?.let { FavoriteHeroKey(cityKey = it, anchor = anchor) }

    fun uniqueCityKeys(rawKeys: List<String>): Set<String> =
        rawKeys
            .mapNotNull(::normalize)
            .groupingBy { it }
            .eachCount()
            .filterValues { count -> count == 1 }
            .keys
}

@OptIn(ExperimentalSharedTransitionApi::class)
private val HeroBoundsTransform = BoundsTransform { _, _ -> FndMotion.HeroBoundsSpec }

/**
 * Applies a shared container bounds transform for the given [cityKey] and [shape], returning this
 * modifier unchanged outside a [SharedTransitionScope] / [AnimatedVisibilityScope] or when blank.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.favoriteHeroContainer(
    cityKey: String?,
    shape: Shape,
): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    val key = FavoriteHeroKeys.keyFor(cityKey, FavoriteHeroAnchor.CONTAINER) ?: return this
    return with(sharedScope) {
        this@favoriteHeroContainer.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            enter = fadeIn(animationSpec = FndMotion.HeroFadeEnterSpec),
            exit = fadeOut(animationSpec = FndMotion.HeroFadeExitSpec),
            boundsTransform = HeroBoundsTransform,
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = OverlayClip(shape),
            zIndexInOverlay = 0f,
        )
    }
}

/**
 * Applies a scaled shared-bounds transform for the city title anchor, falling back to a no-op
 * outside an active shared transition or when [cityKey] is blank.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.favoriteHeroTitle(cityKey: String?): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    val key = FavoriteHeroKeys.keyFor(cityKey, FavoriteHeroAnchor.TITLE) ?: return this
    return with(sharedScope) {
        this@favoriteHeroTitle.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            enter = fadeIn(animationSpec = FndMotion.HeroFadeEnterSpec),
            exit = fadeOut(animationSpec = FndMotion.HeroFadeExitSpec),
            boundsTransform = HeroBoundsTransform,
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
            ),
            zIndexInOverlay = 1f,
        )
    }
}

/**
 * Applies a shared-element transform for the weather icon anchor, falling back to a no-op
 * outside an active shared transition or when [cityKey] is blank.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.favoriteHeroIcon(cityKey: String?): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    val key = FavoriteHeroKeys.keyFor(cityKey, FavoriteHeroAnchor.ICON) ?: return this
    return with(sharedScope) {
        this@favoriteHeroIcon.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = HeroBoundsTransform,
            zIndexInOverlay = 1f,
        )
    }
}

/**
 * Applies a scaled shared-bounds transform for the temperature anchor, falling back to a no-op
 * outside an active shared transition or when [cityKey] is blank.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.favoriteHeroTemperature(cityKey: String?): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    val key = FavoriteHeroKeys.keyFor(cityKey, FavoriteHeroAnchor.TEMPERATURE) ?: return this
    return with(sharedScope) {
        this@favoriteHeroTemperature.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            enter = fadeIn(animationSpec = FndMotion.HeroFadeEnterSpec),
            exit = fadeOut(animationSpec = FndMotion.HeroFadeExitSpec),
            boundsTransform = HeroBoundsTransform,
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
            ),
            zIndexInOverlay = 1f,
        )
    }
}

/**
 * Skips intermediate lookahead sizing on non-shared detail content during container morphs,
 * falling back to a no-op outside a [SharedTransitionScope].
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.favoriteHeroContentSkipLookahead(): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    return with(sharedScope) {
        this@favoriteHeroContentSkipLookahead.skipToLookaheadSize()
    }
}
