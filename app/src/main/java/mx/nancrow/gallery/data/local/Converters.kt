package mx.nancrow.gallery.data.local

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromLongList(list: List<Long>?): String =
        list?.joinToString(",") ?: ""

    @TypeConverter
    fun toLongList(value: String?): List<Long> =
        value?.takeIf { it.isNotBlank() }
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?: emptyList()

    @TypeConverter
    fun fromStringList(list: List<String>?): String =
        list?.joinToString("||") ?: ""

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        value?.takeIf { it.isNotBlank() }
            ?.split("||")
            ?: emptyList()
}
