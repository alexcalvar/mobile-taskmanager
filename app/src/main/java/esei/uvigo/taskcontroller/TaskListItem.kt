package esei.uvigo.taskcontroller

sealed class TaskListItem {

    data class Header(
        val category: Category
    ) : TaskListItem()

    data class TaskItem(
        val task: Task
    ) : TaskListItem()
}