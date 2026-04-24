package com.meowmurmur.kursach.data.local

import com.meowmurmur.kursach.domain.model.SavedCity

fun SavedCityEntity.toDomain(): SavedCity {
    return SavedCity(
        id = id,
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude
    )
}

fun SavedCity.toEntity(displayOrder: Int): SavedCityEntity {
    return SavedCityEntity(
        id,
        name,
        country,
        latitude,
        longitude,
        displayOrder
    )
}
