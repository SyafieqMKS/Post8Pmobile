package com.afiq220.prak8

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.afiq220.prak8.databinding.ItemBookBinding
import com.google.firebase.database.FirebaseDatabase

class BookAdapter(
    private val context: Context,
    private val bookList: ArrayList<Book>,
    private val onUpdate: () -> Unit
) : RecyclerView.Adapter<BookAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemBookBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = bookList[position]

        try {
            holder.binding.checkboxDone.setOnCheckedChangeListener(null)

            holder.binding.tvTitle.text = book.title
            holder.binding.tvDescription.text = book.description
            holder.binding.tvDeadline.text = book.deadline
            holder.binding.checkboxDone.isChecked = book.done

            if (book.done) {
                holder.binding.tvTitle.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                holder.binding.tvDescription.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                holder.binding.tvDeadline.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                holder.binding.root.alpha = 0.5f
            } else {
                holder.binding.tvTitle.paintFlags = 0
                holder.binding.tvDescription.paintFlags = 0
                holder.binding.tvDeadline.paintFlags = 0
                holder.binding.root.alpha = 1f
            }

            holder.binding.checkboxDone.setOnCheckedChangeListener { _, isChecked ->
                val currentPosition = holder.bindingAdapterPosition
                if (currentPosition != RecyclerView.NO_POSITION && currentPosition < bookList.size) {
                    val currentBook = bookList[currentPosition]
                    if (currentBook.done != isChecked) {
                        updateBookStatus(currentBook.id, isChecked)
                    }
                }
            }

            holder.binding.btnDelete.setOnClickListener {
                val currentPosition = holder.bindingAdapterPosition
                if (currentPosition != RecyclerView.NO_POSITION && currentPosition < bookList.size) {
                    val currentBook = bookList[currentPosition]
                    deleteBook(currentBook.id)
                }
            }

            holder.binding.btnEdit.setOnClickListener {
                val currentPosition = holder.bindingAdapterPosition
                if (currentPosition != RecyclerView.NO_POSITION && currentPosition < bookList.size) {
                    val currentBook = bookList[currentPosition]
                    editBook(currentBook)
                }
            }

        } catch (e: Exception) {
            Toast.makeText(context, "Error binding data: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int = bookList.size

    private fun updateBookStatus(bookId: String, isDone: Boolean) {
        try {
            if (bookId.isNotEmpty()) {
                FirebaseDatabase.getInstance().getReference("books")
                    .child(bookId)
                    .child("done")
                    .setValue(isDone)
                    .addOnSuccessListener { onUpdate() }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Gagal update: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteBook(bookId: String) {
        try {
            if (bookId.isNotEmpty()) {
                FirebaseDatabase.getInstance().getReference("books")
                    .child(bookId)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Buku dihapus", Toast.LENGTH_SHORT).show()
                        onUpdate()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Gagal menghapus: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun editBook(book: Book) {
        try {
            val dbRef = FirebaseDatabase.getInstance().getReference("books")
            EditBookDialog(context, dbRef, book).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error membuka editor: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}