package com.senac.restapi.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity)

    @Delete
    suspend fun deleteTrip(trip: TripEntity)

    @Query("SELECT * FROM trips WHERE userId = :userId ORDER BY dataInicio DESC")
    fun getTripsByUserId(userId: Int): Flow<List<TripEntity>>

    @Query(
        """
        SELECT * FROM trips
        WHERE userId = :userId
        AND LOWER(destino) = LOWER(:cidade)
        AND :dataAtual >= dataInicio
        AND :dataAtual <= dataFim
        ORDER BY dataInicio DESC
        LIMIT 1
        """
    )
    fun getCurrentTripByCity(userId: Int, cidade: String, dataAtual: Long): Flow<TripEntity?>

    @Query("SELECT * FROM trips WHERE id = :tripId LIMIT 1")
    suspend fun getTripById(tripId: Int): TripEntity?
}
