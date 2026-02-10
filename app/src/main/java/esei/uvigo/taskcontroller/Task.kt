package esei.uvigo.taskcontroller

import java.time.LocalDate

data class Task(
    var id: Long = 0,
    var title: String,
    var description: String,
    var dueDate: LocalDate,
    var category: Category,
    var isDone: Boolean,
    var order: Int
)

