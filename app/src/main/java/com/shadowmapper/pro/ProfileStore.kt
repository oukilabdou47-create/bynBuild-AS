package com.shadowmapper.pro

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("shadow_mapper_profiles", Context.MODE_PRIVATE)

    fun all(): List<GameProfile> {
        val raw = prefs.getString("profiles", "[]") ?: "[]"
        return try {
            val a = JSONArray(raw)
            (0 until a.length()).mapNotNull { a.optJSONObject(it)?.let(GameProfile::fromJson) }
        } catch (_: Exception) { emptyList() }
    }

    fun save(profile: GameProfile) {
        val list = all().filterNot { it.id == profile.id } + profile
        prefs.edit().putString("profiles", JSONArray().also { a ->
            list.forEach { a.put(it.toJson()) }
        }.toString()).apply()
    }

    fun delete(id: String) {
        val list = all().filterNot { it.id == id }
        prefs.edit().putString("profiles", JSONArray().also { a ->
            list.forEach { a.put(it.toJson()) }
        }.toString()).apply()
    }

    fun active(): GameProfile? {
        val id = prefs.getString("active_profile", null) ?: return null
        return all().firstOrNull { it.id == id }
    }

    fun setActive(profile: GameProfile) {
        prefs.edit().putString("active_profile", profile.id)
            .putString("active_package", profile.packageName)
            .putString("active_mappings", JSONArray().also { a ->
                profile.mappings.forEach { a.put(it.toJson()) }
            }.toString()).apply()
    }

    fun newProfile() = GameProfile(UUID.randomUUID().toString(), "New profile", "", emptyList())

    fun exportJson(): String = JSONObject().apply {
        put("format", "shadow-mapper-profile-v1")
        put("profiles", JSONArray().also { a -> all().forEach { a.put(it.toJson()) } })
    }.toString(2)

    fun importJson(raw: String): Int {
        val root = JSONObject(raw)
        require(root.optString("format") == "shadow-mapper-profile-v1") { "Unsupported profile file" }
        val a = root.optJSONArray("profiles") ?: JSONArray()
        var count = 0
        for (i in 0 until a.length()) {
            val item = a.optJSONObject(i) ?: continue
            save(GameProfile.fromJson(item))
            count++
        }
        return count
    }
}
