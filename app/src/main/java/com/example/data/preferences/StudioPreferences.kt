package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LookCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_settings")

data class StudioSettings(
    val studioName: String = "",
    val languageCode: String = "en",
    val linkedFolderUri: String? = null,
    val linkedFolderLabel: String? = null,
    val autoSyncOnOpen: Boolean = true,
    val defaultCategoryKey: String = LookCategory.BRIDAL.storageKey,
    val requireShowcasePin: Boolean = false,
    val showcasePin: String = "1234",
    val lastSyncedMillis: Long = 0L,
)

class StudioPreferences(private val context: Context) {

    private object Keys {
        val STUDIO_NAME = stringPreferencesKey("studio_name")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val LINKED_FOLDER_URI = stringPreferencesKey("linked_folder_uri")
        val LINKED_FOLDER_LABEL = stringPreferencesKey("linked_folder_label")
        val AUTO_SYNC_ON_OPEN = booleanPreferencesKey("auto_sync_on_open")
        val DEFAULT_CATEGORY_KEY = stringPreferencesKey("default_category_key")
        val REQUIRE_SHOWCASE_PIN = booleanPreferencesKey("require_showcase_pin")
        val SHOWCASE_PIN = stringPreferencesKey("showcase_pin")
        val LAST_SYNCED_MILLIS = longPreferencesKey("last_synced_millis")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        StudioSettings(
            studioName = prefs[Keys.STUDIO_NAME].orEmpty(),
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            linkedFolderUri = prefs[Keys.LINKED_FOLDER_URI],
            linkedFolderLabel = prefs[Keys.LINKED_FOLDER_LABEL],
            autoSyncOnOpen = prefs[Keys.AUTO_SYNC_ON_OPEN] ?: true,
            defaultCategoryKey = prefs[Keys.DEFAULT_CATEGORY_KEY] ?: LookCategory.BRIDAL.storageKey,
            requireShowcasePin = prefs[Keys.REQUIRE_SHOWCASE_PIN] ?: false,
            showcasePin = prefs[Keys.SHOWCASE_PIN] ?: "1234",
            lastSyncedMillis = prefs[Keys.LAST_SYNCED_MILLIS] ?: 0L,
        )
    }

    suspend fun setStudioName(name: String) {
        context.studioDataStore.edit { it[Keys.STUDIO_NAME] = name }
    }

    suspend fun setLanguageCode(code: String) {
        context.studioDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setLinkedFolder(uri: String?, label: String?) {
        context.studioDataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(Keys.LINKED_FOLDER_URI)
                prefs.remove(Keys.LINKED_FOLDER_LABEL)
            } else {
                prefs[Keys.LINKED_FOLDER_URI] = uri
                prefs[Keys.LINKED_FOLDER_LABEL] = label ?: "Camera Folder"
            }
        }
    }

    suspend fun setAutoSyncOnOpen(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.AUTO_SYNC_ON_OPEN] = enabled }
    }

    suspend fun setDefaultCategory(categoryKey: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_CATEGORY_KEY] = categoryKey }
    }

    suspend fun setRequireShowcasePin(required: Boolean) {
        context.studioDataStore.edit { it[Keys.REQUIRE_SHOWCASE_PIN] = required }
    }

    suspend fun setShowcasePin(pin: String) {
        context.studioDataStore.edit { it[Keys.SHOWCASE_PIN] = pin.take(4) }
    }

    suspend fun setLastSyncedMillis(timestamp: Long) {
        context.studioDataStore.edit { it[Keys.LAST_SYNCED_MILLIS] = timestamp }
    }
}
