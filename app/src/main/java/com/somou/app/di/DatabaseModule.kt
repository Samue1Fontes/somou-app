package com.somou.app.di

import android.content.Context
import androidx.room.Room
import com.somou.app.data.local.SomouDatabase
import com.somou.app.data.local.dao.ShoppingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSomouDatabase(
        @ApplicationContext context: Context
    ): SomouDatabase = Room.databaseBuilder(
        context,
        SomouDatabase::class.java,
        "somou.db"
    )
        .addMigrations(SomouDatabase.MIGRATION_1_2)
        .build()

    @Provides
    fun provideShoppingDao(database: SomouDatabase): ShoppingDao =
        database.shoppingDao()
}
