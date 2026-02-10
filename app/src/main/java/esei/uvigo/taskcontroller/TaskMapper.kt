package esei.uvigo.taskcontroller

import esei.uvigo.taskcontroller.data.TaskEntity

object TaskMapper {


    fun entityToDomain(entity: TaskEntity): Task =
        Task(
            id = entity.localId,
            title = entity.title,
            description = entity.description,
            dueDate = entity.dueDate,
            category = entity.category,
            isDone = entity.isDone,
            order = entity.order
        )


    fun domainToEntity(
        task: Task,
        remoteId: String?,
        syncStatus: SyncStatus
    ): TaskEntity =
        TaskEntity(
            localId = task.id ?: 0,
            remoteId = remoteId,
            title = task.title,
            description = task.description,
            dueDate = task.dueDate,
            category = task.category,
            isDone = task.isDone,
            order = task.order,
            syncStatus = syncStatus
        )


    fun dtoToEntity(dto: TaskDto): TaskEntity =
        TaskEntity(
            localId = 0,
            remoteId = dto._id,
            title = dto.title,
            description = dto.description,
            dueDate = dto.dueDate,
            category = dto.category,
            isDone = dto.isDone,
            order = dto.order,
            syncStatus = SyncStatus.SYNCED
        )


    fun entityToDto(entity: TaskEntity): TaskDto =
        TaskDto(
            _id = entity.remoteId,
            title = entity.title,
            description = entity.description,
            dueDate = entity.dueDate,
            category = entity.category,
            isDone = entity.isDone,
            order = entity.order
        )
}

