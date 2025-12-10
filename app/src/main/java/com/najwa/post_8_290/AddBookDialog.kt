package com.najwa.post_8_290

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.najwa.post_8_290.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val onSaved: (() -> Unit)? = null
) {

    fun show(existing: Book? = null, nodeKey: String? = null) {

        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        existing?.let {
            binding.editTextTitleBook.setText(it.title)
            binding.editDeskBook.setText(it.description)
            binding.editTextRelease.setText(it.release)
        }

        binding.editTextRelease.setOnClickListener {
            val cal = Calendar.getInstance()
            val dp = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val picked = Calendar.getInstance()
                    picked.set(y, m, d)
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.editTextRelease.setText(fmt.format(picked.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dp.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle(if (existing == null) "Tambah Tugas Baru" else "Edit Tugas")
            .setView(binding.root)
            .setPositiveButton("Simpan") { _, _ ->

                val title = binding.editTextTitleBook.text.toString().trim()
                val desc = binding.editDeskBook.text.toString().trim()
                val release = binding.editTextRelease.text.toString().trim()

                if (title.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Dimohon isi semua data!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (nodeKey == null) {
                    // CREATE BARU
                    val newNode = booksRef.push()
                    val newBook = Book(
                        title = title,
                        description = desc,
                        release = release,
                        done = false
                    )

                    newNode.setValue(newBook)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
                            onSaved?.invoke()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                        }

                } else {
                    // UPDATE DATA EXISTING (done tetap dipertahankan)
                    val updatedBook = existing?.copy(
                        title = title,
                        description = desc,
                        release = release
                    )

                    booksRef.child(nodeKey).setValue(updatedBook)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
                            onSaved?.invoke()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
