package esei.uvigo.taskcontroller.data

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import esei.uvigo.taskcontroller.Category
import esei.uvigo.taskcontroller.Task
import esei.uvigo.taskcontroller.TaskListItem
import esei.uvigo.taskcontroller.TaskRepository
import esei.uvigo.taskcontroller.api.RetrofitClient
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val tasks: LiveData<List<Task>>
    val taskListItems: LiveData<List<TaskListItem>>

    init {
        val database = AppDatabase.getInstance(application)

        repository = TaskRepository(
            context = application,
            taskDao = database.taskDao(),
            taskApi = RetrofitClient.taskApi
        )
        tasks = repository.getTasks()

        taskListItems = tasks.map { list ->
            list
                .sortedWith(compareBy({ it.category }, { it.order }))
                .groupBy { it.category }
                .flatMap { (category, tasks) ->
                    listOf(TaskListItem.Header(category)) +
                            tasks.map { TaskListItem.TaskItem(it) }
                }
        }

        //  refresh al arrancar para traer cambios del servidor
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        repository.refreshFromRemote()
    }

    fun addTask(task: Task) = viewModelScope.launch {
        repository.addTask(task)
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        repository.updateTask(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        task.id?.let { repository.deleteTask(it) }
    }

    fun markTaskDone(task: Task) = viewModelScope.launch {
        repository.markTaskDone(task)
    }
}

//******************IMPLEMENTACION PARA ROOM**********************
/* private val taskDao: TaskDao = AppDatabase.getInstance(application).taskDao()


// LiveData directamente desde Room
val tasks: LiveData<List<Task>> = taskDao.getAllTasks()

val taskListItems: LiveData<List<TaskListItem>> = tasks.map { list ->
    list
        .sortedWith(compareBy({ it.category }, { it.order }))
        .groupBy { it.category }
        .flatMap { (category, tasks) ->
            listOf(TaskListItem.Header(category)) + tasks.map { TaskListItem.TaskItem(it) }
        }
}

fun moveTask(fromPosition: Int, toPosition: Int, items: List<TaskListItem>) {

    val itemFrom = items[fromPosition] as? TaskListItem.TaskItem ?: return
    val itemTo = items[toPosition] as? TaskListItem.TaskItem ?: return

    if (itemFrom.task.category != itemTo.task.category) return

    viewModelScope.launch {

        val category = itemFrom.task.category

        val tasksInCategory = items
            .filterIsInstance<TaskListItem.TaskItem>()
            .filter { it.task.category == category }
            .map { it.task }
            .toMutableList()

        val fromIndex = tasksInCategory.indexOf(itemFrom.task) //revisa si existe la tarea
        if (fromIndex == -1) return@launch //si no existe -> return

        val toIndex = tasksInCategory.indexOf(itemTo.task)
        if (toIndex == -1) return@launch

        val moved = tasksInCategory.removeAt(fromIndex)
        tasksInCategory.add(toIndex, moved)

        tasksInCategory.forEachIndexed { index, task ->
            task.order = index
            taskDao.update(task)
        }


    }

    fun getTaskById(id: Int): LiveData<Task?> {
        return taskDao.getTaskById(id)
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            val maxOrder = taskDao.getMaxOrderInCategory(task.category)
                ?: 0 //si no existe -> 0, si existe alguna tarea en su cat sig id
            task.order = maxOrder + 1

            taskDao.insert(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskDao.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskDao.delete(task)
        }
    }

    fun markTaskDone(task: Task) {
        viewModelScope.launch {
            if (task != null) {
                taskDao.update(task.copy(isDone = true))
            }
        }
    }
*/