package com.kampus.ecommerce.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CartDao {

    @Query("SELECT * FROM cart_table ORDER BY productId ASC")
    fun getAllCartItems(): LiveData<List<CartEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartEntity)

    @Query("DELETE FROM cart_table WHERE productId = :productId")
    suspend fun deleteById(productId: Int)

    @Query("DELETE FROM cart_table")
    suspend fun deleteAll()
}
