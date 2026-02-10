package esei.uvigo.taskcontroller.api


import com.squareup.moshi.FromJson
import com.squareup.moshi.ToJson
import java.time.LocalDate

class LocalDateAdapter {

    @ToJson
    fun toJson(value: LocalDate?): String? {
        return value?.toString()
    }

    @FromJson
    fun fromJson(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }
}