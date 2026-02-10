package esei.uvigo.taskcontroller.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import esei.uvigo.taskcontroller.Task
import esei.uvigo.taskcontroller.converters.CategoryConverter
import esei.uvigo.taskcontroller.converters.LocalDateConverter
import java.time.LocalDate
import esei.uvigo.taskcontroller.Category

@Database(
    entities = [TaskEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(LocalDateConverter::class, CategoryConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "task_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }



        }
}



