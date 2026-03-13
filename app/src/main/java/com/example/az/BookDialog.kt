package com.example.az

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.example.az.databinding.DialogBookBinding
import com.example.az.data.Book

class BookDialog(
    private val book: Book? = null,
    private val onSave: (Book) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogBookBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        book?.let {
            binding.etTitle.setText(it.title)
            binding.etAuthor.setText(it.author)
            binding.etYear.setText(it.year.toString())
            binding.etGenre.setText(it.genre)
        }
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            if (validateInputs()) {
                val newBook = Book(
                    id = book?.id ?: 0,
                    title = binding.etTitle.text.toString(),
                    author = binding.etAuthor.text.toString(),
                    year = binding.etYear.text.toString().toInt(),
                    genre = binding.etGenre.text.toString()
                )
                onSave(newBook)
                dismiss()
            }
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun validateInputs(): Boolean {
        val title = binding.etTitle.text.toString()
        val author = binding.etAuthor.text.toString()
        val yearStr = binding.etYear.text.toString()
        val genre = binding.etGenre.text.toString()

        when {
            title.isBlank() -> {
                showError("Введите название книги")
                return false
            }
            author.isBlank() -> {
                showError("Введите автора")
                return false
            }
            yearStr.isBlank() -> {
                showError("Введите год издания")
                return false
            }
            genre.isBlank() -> {
                showError("Введите жанр")
                return false
            }
        }

        val year = try {
            yearStr.toInt()
        } catch (e: NumberFormatException) {
            showError("Год должен быть числом")
            return false
        }

        if (year < 1000 || year > 2026) {
            showError("Год должен быть от 1000 до 2026")
            return false
        }

        return true
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}