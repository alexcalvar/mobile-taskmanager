package esei.uvigo.taskcontroller

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.lifecycle.LiveData
import esei.uvigo.taskcontroller.api.TaskApiService
import esei.uvigo.taskcontroller.data.TaskDao
import androidx.lifecycle.map



class TaskRepository(
    private val context: Context,
    private val taskDao: TaskDao,
    private val taskApi: TaskApiService
) {

    private fun enqueueSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<TaskSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun getTasks(): LiveData<List<Task>> =
        taskDao.getVisibleTasks().map { entities ->
            entities.map { TaskMapper.entityToDomain(it) }
        }

    suspend fun refreshFromRemote() {
        try {
            //  Obtener datos del servidor
            val remoteTasks = taskApi.getAll()

            //  Extraer IDs remotos
            val remoteIds = remoteTasks.mapNotNull { it._id }

            //   Borrar locales que ya no existen en el servidor
            // (Solo si ya estaban sincronizadas, para no borrar trabajo pendiente de subir)
            if (remoteIds.isNotEmpty()) {
                taskDao.deleteSyncedTasksNotInList(remoteIds)
            } else {
                // Si el servidor devuelve lista vacía, borramos todas las sincronizadas locales
                taskDao.deleteAllSynced()
            }

            //  Insertar o Actualizar
            remoteTasks.forEach { dto ->
                val localEntity = taskDao.getByRemoteId(dto._id)

                if (localEntity != null) {
                    // Si existe, actualizamos manteniendo el ID local
                    // Solo si no tiene cambios pendientes nuestros
                    if (localEntity.syncStatus == SyncStatus.SYNCED) {
                        val updatedEntity = TaskMapper.dtoToEntity(dto).copy(
                            localId = localEntity.localId, // Mantener ID local
                            syncStatus = SyncStatus.SYNCED
                        )
                        taskDao.insert(updatedEntity) //
                    }
                } else {
                    // Si no existe es nueva del servidor
                    val newEntity = TaskMapper.dtoToEntity(dto).copy(
                        syncStatus = SyncStatus.SYNCED
                    )
                    taskDao.insert(newEntity)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    suspend fun addTask(task: Task) {
        val entity = TaskMapper.domainToEntity(
            task = task,
            remoteId = null,
            syncStatus = SyncStatus.PENDING_CREATE
        )
        taskDao.insert(entity)
        enqueueSync()
    }

    suspend fun updateTask(task: Task) {
        val entity = taskDao.getTaskByLocalId(task.id!!) ?: return

        taskDao.update(
            entity.copy(
                title = task.title,
                description = task.description,
                dueDate = task.dueDate,
                category = task.category,
                isDone = task.isDone,
                syncStatus = SyncStatus.PENDING_UPDATE
            )
        )
        enqueueSync()
    }

    suspend fun deleteTask(taskId: Long) {
        val entity = taskDao.getTaskByLocalId(taskId) ?: return

        taskDao.update(
            entity.copy(syncStatus = SyncStatus.PENDING_DELETE)
        )
        enqueueSync()
    }

    suspend fun markTaskDone(task: Task) {
        updateTask(task.copy(isDone = true))
    }
}