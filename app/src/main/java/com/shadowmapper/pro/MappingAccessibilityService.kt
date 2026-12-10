package com.shadowmapper.pro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import org.json.JSONArray

/**
 * User-enabled Android accessibility feature.
 * Maps only configured physical key-down events to a single user-selected tap.
 * No macros, repeated actions, anti-cheat bypass, or background game automation.
 */
class MappingAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return false
        val prefs = getSharedPreferences("shadow_mapper_profiles", MODE_PRIVATE)
        val expectedPackage = prefs.getString("active_package", "").orEmpty()
        if (expectedPackage.isBlank()) return false
        val currentPackage = rootInActiveWindow?.packageName?.toString().orEmpty()
        if (currentPackage != expectedPackage) return false

        val raw = prefs.getString("active_mappings", "[]") ?: "[]"
        val mappings = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        for (i in 0 until mappings.length()) {
            val item = mappings.optJSONObject(i) ?: continue
            if (!item.optBoolean("enabled", true) || item.optInt("keyCode") != event.keyCode) continue
            val x = item.optDouble("x", .5).toFloat().coerceIn(0f, 1f) * resources.displayMetrics.widthPixels
            val y = item.optDouble("y", .5).toFloat().coerceIn(0f, 1f) * resources.displayMetrics.heightPixels
            val path = Path().apply { moveTo(x, y) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 70))
                .build()
            dispatchGesture(gesture, null, null)
            return true
        }
        return false
    }
}
