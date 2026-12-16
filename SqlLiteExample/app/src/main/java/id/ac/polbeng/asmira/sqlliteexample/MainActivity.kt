package id.ac.polbeng.asmira.sqlliteexample

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.ac.polbeng.asmira.sqlliteexample.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var studentDBHelper: StudentDBHelper
    private lateinit var studentAdapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentDBHelper = StudentDBHelper(this)

        // Menampilkan daftar mahasiswa
        studentAdapter = StudentAdapter()

        binding.rvStudents.layoutManager =
            LinearLayoutManager(this)

        binding.rvStudents.adapter = studentAdapter

        // Tombol Cari
        binding.btnCari.setOnClickListener {
            val nama = binding.etNama.text.toString()

            if (nama.isEmpty()) {
                Toast.makeText(
                    this,
                    "Silakan masukkan nama terlebih dahulu!",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val students =
                studentDBHelper.searchStudentByName(nama)

            studentAdapter.setData(students)

            binding.tvHasilPencarian.text =
                "Ditemukan ${students.size} mahasiswa"
        }

        // Tombol Tambah
        binding.btnTambah.setOnClickListener {
            startActivity(
                Intent(this, CreateActivity::class.java)
            )
        }

        // Swipe Refresh
        binding.swipeRefresh.setOnRefreshListener {
            loadAllData()
        }
    }

    // Menampilkan seluruh data mahasiswa
    private fun loadAllData() {
        val students = studentDBHelper.readStudents()

        studentAdapter.setData(students)

        binding.tvHasilPencarian.text =
            "Total ${students.size} mahasiswa"

        binding.swipeRefresh.isRefreshing = false
    }

    override fun onResume() {
        super.onResume()
        loadAllData()
    }

    override fun onDestroy() {
        if (::studentDBHelper.isInitialized) {
            studentDBHelper.close()
        }
        super.onDestroy()
    }

    // Adapter RecyclerView
    inner class StudentAdapter :
        RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

        private val studentList =
            ArrayList<StudentModel>()

        inner class StudentViewHolder(
            val textView: TextView
        ) : RecyclerView.ViewHolder(textView)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): StudentViewHolder {

            val textView = TextView(this@MainActivity)

            textView.textSize = 18f
            textView.setPadding(16, 20, 16, 20)

            return StudentViewHolder(textView)
        }

        override fun onBindViewHolder(
            holder: StudentViewHolder,
            position: Int
        ) {
            val student = studentList[position]

            holder.textView.text =
                "${student.nim} - ${student.name} (${student.age} Tahun)"
        }

        override fun getItemCount(): Int {
            return studentList.size
        }

        fun setData(data: ArrayList<StudentModel>) {
            studentList.clear()
            studentList.addAll(data)
            notifyDataSetChanged()
        }
    }
}
