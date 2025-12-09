package com.afiq220.prak8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.afiq220.prak8.databinding.UploadDialogBinding
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.*

class EditBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book
) {

    fun show() {

        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        binding.tvDialogTitle.text = "Edit Buku"

        // Isi field dengan data yang sudah ada
        binding.etTaskTitle.setText(book.title)
        binding.etDescription.setText(book.description)
        binding.etDeadline.setText(book.deadline)

        binding.etDeadline.setOnClickListener {
            val c = Calendar.getInstance()

            // Parse tanggal yang sudah ada jika ada
            val currentDate = if (book.deadline.isNotEmpty()) {
                try {
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    format.parse(book.deadline)
                } catch (e: Exception) {
                    Calendar.getInstance().time
                }
            } else {
                Calendar.getInstance().time
            }

            val cal = Calendar.getInstance()
            cal.time = currentDate
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH)
            val d = cal.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val selectedCal = Calendar.getInstance()
                    selectedCal.set(year, month, day)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.etDeadline.setText(format.format(selectedCal.time))
                },
                y, m, d
            ).show()
        }

        val dialog = AlertDialog.Builder(context)
            .setView(binding.root)
            .setCancelable(false)
            .create()

        binding.btnSave.setOnClickListener {

            val title = binding.etTaskTitle.text.toString().trim()
            val desc = binding.etDescription.text.toString().trim()
            val deadline = binding.etDeadline.text.toString().trim()

            if (title.isEmpty()) {
                binding.etTaskTitle.error = "Judul wajib diisi!"
                return@setOnClickListener
            }

            // Update data buku yang sudah ada
            val updatedBook = Book(
                id = book.id,
                title = title,
                deadline = deadline,
                description = desc,
                done = book.done // Pertahankan status done
            )

            booksRef.child(book.id).setValue(updatedBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Buku berhasil diupdate!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Gagal update buku!", Toast.LENGTH_SHORT).show()
                }
        }

        binding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}