package esei.uvigo.taskcontroller

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import esei.uvigo.taskcontroller.TaskListItem
import esei.uvigo.taskcontroller.databinding.ItemHeaderBinding
import esei.uvigo.taskcontroller.databinding.ItemTaskBinding

private const val VIEW_TYPE_HEADER = 0
private const val VIEW_TYPE_TASK = 1
class TaskAdapter(private val onItemClicked: (Task) -> Unit
) : ListAdapter<TaskListItem, RecyclerView.ViewHolder>(TaskListDiffCallback) {

    class HeaderViewHolder(private val binding: ItemHeaderBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(header: TaskListItem.Header) {
            binding.header = header
            binding.executePendingBindings()
        }
    }
    class TaskViewHolder(private val binding: ItemTaskBinding, private val onItemClicked: (Task) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(taskItem: TaskListItem.TaskItem) {
            binding.task = taskItem.task
            binding.executePendingBindings()

            itemView.setOnClickListener {
                onItemClicked(taskItem.task)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TaskListItem.Header -> VIEW_TYPE_HEADER
            is TaskListItem.TaskItem -> VIEW_TYPE_TASK
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemHeaderBinding.inflate(layoutInflater, parent, false)
                HeaderViewHolder(binding)
            }
            else -> {
                val binding = ItemTaskBinding.inflate(layoutInflater, parent, false)
                TaskViewHolder(binding, onItemClicked)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TaskListItem.Header -> {
                (holder as HeaderViewHolder).bind(item)
            }
            is TaskListItem.TaskItem -> {
                (holder as TaskViewHolder).bind(item)
            }
        }
    }

    object TaskListDiffCallback : DiffUtil.ItemCallback<TaskListItem>() {

        override fun areItemsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
            return when {
                oldItem is TaskListItem.Header && newItem is TaskListItem.Header ->
                    oldItem.category == newItem.category

                oldItem is TaskListItem.TaskItem && newItem is TaskListItem.TaskItem ->
                    oldItem.task.id == newItem.task.id

                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
            return oldItem == newItem
        }
    }

}