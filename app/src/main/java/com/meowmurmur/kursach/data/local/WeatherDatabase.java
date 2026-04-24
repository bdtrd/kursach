package com.meowmurmur.kursach.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
    entities = {SavedCityEntity.class},
    version = 1,
    exportSchema = false
)
public abstract class WeatherDatabase extends RoomDatabase {

    public abstract SavedCityDao savedCityDao();
}
