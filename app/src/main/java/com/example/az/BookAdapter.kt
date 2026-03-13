package com.example.az
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.az.databinding.ItemBookBinding
import com.example.az.data.Book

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
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount() = books.size

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            binding.apply {
                tvTitle.text = book.title
                tvAuthor.text = book.author
                tvYear.text = book.year.toString()
                tvGenre.text = book.genre

                root.setOnClickListener {
                    onItemClick(book)
                }

                root.setOnLongClickListener {
                    onItemLongClick(book)
                }
            }
        }
    }
}