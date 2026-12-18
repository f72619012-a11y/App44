package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "looks")
data class LookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val categoryKey: String,
    val notes: String = "",
    val localFilePath: String,
    val sourceDocumentUri: String? = null,
    val sourceType: String,
    val isFavorite: Boolean = false,
    val isClientLiked: Boolean = false,
    val showInClientMode: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
