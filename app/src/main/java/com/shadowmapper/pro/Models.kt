package com.shadowmapper.pro

import org.json.JSONArray
import org.json.JSONObject

data class KeyMapping(
    val keyName: String,
    val keyCode: Int,
    val x: Float,
    val y: Float,
    val enabled: Boolean = true
) {
    fun toJson() = JSONObject().apply {
        put("keyName", keyName); put("keyCode", keyCode)
        put("x", x.toDouble()); put("y", y.toDouble()); put("enabled", enabled)
    }
    companion object {
        fun fromJson(o: JSONObject) = KeyMapping(
            o.optString("keyName", "KEY"),
            o.optInt("keyCode", 0),
            o.optDouble("x", .5).toFloat(),
            o.optDouble("y", .5).toFloat(),
            o.optBoolean("enabled", true)
        )
    }
}

data class GameProfile(
    val id: String,
    val name: String,
    val packageName: String,
    val mappings: List<KeyMapping>
) {
    fun toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("packageName", packageName)
        put("mappings", JSONArray().also { a -> mappings.forEach { a.put(it.toJson()) } })
    }
    companion object {
        fun fromJson(o: JSONObject): GameProfile {
            val a = o.optJSONArray("mappings") ?: JSONArray()
            return GameProfile(o.optString("id"), o.optString("name", "Profile"),
                o.optString("packageName"), (0 until a.length()).mapNotNull {
                    a.optJSONObject(it)?.let(KeyMapping::fromJson)
                })
        }
    }
}

object KeyCodes {
    val supported = linkedMapOf(
        "W" to android.view.KeyEvent.KEYCODE_W,
        "A" to android.view.KeyEvent.KEYCODE_A,
        "S" to android.view.KeyEvent.KEYCODE_S,
        "D" to android.view.KeyEvent.KEYCODE_D,
        "SPACE" to android.view.KeyEvent.KEYCODE_SPACE,
        "ENTER" to android.view.KeyEvent.KEYCODE_ENTER,
        "J" to android.view.KeyEvent.KEYCODE_J,
        "K" to android.view.KeyEvent.KEYCODE_K,
        "L" to android.view.KeyEvent.KEYCODE_L,
        "U" to android.view.KeyEvent.KEYCODE_U,
        "I" to android.view.KeyEvent.KEYCODE_I,
        "Q" to android.view.KeyEvent.KEYCODE_Q,
        "E" to android.view.KeyEvent.KEYCODE_E,
        "R" to android.view.KeyEvent.KEYCODE_R,
        "F" to android.view.KeyEvent.KEYCODE_F,
        "SHIFT" to android.view.KeyEvent.KEYCODE_SHIFT_LEFT
    )
}
