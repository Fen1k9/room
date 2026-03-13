package com.example.az

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.button.MaterialButton
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var viewModel: BookViewModel
    private lateinit var adapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupViewModel()
        setupObservers()
        setupListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            onItemClick = { book ->
                showBookDialog(book)
            },
            onItemLongClick = { book ->
                showDeleteConfirmationDialog(book)
                true
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupViewModel() {
        val database = BookDatabase.getDatabase(this)
        val repository = BookRepository(database.bookDao())
        val factory = BookViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[BookViewModel::class.java]
    }

    private fun setupObservers() {
        viewModel.allBooks.observe(this) { books ->
            adapter.submitList(books)
        }
    }

    private fun setupListeners() {
        fabAdd.setOnClickListener {
            showBookDialog(null)
        }
    }

    private fun showBookDialog(book: Book?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_book, null)

        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTitle)
        val etAuthor = dialogView.findViewById<TextInputEditText>(R.id.etAuthor)
        val etYear = dialogView.findViewById<TextInputEditText>(R.id.etYear)
        val etGenre = dialogView.findViewById<TextInputEditText>(R.id.etGenre)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSave)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

        book?.let {
            etTitle.setText(it.title)
            etAuthor.setText(it.author)
            etYear.setText(it.year.toString())
            etGenre.setText(it.genre)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (book == null) "Добавить книгу" else "Редактировать книгу")
            .setView(dialogView)
            .show()

        btnSave.setOnClickListener {
            if (validateInputs(etTitle, etAuthor, etYear, etGenre)) {
                val newBook = Book(
                    id = book?.id ?: 0,
                    title = etTitle.text.toString(),
                    author = etAuthor.text.toString(),
                    year = etYear.text.toString().toInt(),
                    genre = etGenre.text.toString()
                )

                if (book == null) {
                    viewModel.addBook(newBook)
                    Toast.makeText(this, "Книга добавлена", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.updateBook(newBook)
                    Toast.makeText(this, "Книга обновлена", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun validateInputs(
        etTitle: TextInputEditText,
        etAuthor: TextInputEditText,
        etYear: TextInputEditText,
        etGenre: TextInputEditText
    ): Boolean {
        val title = etTitle.text.toString()
        val author = etAuthor.text.toString()
        val yearStr = etYear.text.toString()
        val genre = etGenre.text.toString()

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
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showDeleteConfirmationDialog(book: Book) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Удаление книги")
            .setMessage("Вы уверены, что хотите удалить книгу \"${book.title}\"?")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.deleteBook(book)
                Toast.makeText(this, "Книга удалена", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}

// Адаптер для RecyclerView
class BookAdapter(
    private val onItemClick: (Book) -> Unit,
    private val onItemLongClick: (Book) -> Boolean
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    private var books = emptyList<Book>()

    fun submitList(newList: List<Book>) {
        books = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount() = books.size

    inner class BookViewHolder(itemView: android.view.View) :
        RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvAuthor: TextView = itemView.findViewById(R.id.tvAuthor)
        private val tvYear: TextView = itemView.findViewById(R.id.tvYear)
        private val tvGenre: TextView = itemView.findViewById(R.id.tvGenre)

        fun bind(book: Book) {
            tvTitle.text = book.title
            tvAuthor.text = book.author
            tvYear.text = book.year.toString()
            tvGenre.text = book.genre

            itemView.setOnClickListener {
                onItemClick(book)
            }

            itemView.setOnLongClickListener {
                onItemLongClick(book)
            }
        }
    }
}