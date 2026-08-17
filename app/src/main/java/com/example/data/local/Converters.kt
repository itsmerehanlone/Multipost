package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.MediaType
import com.example.data.model.PostStatus
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.data.model.VisibilityType
import org.json.JSONArray

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        if (value.isNullOrEmpty()) return "[]"
        val array = JSONArray()
        value.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val list = mutableListOf<String>()
        try {
            val array = JSONArray(value)
            for (i in 0 until array.length()) {
                list.add(array.getString(i))
            }
        } catch (e: Exception) {
            // fallback if comma-separated
            return value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return list
    }

    @TypeConverter
    fun fromPlatformList(value: List<SocialPlatform>?): String {
        if (value.isNullOrEmpty()) return "[]"
        val array = JSONArray()
        value.forEach { array.put(it.name) }
        return array.toString()
    }

    @TypeConverter
    fun toPlatformList(value: String?): List<SocialPlatform> {
        if (value.isNullOrBlank()) return emptyList()
        val list = mutableListOf<SocialPlatform>()
        try {
            val array = JSONArray(value)
            for (i in 0 until array.length()) {
                val name = array.getString(i)
                try {
                    list.add(SocialPlatform.valueOf(name))
                } catch (e: Exception) {
                    // ignore unknown
                }
            }
        } catch (e: Exception) {
            // fallback
        }
        return list
    }

    @TypeConverter
    fun fromSocialPlatform(value: SocialPlatform?): String = value?.name ?: SocialPlatform.INSTAGRAM.name

    @TypeConverter
    fun toSocialPlatform(value: String?): SocialPlatform {
        return try {
            if (value != null) SocialPlatform.valueOf(value) else SocialPlatform.INSTAGRAM
        } catch (e: Exception) {
            SocialPlatform.INSTAGRAM
        }
    }

    @TypeConverter
    fun fromPostStatus(value: PostStatus?): String = value?.name ?: PostStatus.DRAFT.name

    @TypeConverter
    fun toPostStatus(value: String?): PostStatus {
        return try {
            if (value != null) PostStatus.valueOf(value) else PostStatus.DRAFT
        } catch (e: Exception) {
            PostStatus.DRAFT
        }
    }

    @TypeConverter
    fun fromMediaType(value: MediaType?): String = value?.name ?: MediaType.IMAGE.name

    @TypeConverter
    fun toMediaType(value: String?): MediaType {
        return try {
            if (value != null) MediaType.valueOf(value) else MediaType.IMAGE
        } catch (e: Exception) {
            MediaType.IMAGE
        }
    }

    @TypeConverter
    fun fromPostType(value: PostType?): String = value?.name ?: PostType.FEED.name

    @TypeConverter
    fun toPostType(value: String?): PostType {
        return try {
            if (value != null) PostType.valueOf(value) else PostType.FEED
        } catch (e: Exception) {
            PostType.FEED
        }
    }

    @TypeConverter
    fun fromVisibilityType(value: VisibilityType?): String = value?.name ?: VisibilityType.PUBLIC.name

    @TypeConverter
    fun toVisibilityType(value: String?): VisibilityType {
        return try {
            if (value != null) VisibilityType.valueOf(value) else VisibilityType.PUBLIC
        } catch (e: Exception) {
            VisibilityType.PUBLIC
        }
    }
}
