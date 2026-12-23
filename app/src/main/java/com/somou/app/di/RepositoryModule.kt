package com.somou.app.di

import com.somou.app.data.preferences.DataStoreThemeRepository
import com.somou.app.data.repository.RoomShoppingRepository
import com.somou.app.domain.repository.ShoppingRepository
import com.somou.app.domain.repository.ThemeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindShoppingRepository(
        impl: RoomShoppingRepository
    ): ShoppingRepository

    @Binds
    @Singleton
    abstract fun bindThemeRepository(
        impl: DataStoreThemeRepository
    ): ThemeRepository
}
