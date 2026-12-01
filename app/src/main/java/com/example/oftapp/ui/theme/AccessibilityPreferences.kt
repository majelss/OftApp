package com.example.oftapp.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Estado global reactivo de preferencias de accesibilidad visual (WCAG 2.2 AA).
 * Permite aumentar/disminuir el tamaño de fuente en toda la aplicación respetando
 * el escalado del sistema operativo y persistiendo la elección localmente.
 */
object AccessibilityPreferences {

    private const val PREFS_NAME = "oftapp_accessibility_prefs"
    private const val KEY_FONT_SCALE = "key_font_scale"
    private const val MIN_SCALE = 0.85f
    private const val MAX_SCALE = 1.35f
    private const val STEP = 0.15f

    private val _fontScale = MutableStateFlow(1.0f)
    val fontScale: StateFlow<Float> = _fontScale.asStateFlow()

    fun cargar(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getFloat(KEY_FONT_SCALE, 1.0f)
        _fontScale.value = saved.coerceIn(MIN_SCALE, MAX_SCALE)
    }

    fun aumentarFuente(context: Context? = null) {
        val nuevo = (_fontScale.value + STEP).coerceAtMost(MAX_SCALE)
        actualizar(nuevo, context)
    }

    fun disminuirFuente(context: Context? = null) {
        val nuevo = (_fontScale.value - STEP).coerceAtLeast(MIN_SCALE)
        actualizar(nuevo, context)
    }

    fun setNivel(nivel: String, context: Context? = null) {
        val nuevo = when (nivel) {
            "A" -> 1.0f
            "A+" -> 1.15f
            "A++" -> 1.30f
            else -> 1.0f
        }
        actualizar(nuevo, context)
    }

    fun reset() {
        _fontScale.value = 1.0f
    }

    private fun actualizar(valor: Float, context: Context?) {
        val clamped = (Math.round(valor * 100f) / 100f).coerceIn(MIN_SCALE, MAX_SCALE)
        _fontScale.value = clamped
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putFloat(KEY_FONT_SCALE, clamped)
            ?.apply()
    }
}
