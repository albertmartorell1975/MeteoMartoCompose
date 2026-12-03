package com.martorell.albert.meteomartocompose.di.auth

import com.martorell.albert.meteomartocompose.ui.screens.auth.AuthEmailDraftStore
import com.martorell.albert.meteomartocompose.ui.screens.auth.SavedStateAuthEmailDraftStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal abstract class AuthViewModelBindingModule {

    @Binds
    internal abstract fun bindAuthEmailDraftStore(
        impl: SavedStateAuthEmailDraftStore,
    ): AuthEmailDraftStore
}
