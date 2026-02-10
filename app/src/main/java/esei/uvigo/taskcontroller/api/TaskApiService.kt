package esei.uvigo.taskcontroller.api

import esei.uvigo.taskcontroller.Task
import esei.uvigo.taskcontroller.TaskDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//  Define API Interface
interface TaskApiService {

    // TODO 04.01. We define each API endpoint as a suspend function for a non-blocking code
    // TODO 04.02. We annotate the function indicating the type of request and the endpoint URL
    @GET("tasks")
    suspend fun getAll(): List<TaskDto>

    @GET("tasks/{id}")
    suspend fun getTask(@Path("id") id: String): TaskDto

    @POST("tasks")
    suspend fun addTask(@Body task: TaskDto) : TaskDto

    @PUT("tasks/{id}")
    suspend fun updateTask(@Path("id") id : String, @Body task: TaskDto)

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String)

}