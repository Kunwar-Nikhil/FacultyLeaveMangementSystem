package com.facultyms.mobile.ui.apply

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.FragmentApplyLeaveBinding
import com.facultyms.mobile.ui.common.AppViewModelFactory
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

class ApplyLeaveFragment : Fragment() {
    private var _binding: FragmentApplyLeaveBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ApplyLeaveViewModel by viewModels {
        AppViewModelFactory(requireContext().appContainer().repository)
    }

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private lateinit var spinnerAdapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentApplyLeaveBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf<String>(),
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spLeaveType.adapter = spinnerAdapter
        binding.spLeaveType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.onTypeSelected(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        setupDatePickers()

        binding.btnSubmit.setOnClickListener {
            viewModel.submit(
                fromDate = binding.etFromDate.text?.toString()?.trim().orEmpty(),
                toDate = binding.etToDate.text?.toString()?.trim().orEmpty(),
                reason = binding.etReason.text?.toString().orEmpty(),
                attachment = binding.etAttachment.text?.toString(),
            )
        }

        observeState()
        viewModel.loadInitial()
    }

    private fun setupDatePickers() {
        binding.etFromDate.setOnClickListener {
            showDatePicker(
                currentValue = binding.etFromDate.text?.toString(),
                minDate = null,
            ) { selectedDate ->
                binding.etFromDate.setText(selectedDate.format(dateFormatter))

                val currentToDate = binding.etToDate.text?.toString()?.trim().orEmpty()
                val parsedToDate = parseDate(currentToDate)
                if (parsedToDate != null && parsedToDate.isBefore(selectedDate)) {
                    binding.etToDate.text?.clear()
                }
            }
        }

        binding.etToDate.setOnClickListener {
            val fromDate = parseDate(binding.etFromDate.text?.toString())
            showDatePicker(
                currentValue = binding.etToDate.text?.toString(),
                minDate = fromDate,
            ) { selectedDate ->
                if (fromDate != null && selectedDate.isBefore(fromDate)) {
                    Toast.makeText(
                        requireContext(),
                        "To date cannot be before from date",
                        Toast.LENGTH_SHORT,
                    ).show()
                    return@showDatePicker
                }
                binding.etToDate.setText(selectedDate.format(dateFormatter))
            }
        }
    }

    private fun showDatePicker(
        currentValue: String?,
        minDate: LocalDate?,
        onDateSelected: (LocalDate) -> Unit,
    ) {
        val initialDate = parseDate(currentValue) ?: minDate ?: LocalDate.now()
        val dialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth,
        )

        minDate?.let {
            val millis = it
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            dialog.datePicker.minDate = millis
        }
        dialog.show()
    }

    private fun parseDate(value: String?): LocalDate? {
        val text = value?.trim().orEmpty()
        if (text.isBlank()) return null
        return runCatching { LocalDate.parse(text, dateFormatter) }.getOrNull()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.visibility =
                        if (state.loading || state.submitting) View.VISIBLE else View.GONE
                    binding.btnSubmit.isEnabled = !state.submitting && state.leaveTypes.isNotEmpty()
                    binding.spLeaveType.isEnabled = state.leaveTypes.isNotEmpty()
                    binding.tvRemaining.text = state.remainingInfo

                    val names = if (state.leaveTypes.isEmpty()) {
                        listOf(getString(R.string.no_leave_types_available))
                    } else {
                        state.leaveTypes.map { "${it.name} (max ${it.maxDays})" }
                    }
                    spinnerAdapter.clear()
                    spinnerAdapter.addAll(names)
                    spinnerAdapter.notifyDataSetChanged()

                    state.successMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        binding.etFromDate.text?.clear()
                        binding.etToDate.text?.clear()
                        binding.etReason.text?.clear()
                        binding.etAttachment.text?.clear()
                        viewModel.clearMessage()
                    }

                    state.error?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.clearMessage()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
