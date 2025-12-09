package com.afiq220.prak8

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.afiq220.prak8.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BookAdapter
    private val bookList = ArrayList<Book>() // Diubah dari taskList menjadi bookList
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Diubah dari "tasks" menjadi "books"
        dbRef = FirebaseDatabase.getInstance().getReference("books")

        adapter = BookAdapter(this, bookList) {
            loadData()
        }

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        loadData()

        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, dbRef).show()
        }
    }

    private fun loadData() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                bookList.clear()

                for (data in snapshot.children) {
                    try {
                        val book = data.getValue(Book::class.java)
                        if (book != null) {
                            // Pastikan ID tidak kosong
                            if (book.id.isEmpty()) {
                                book.id = data.key ?: ""
                            }
                            bookList.add(book)
                        }
                    } catch (e: Exception) {
                        // Skip data yang corrupt
                        Log.e("FirebaseError", "Data corrupt: ${data.key} - ${e.message}")

                        // Opsional: Hapus data corrupt secara otomatis
                        data.ref.removeValue()
                    }
                }

                bookList.sortWith(compareBy<Book> { it.done })

                adapter.notifyDataSetChanged()
                checkEmptyState()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun checkEmptyState() {
        if (bookList.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvBooks.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvBooks.visibility = View.VISIBLE
        }
    }
}