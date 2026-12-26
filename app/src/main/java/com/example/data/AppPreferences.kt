package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "neema_book_prefs")

enum class AnimationQuality { LOW, BALANCED, ULTRA }

data class BookSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.55f,
    val showButterflies: Boolean = true,
    val showPetals: Boolean = true,
    val showParticles: Boolean = true,
    val showHearts: Boolean = true,
    val showLightRays: Boolean = true,
    val animatePortrait: Boolean = true,
    val penTypingEffect: Boolean = true,
    val showJesusGuide: Boolean = true,
    val showAngels: Boolean = true,
    val quality: AnimationQuality = AnimationQuality.ULTRA,
    val localOnlyMode: Boolean = false
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SHOW_BUTTERFLIES = booleanPreferencesKey("show_butterflies")
        val SHOW_PETALS = booleanPreferencesKey("show_petals")
        val SHOW_PARTICLES = booleanPreferencesKey("show_particles")
        val SHOW_HEARTS = booleanPreferencesKey("show_hearts")
        val SHOW_LIGHT_RAYS = booleanPreferencesKey("show_light_rays")
        val ANIMATE_PORTRAIT = booleanPreferencesKey("animate_portrait")
        val PEN_TYPING_EFFECT = booleanPreferencesKey("pen_typing_effect")
        val SHOW_JESUS_GUIDE = booleanPreferencesKey("show_jesus_guide")
        val SHOW_ANGELS = booleanPreferencesKey("show_angels")
        val QUALITY = stringPreferencesKey("animation_quality")
        val LOCAL_ONLY = booleanPreferencesKey("local_only_mode")
    }

    val settingsFlow: Flow<BookSettings> = context.dataStore.data.map { prefs ->
        val qualityStr = prefs[Keys.QUALITY] ?: AnimationQuality.ULTRA.name
        val quality = runCatching { AnimationQuality.valueOf(qualityStr) }
            .getOrDefault(AnimationQuality.ULTRA)
        BookSettings(
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.55f,
            showButterflies = prefs[Keys.SHOW_BUTTERFLIES] ?: true,
            showPetals = prefs[Keys.SHOW_PETALS] ?: true,
            showParticles = prefs[Keys.SHOW_PARTICLES] ?: true,
            showHearts = prefs[Keys.SHOW_HEARTS] ?: true,
            showLightRays = prefs[Keys.SHOW_LIGHT_RAYS] ?: true,
            animatePortrait = prefs[Keys.ANIMATE_PORTRAIT] ?: true,
            penTypingEffect = prefs[Keys.PEN_TYPING_EFFECT] ?: true,
            showJesusGuide = prefs[Keys.SHOW_JESUS_GUIDE] ?: true,
            showAngels = prefs[Keys.SHOW_ANGELS] ?: true,
            quality = quality,
            localOnlyMode = prefs[Keys.LOCAL_ONLY] ?: false
        )
    }

    suspend fun updateSettings(transform: (BookSettings) -> BookSettings) {
        context.dataStore.edit { prefs ->
            val current = BookSettings(
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
                musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.55f,
                showButterflies = prefs[Keys.SHOW_BUTTERFLIES] ?: true,
                showPetals = prefs[Keys.SHOW_PETALS] ?: true,
                showParticles = prefs[Keys.SHOW_PARTICLES] ?: true,
                showHearts = prefs[Keys.SHOW_HEARTS] ?: true,
                showLightRays = prefs[Keys.SHOW_LIGHT_RAYS] ?: true,
                animatePortrait = prefs[Keys.ANIMATE_PORTRAIT] ?: true,
                penTypingEffect = prefs[Keys.PEN_TYPING_EFFECT] ?: true,
                showJesusGuide = prefs[Keys.SHOW_JESUS_GUIDE] ?: true,
                showAngels = prefs[Keys.SHOW_ANGELS] ?: true,
                quality = runCatching {
                    AnimationQuality.valueOf(prefs[Keys.QUALITY] ?: AnimationQuality.ULTRA.name)
                }.getOrDefault(AnimationQuality.ULTRA),
                localOnlyMode = prefs[Keys.LOCAL_ONLY] ?: false
            )
            val next = transform(current)
            prefs[Keys.MUSIC_ENABLED] = next.musicEnabled
            prefs[Keys.SFX_ENABLED] = next.sfxEnabled
            prefs[Keys.MUSIC_VOLUME] = next.musicVolume
            prefs[Keys.SHOW_BUTTERFLIES] = next.showButterflies
            prefs[Keys.SHOW_PETALS] = next.showPetals
            prefs[Keys.SHOW_PARTICLES] = next.showParticles
            prefs[Keys.SHOW_HEARTS] = next.showHearts
            prefs[Keys.SHOW_LIGHT_RAYS] = next.showLightRays
            prefs[Keys.ANIMATE_PORTRAIT] = next.animatePortrait
            prefs[Keys.PEN_TYPING_EFFECT] = next.penTypingEffect
            prefs[Keys.SHOW_JESUS_GUIDE] = next.showJesusGuide
            prefs[Keys.SHOW_ANGELS] = next.showAngels
            prefs[Keys.QUALITY] = next.quality.name
            prefs[Keys.LOCAL_ONLY] = next.localOnlyMode
        }
    }
}
