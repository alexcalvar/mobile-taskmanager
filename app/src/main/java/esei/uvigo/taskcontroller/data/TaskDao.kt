package esei.uvigo.taskcontroller.data

import esei.uvigo.taskcontroller.Task
import androidx.lifecycle.LiveData
import androidx.room.*
import esei.uvigo.taskcontroller.Category

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE syncStatus != 'PENDING_DELETE'")
    fun getVisibleTasks(): LiveData<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE localId = :id LIMIT 1")
    suspend fun getTaskByLocalId(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: String?): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    // Borra las tareas que ya están sincronizadas
    // y que no están en la lista de ids que nos acaba de mandar el servidor
    @Query("DELETE FROM tasks WHERE remoteId NOT IN (:remoteIds) AND syncStatus = 'SYNCED'")
    suspend fun deleteSyncedTasksNotInList(remoteIds: List<String>)

    // Sobrecarga para cuando la lista remota está vacía
    @Query("DELETE FROM tasks WHERE syncStatus = 'SYNCED'")
    suspend fun deleteAllSynced()


}