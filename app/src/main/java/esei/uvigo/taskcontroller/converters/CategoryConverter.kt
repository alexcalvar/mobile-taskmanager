package esei.uvigo.taskcontroller.converters

import esei.uvigo.taskcontroller.Category
import androidx.room.TypeConverter

class CategoryConverter {

    @TypeConverter
    fun fromString(value: String?): Category? =
        value?.let { Category.valueOf(it) }

    @TypeConverter
    fun categoryToString(category: Category?): String? =
        category?.name
}
