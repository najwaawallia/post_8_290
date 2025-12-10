package com.najwa.post_8_290

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.najwa.post_8_290.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var adapter: BookAdapter
    private val keys = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase Reference
        booksRef = FirebaseDatabase.getInstance().getReference("books")

        // Adapter
        adapter = BookAdapter(
            mutableListOf(),

            onDelete = { book, pos ->
                val key = keys.getOrNull(pos)
                if (key != null) {
                    booksRef.child(key).removeValue().addOnSuccessListener {
                        Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
            },

            onEdit = { book, pos ->
                val key = keys.getOrNull(pos)
                AddBookDialog(this, booksRef)
                    .show(existing = book, nodeKey = key)
            },

            onToggleDone = { book, pos, isDone ->
                val key = keys.getOrNull(pos)
                if (key != null) {
                    booksRef.child(key)
                        .child("done")
                        .setValue(isDone)
                }
            }
        )

        // RecyclerView
        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        // FAB add
        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef).show()
        }

        // Ambil data Firebase
        fetchData()
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val list = mutableListOf<Book>()
                val tempKeys = mutableListOf<String>()

                for (child in snapshot.children) {
                    val b = child.getValue(Book::class.java)
                    if (b != null) {
                        list.add(b)
                        tempKeys.add(child.key ?: "")
                    }
                }

                val sortedList = list.sortedBy { it.done }

                val sortedKeys = sortedList.map { item ->
                    val index = list.indexOf(item)
                    tempKeys[index]
                }

                keys.clear()
                keys.addAll(sortedKeys)

                adapter.updateList(sortedList)

                binding.emptyState.visibility =
                    if (sortedList.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

}
