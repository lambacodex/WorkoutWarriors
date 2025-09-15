package com.roman.firebaseauthdemoapp.pages

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weightEntry: WeightEntry)

    @Query("SELECT * FROM weight_entries WHERE userId = :userId ORDER BY date DESC")
    fun getWeightsForUser(userId: Int): Flow<List<WeightEntry>>

    @Transaction
    @Query("SELECT * FROM user_table WHERE id = :userId")
    fun getUserWithWeights(userId: Int): Flow<UserWithWeights>

    @Query("DELETE FROM weight_entries WHERE userId = :userId")
    suspend fun deleteWeightsForUser(userId: Int)
    // Método para eliminar una entrada de peso específica por su ID
    @Query("DELETE FROM weight_entries WHERE id = :entryId")
    suspend fun deleteWeight(entryId: Int)
}
