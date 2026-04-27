package com.meowmurmur.kursach.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_cities")
public final class SavedCityEntity {

    @PrimaryKey
    @NonNull
    public final String id;

    @NonNull
    public final String name;

    @NonNull
    public final String country;

    public final double latitude;

    public final double longitude;

    @ColumnInfo(name = "display_order")
    public final int displayOrder;

    public SavedCityEntity(
        @NonNull String id,
        @NonNull String name,
        @NonNull String country,
        double latitude,
        double longitude,
        int displayOrder
    ) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.displayOrder = displayOrder;
    }
}
