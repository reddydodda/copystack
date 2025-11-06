package com.budgettracker.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromRecurringType(value: RecurringType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toRecurringType(value: String?): RecurringType? {
        return value?.let { RecurringType.valueOf(it) }
    }
}
