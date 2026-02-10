package esei.uvigo.taskcontroller.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import esei.uvigo.taskcontroller.R
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import esei.uvigo.taskcontroller.Category
import esei.uvigo.taskcontroller.Task
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import esei.uvigo.taskcontroller.data.TaskViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import esei.uvigo.taskcontroller.databinding.FragmentTaskFormBinding
class TaskFormFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskFormFragmentArgs by navArgs()

    private var isNewTask: Boolean = true
    private var currentTask: Task = createEmptyTask()

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var isEditing = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // carga de tarea
        val taskId = args.taskId
        if (taskId == 0L) {
            // Si es nueva tarea, empezamos directamente en modo edición
            isNewTask = true
            currentTask = createEmptyTask()
            setEditingState(true) // forzar modo edit
        } else {
            // si la tarea existe , se empieza en modo ver
            isNewTask = false
            observeTaskForEdit(taskId)
            setEditingState(false) // modo lectura
        }

        setupToolbar()
        setupCategoryAutoComplete()
        setupDateListener()
        setupCheckBoxListener()
    }


    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    setEditingState(true)
                    true
                }
                R.id.action_save -> {
                    saveTask()
                    true
                }

                R.id.action_delete -> {
                    deleteTask()
                    true
                }
                else -> false
            }
        }
    }


    private fun setEditingState(editing: Boolean) {
        isEditing = editing
        val menu = binding.toolbar.menu

        // Gestión de iconos
        menu.findItem(R.id.action_edit)?.isVisible = !editing
        menu.findItem(R.id.action_delete)?.isVisible = !editing
        menu.findItem(R.id.action_save)?.isVisible = editing


        binding.toolbar.title = when {
            isNewTask -> getString(R.string.title_new_task)     // "Nueva Tarea"
            editing -> getString(R.string.title_edit_task)      // "Editar Tarea"
            else -> getString(R.string.title_task_details)      // "Detalle Tarea"
        }

        // Habilitar/Deshabilitar inputs
        binding.titleInputLayout.isEnabled = editing
        binding.descriptionInputLayout.isEnabled = editing
        binding.categoryInputLayout.isEnabled = editing
        binding.autoCompleteCategory.isEnabled = editing
        binding.dueDateInputLayout.isEnabled = editing
        binding.editTextDueDate.isEnabled = editing
        binding.checkBoxCompleted.isEnabled = editing

        if (editing) {
            binding.editTextTitle.requestFocus()
        }
    }

    private fun deleteTask() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.msg_delete_title))
            .setMessage(getString(R.string.msg_delete_confirm))

            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                viewModel.deleteTask(currentTask)
                dismiss()
            }
            .setNegativeButton(getString(R.string.action_cancel), null)
            .show()
    }
    private fun observeTaskForEdit(taskId: Long) {
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            val task = tasks.firstOrNull { it.id == taskId }

            if (task != null) {
                currentTask = task.copy()
                bindTask()
            } else {
                Toast.makeText(requireContext(), "Tarea no encontrada", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    private fun bindTask() {
        binding.task = currentTask
        binding.lifecycleOwner = viewLifecycleOwner
        binding.executePendingBindings()


        binding.autoCompleteCategory.setText(
            currentTask.category.name,
            false
        )
    }



    private fun createEmptyTask(): Task =
        Task(
            id = 0L,
            title = "",
            description = "",
            dueDate = LocalDate.now(),
            category = Category.PERSONAL,
            isDone = false,
            order = -1
        )



    private fun setupCategoryAutoComplete() {
        val categories = Category.entries.map { it.name }
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categories
        )
        binding.autoCompleteCategory.setAdapter(adapter)

        binding.autoCompleteCategory.setOnItemClickListener { _, _, position, _ ->
            currentTask = currentTask.copy(category = Category.entries[position])
        }
    }

    private fun setupDateListener() {
        // abrir calendarion al clicar
        binding.editTextDueDate.setOnClickListener {
            val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.select_due_date))
                .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->

                val date = java.time.Instant.ofEpochMilli(selection)
                    .atZone(java.time.ZoneId.of("UTC"))
                    .toLocalDate()

                // Actualizamos la tarea y el texto
                currentTask = currentTask.copy(dueDate = date)
                binding.editTextDueDate.setText(date.format(dateFormatter))
            }

            datePicker.show(parentFragmentManager, "datePicker")
        }
    }



    private fun setupCheckBoxListener() {
        binding.checkBoxCompleted.setOnCheckedChangeListener { _, isChecked ->
            currentTask = currentTask.copy(isDone = isChecked)
        }
    }




    private fun saveTask() {
        val currentTitle = binding.editTextTitle.text.toString()
        val currentDescription = binding.editTextDescription.text.toString()

        currentTask = currentTask.copy(
            title = currentTitle,
            description = currentDescription
        )

        //  mensaje de error traducido
        if (currentTask.title.isBlank()) {
            Toast.makeText(requireContext(), getString(R.string.error_title_required), Toast.LENGTH_SHORT).show()
            binding.editTextTitle.requestFocus()
            return
        }

        if (isNewTask) {
            viewModel.addTask(currentTask)
            //  mensaje de exito
            Toast.makeText(requireContext(), getString(R.string.msg_task_created), Toast.LENGTH_SHORT).show()
        } else {
            viewModel.updateTask(currentTask)
            // Mensaje de exito
            Toast.makeText(requireContext(), getString(R.string.msg_task_updated), Toast.LENGTH_SHORT).show()
        }

        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
