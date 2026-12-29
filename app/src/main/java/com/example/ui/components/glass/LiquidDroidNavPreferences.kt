package com.example.ui.components.glass

import android.content.Context
import io.github.neoruaa.glasmio.core.DefaultGlassDiffusion
import io.github.neoruaa.glasmio.core.normalizeGlassDiffusion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists LiquidDroid / Glasmio navigation bar material preferences (diffusion / 扩散).
 * Mirrors the exact SharedPreferences + StateFlow pattern used by ThemeTintPreferences.
 */
object LiquidDroidNavPreferences {
    private const val PREFS_NAME = "startup_prefs_v1"
    private const val KEY_DIFFUSION = "liquid_droid_nav_diffusion"

    @Volatile
    private var hydrated = false

    private val _diffusion = MutableStateFlow(DefaultGlassDiffusion)
    val diffusion: StateFlow<Float> = _diffusion.asStateFlow()

    fun hydrate(context: Context) {
        if (hydrated) return
        synchronized(this) {
            if (hydrated) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _diffusion.value = normalizeGlassDiffusion(prefs.getFloat(KEY_DIFFUSION, DefaultGlassDiffusion))
            hydrated = true
        }
    }

    fun setDiffusion(context: Context, value: Float) {
        val normalized = normalizeGlassDiffusion(value)
        _diffusion.value = normalized
        hydrated = true
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_DIFFUSION, normalized)
            .apply()
    }
}
