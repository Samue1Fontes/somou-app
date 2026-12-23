package com.somou.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.GroupPreference
import com.somou.app.domain.model.ShoppingTrip

@Entity(tableName = "shopping_trips")
data class ShoppingTripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "closed_at")
    val closedAt: Long? = null
) {
    fun toDomain(): ShoppingTrip = ShoppingTrip(
        id = id,
        startedAt = startedAt,
        closedAt = closedAt
    )
}

@Entity(
    tableName = "cart_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingTripEntity::class,
            parentColumns = ["id"],
            childColumns = ["trip_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["trip_id"]),
        Index(value = ["trip_id", "group_key"])
    ]
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "trip_id")
    val tripId: Long,
    @ColumnInfo(name = "raw_name")
    val rawName: String?,
    @ColumnInfo(name = "group_key")
    val groupKey: String?,
    @ColumnInfo(name = "unit_price_cents")
    val unitPriceCents: Long,
    @ColumnInfo(name = "quantity")
    val quantity: Int,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
) {
    fun toDomain(): CartItem = CartItem(
        id = id,
        tripId = tripId,
        rawName = rawName,
        groupKey = groupKey,
        unitPriceCents = unitPriceCents,
        quantity = quantity,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(item: CartItem): CartItemEntity = CartItemEntity(
            id = item.id,
            tripId = item.tripId,
            rawName = item.rawName,
            groupKey = item.groupKey,
            unitPriceCents = item.unitPriceCents,
            quantity = item.quantity,
            createdAt = item.createdAt
        )
    }
}

@Entity(
    tableName = "group_preferences",
    primaryKeys = ["trip_id", "group_key"],
    foreignKeys = [
        ForeignKey(
            entity = ShoppingTripEntity::class,
            parentColumns = ["id"],
            childColumns = ["trip_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["trip_id"])]
)
data class GroupPreferenceEntity(
    @ColumnInfo(name = "trip_id")
    val tripId: Long,
    @ColumnInfo(name = "group_key")
    val groupKey: String,
    @ColumnInfo(name = "is_fixed_price")
    val isFixedPrice: Boolean? = null,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int? = null
) {
    fun toDomain(): GroupPreference = GroupPreference(
        groupKey = groupKey,
        isFixedPrice = isFixedPrice,
        sortOrder = sortOrder
    )
}

data class TripSummaryRow(
    val id: Long,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "closed_at")
    val closedAt: Long,
    @ColumnInfo(name = "total_cents")
    val totalCents: Long,
    @ColumnInfo(name = "item_count")
    val itemCount: Int,
    @ColumnInfo(name = "total_units")
    val totalUnits: Int
)
