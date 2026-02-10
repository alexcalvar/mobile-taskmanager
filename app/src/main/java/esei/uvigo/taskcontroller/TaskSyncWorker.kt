package esei.uvigo.taskcontroller

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import esei.uvigo.taskcontroller.api.RetrofitClient
import esei.uvigo.taskcontroller.data.AppDatabase

class TaskSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val dao = db.taskDao()


        val api = RetrofitClient.taskApi


        var allSuccess = true

        try {

            val pendingTasks = dao.getPendingTasks()

            if (pendingTasks.isEmpty()) {
                return Result.success()
            }

            pendingTasks.forEach { task ->
                try {
                    when (task.syncStatus) {
                        SyncStatus.PENDING_CREATE -> {
                            val dto = TaskMapper.entityToDto(task)

                            val created = api.addTask(dto)

                            dao.update(
                                task.copy(
                                    remoteId = created._id,
                                    syncStatus = SyncStatus.SYNCED
                                )
                            )
                        }

                        SyncStatus.PENDING_UPDATE -> {
                            task.remoteId?.let { remoteId ->
                                val dto = TaskMapper.entityToDto(task)
                                api.updateTask(remoteId, dto)
                                dao.update(task.copy(syncStatus = SyncStatus.SYNCED))
                            }
                        }

                        SyncStatus.PENDING_DELETE -> {
                            task.remoteId?.let { remoteId ->
                                api.deleteTask(remoteId)
                                dao.delete(task)
                            }
                        }

                        else -> Unit
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    allSuccess = false
                }
            }

            return if (allSuccess) Result.success() else Result.retry()

        } catch (e: Exception) {
            e.printStackTrace()
            return Result.failure()
        }
    }
}