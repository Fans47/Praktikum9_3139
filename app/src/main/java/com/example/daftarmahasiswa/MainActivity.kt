package com.example.daftarmahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var btnSave: Button
    private lateinit var recyclerView: RecyclerView
    private var studentToEdit: Student? = null // Menyimpan data student yang akan diedit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi View
        etNama = findViewById(R.id.etNama)
        etNim = findViewById(R.id.etNim)
        btnSave = findViewById(R.id.btnSave)
        recyclerView = findViewById(R.id.recyclerView)

        // 1. Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // 2. Setup RecyclerView & Adapter
        studentAdapter = StudentAdapter(mutableListOf(),
            onDeleteClick = { student ->
                // Logika hapus data saat ikon sampah diklik
                lifecycleScope.launch {
                    db.studentDao().deleteStudent(student)
                    loadData()
                }
            },
            onEditClick = { student ->
                // Logika saat item di-klik untuk diedit
                studentToEdit = student
                etNama.setText(student.nama)
                etNim.setText(student.nim)
                btnSave.text = "Update" // Ubah teks tombol menjadi "Update"
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = studentAdapter

        // 3. Load Data Awal
        loadData()

        // 4. Aksi Tombol Simpan
        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            if (nama.isNotEmpty() && nim.isNotEmpty()) {
                if (studentToEdit == null) {
                    // Mode Simpan Baru
                    val newStudent = Student(nama = nama, nim = nim)
                    lifecycleScope.launch {
                        db.studentDao().insertStudent(newStudent)
                        loadData()
                        clearForm()
                    }
                } else {
                    // Mode Update
                    val updatedStudent = studentToEdit!!.copy(nama = nama, nim = nim)
                    lifecycleScope.launch {
                        db.studentDao().updateStudent(updatedStudent)
                        loadData()
                        clearForm()
                    }
                }
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students) 
        }
    }

    private fun clearForm() {
        etNama.text.clear()
        etNim.text.clear()
        btnSave.text = "Simpan"
        studentToEdit = null
    }
}
