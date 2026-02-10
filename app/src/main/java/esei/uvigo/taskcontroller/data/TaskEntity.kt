package esei.uvigo.taskcontroller.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import esei.uvigo.taskcontroller.Category
import esei.uvigo.taskcontroller.SyncStatus
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val remoteId: String? = null,

    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category,
    val isDone: Boolean,
    val order: Int,

    val syncStatus: SyncStatus
)

