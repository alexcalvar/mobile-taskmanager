package esei.uvigo.taskcontroller.Fragment

import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import esei.uvigo.taskcontroller.R
import esei.uvigo.taskcontroller.TaskAdapter
import esei.uvigo.taskcontroller.TaskListItem
import esei.uvigo.taskcontroller.data.TaskViewModel
import esei.uvigo.taskcontroller.databinding.FragmentTaskListBinding

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private lateinit var taskAdapter: TaskAdapter

    // viewmodel compartido
    private val viewModel: TaskViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //  configuración del adapter , clic en un elemento para editar
        taskAdapter = TaskAdapter { clickedTask ->
            val action = TaskListFragmentDirections
                .actionTaskListFragmentToTaskFormFragment(taskId = clickedTask.id)
            findNavController().navigate(action)
        }

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = taskAdapter

        //  configuración del swipe
        setupItemTouchHelper()

        //  observamos los datos del viewmodel
        viewModel.taskListItems.observe(viewLifecycleOwner) { items ->
            taskAdapter.submitList(items)
        }

        //  configuración del botón flotante  para crear tarea
        binding.fabAddTask.setOnClickListener {
            val action = TaskListFragmentDirections
                .actionTaskListFragmentToTaskFormFragment(taskId = 0L)
            findNavController().navigate(action)
        }
    }

    // --- GESTIÓN DEL SWIPE  ---
    private fun setupItemTouchHelper() {
        val helper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val pos = viewHolder.bindingAdapterPosition
                val item = taskAdapter.currentList.getOrNull(pos)

                // Solo permitimos deslizar si es una tarea real
                return if (item is TaskListItem.TaskItem) {
                    makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
                } else {
                    0
                }
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                val item = taskAdapter.currentList.getOrNull(pos)

                if (item !is TaskListItem.TaskItem) {
                    taskAdapter.notifyItemChanged(pos) // Restaurar si hubo error
                    return
                }

                val task = item.task

                when (direction) {
                    ItemTouchHelper.LEFT -> viewModel.deleteTask(task)    // Izquierda: Borrar
                    ItemTouchHelper.RIGHT -> viewModel.markTaskDone(task) // Derecha: Completar
                }
            }

            // Dibujado del fondo  al deslizar
            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val deleteIcon = ContextCompat.getDrawable(recyclerView.context, R.drawable.ic_delete)!!
                val completedIcon = ContextCompat.getDrawable(recyclerView.context, R.drawable.ic_completed)!!

                val backgroundDelete = ColorDrawable(ContextCompat.getColor(recyclerView.context, R.color.color_task_delete))
                val backgroundCompleted = ColorDrawable(ContextCompat.getColor(recyclerView.context, R.color.color_task_completed))

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    val v = viewHolder.itemView

                    if (dX > 0f) { // Deslizar derecha (Completar)
                        backgroundCompleted.setBounds(v.left, v.top, v.left + dX.toInt(), v.bottom)
                        backgroundCompleted.draw(c)

                        val margin = (v.height - completedIcon.intrinsicHeight) / 2
                        completedIcon.setBounds(
                            v.left + margin,
                            v.top + margin,
                            v.left + margin + completedIcon.intrinsicWidth,
                            v.top + margin + completedIcon.intrinsicHeight
                        )
                        completedIcon.draw(c)

                    } else if (dX < 0f) { // Deslizar izquierda (Borrar)
                        backgroundDelete.setBounds(v.right + dX.toInt(), v.top, v.right, v.bottom)
                        backgroundDelete.draw(c)

                        val margin = (v.height - deleteIcon.intrinsicHeight) / 2
                        deleteIcon.setBounds(
                            v.right - margin - deleteIcon.intrinsicWidth,
                            v.top + margin,
                            v.right - margin,
                            v.top + margin + deleteIcon.intrinsicHeight
                        )
                        deleteIcon.draw(c)
                    }

                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                }
            }
        })

        helper.attachToRecyclerView(binding.recyclerViewTasks)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}