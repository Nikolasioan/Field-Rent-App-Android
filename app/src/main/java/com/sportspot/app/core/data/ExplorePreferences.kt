package com.sportspot.app.core.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sportspot.app.core.location.NearMeRadius
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.exploreDataStore by preferencesDataStore(name = "explore")

/** Explore choices remembered between visits. Only the radius: the location itself is never stored. */
@Singleton
class ExplorePreferences @Inject constructor(@ApplicationContext private val context: Context) {

    suspend fun radiusKm(): Int = context.exploreDataStore.data.map { NearMeRadius.sanitize(it[RADIUS_KM]) }.first()

    suspend fun setRadiusKm(km: Int) {
        context.exploreDataStore.edit { it[RADIUS_KM] = NearMeRadius.sanitize(km) }
    }

    private companion object {
        val RADIUS_KM = intPreferencesKey("near_me_radius_km")
    }
}
