package com.somou.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.somou.app.data.local.dao.ShoppingDao
import com.somou.app.data.local.entity.CartItemEntity
import com.somou.app.data.local.entity.ShoppingTripEntity

@Database(
    entities = [
        ShoppingTripEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SomouDatabase : RoomDatabase() {
    abstract fun shoppingDao(): ShoppingDao
}
