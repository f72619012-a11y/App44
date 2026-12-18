package com.example.data.model

import androidx.annotation.StringRes
import com.example.R

enum class LookCategory(
    val storageKey: String,
    @param:StringRes val labelRes: Int,
) {
    BRIDAL("bridal", R.string.category_bridal),
    RECEPTION("reception", R.string.category_reception),
    HOLUD("holud", R.string.category_holud),
    PARTY("party", R.string.category_party),
    HAIR_SAREE("hair_saree", R.string.category_hair_saree);

    companion object {
        fun fromKey(key: String): LookCategory =
            entries.firstOrNull { it.storageKey == key } ?: BRIDAL
    }
}

enum class LookSource(
    val storageKey: String,
    @param:StringRes val labelRes: Int,
) {
    CAMERA("camera", R.string.source_camera),
    AUTO_SYNC("auto_sync", R.string.source_auto_sync),
    GALLERY("gallery", R.string.source_gallery);

    companion object {
        fun fromKey(key: String): LookSource =
            entries.firstOrNull { it.storageKey == key } ?: GALLERY
    }
}
