package com.meowmurmur.kursach.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;
import kotlinx.coroutines.flow.Flow;

@Dao
public interface SavedCityDao {

    @Query("SELECT * FROM saved_cities ORDER BY display_order ASC")
    Flow<List<SavedCityEntity>> observeSavedCities();

    @Query("SELECT COALESCE(MAX(display_order), -1) FROM saved_cities")
    int getMaxDisplayOrder();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(SavedCityEntity city);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<SavedCityEntity> cities);

    @Query("SELECT COUNT(*) FROM saved_cities")
    int countSavedCities();

    @Query("DELETE FROM saved_cities WHERE id = :cityId")
    void deleteById(String cityId);
}
