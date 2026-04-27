package com.meowmurmur.kursach.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCityDao {

    @Query("SELECT * FROM saved_cities ORDER BY display_order ASC")
    fun observeSavedCities(): Flow<List<SavedCityEntity>>

    @Query("SELECT COALESCE(MAX(display_order), -1) FROM saved_cities")
    fun getMaxDisplayOrder(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(city: SavedCityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertAll(cities: List<SavedCityEntity>)

    @Query("SELECT COUNT(*) FROM saved_cities")
    fun countSavedCities(): Int

    @Query("DELETE FROM saved_cities WHERE id = :cityId")
    fun deleteById(cityId: String)
}
