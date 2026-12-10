package com.martorell.albert.meteomartocompose.di.favorites

import com.martorell.albert.meteomartocompose.ui.screens.favorites.PendingFavoriteDeleteStore
import com.martorell.albert.meteomartocompose.ui.screens.favorites.SavedStatePendingFavoriteDeleteStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal abstract class FavoritesViewModelBindingModule {

    @Binds
    internal abstract fun bindPendingFavoriteDeleteStore(
        impl: SavedStatePendingFavoriteDeleteStore,
    ): PendingFavoriteDeleteStore
}
