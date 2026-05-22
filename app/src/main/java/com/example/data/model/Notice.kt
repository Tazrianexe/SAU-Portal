package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // e.g. "Academic", "Admission", "Administrative", "Events"
    val publishDate: String,
    val shortDescription: String,
    val fullBody: String,
    val attachmentUrl: String = "",
    val isBookmarked: Boolean = false
)
