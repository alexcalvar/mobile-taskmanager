package esei.uvigo.taskcontroller

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Json
import java.time.LocalDate

// // TAREA 03. Construir clases de datos que representen la estructura de la respuesta de la API.

// TAREA 03.01. La anotación @JsonClass aquí le indica a Moshi que debe generar el adaptador para esta clase
// durante el tiempo de compilación.

@JsonClass(generateAdapter = true)
data class TaskDto(
    // TAREA 03.02. La anotación @Json mapea el campo JSON "name" a la propiedad Kotlin "countryName".
    // Esta es una buena práctica para desacoplar los nombres de los campos de la API de las convenciones de nomenclatura de Kotlin
    // y es esencial para la seguridad de la ofuscación.
    @Json(name = "_id")
    val _id: String?, //para la api hay q cambiar el tipo a string no nulleable
    @Json(name = "title")
    var title: String,
    @Json(name = "description")
    var description: String,
    @Json(name = "dueDate")
    var dueDate: LocalDate,
    //moshi entiende enum y los maneja automaticamente sin necesidad de @Jsom
    @Json(name = "category")
    var category: Category,
    @Json(name = "isDone")
    var isDone: Boolean = false,
    @Json(name = "order")
    var order : Int
)
