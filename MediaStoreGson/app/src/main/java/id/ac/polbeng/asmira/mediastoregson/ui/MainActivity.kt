package id.ac.polbeng.asmira.mediastoregson.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import id.ac.polbeng.asmira.mediastoregson.R
import id.ac.polbeng.asmira.mediastoregson.data.User
import id.ac.polbeng.asmira.mediastoregson.data.UserRepository
import id.ac.polbeng.asmira.mediastoregson.databinding.ActivityMainBinding
import id.ac.polbeng.asmira.mediastoregson.viewmodel.UserViewModel
import id.ac.polbeng.asmira.mediastoregson.viewmodel.UserViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: UserAdapter

    private val viewModel: UserViewModel by viewModels {
        UserViewModelFactory(UserRepository(applicationContext))
    }

    // user yang sedang diedit (null = mode tambah data baru)
    private var editingUser: User? = null

    // Export: pilih lokasi simpan lewat Storage Access Framework
    private val exportLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri?.let {
                viewModel.exportToUri(it)
                Toast.makeText(this, "Export berhasil", Toast.LENGTH_SHORT).show()
            }
        }

    // Import: pilih file user.json
    private val importLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { showImportDialog(it) }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupButtons()

        viewModel.users.observe(this) { list ->
            adapter.submitList(list)
        }
        viewModel.loadUsers()
    }

    private fun setupRecyclerView() {
        adapter = UserAdapter(
            onEdit = { user -> startEdit(user) },
            onDelete = { user -> confirmDelete(user) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnAdd.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Nama dan Email harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val current = editingUser
            if (current != null) {
                viewModel.addOrUpdate(current.copy(name = name, email = email))
            } else {
                viewModel.addOrUpdate(User(name = name, email = email))
            }
            resetForm()
        }

        binding.btnExport.setOnClickListener {
            exportLauncher.launch("user.json")
        }

        binding.btnImport.setOnClickListener {
            importLauncher.launch(arrayOf("*/*"))
        }
    }

    private fun startEdit(user: User) {
        editingUser = user
        binding.etId.setText(user.id)
        binding.etName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.btnAdd.text = getString(R.string.update)
    }

    private fun resetForm() {
        editingUser = null
        binding.etId.text?.clear()
        binding.etName.text?.clear()
        binding.etEmail.text?.clear()
        binding.btnAdd.text = getString(R.string.add)
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus user dengan id:\n${user.id}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ ->
                viewModel.deleteUser(user)
                if (editingUser?.id == user.id) resetForm()

                Snackbar.make(binding.root, "Data berhasil dihapus", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") { viewModel.undoDelete() }
                    .show()
            }
            .show()
    }

    private fun showImportDialog(uri: Uri) {
        AlertDialog.Builder(this)
            .setTitle("Import Data")
            .setMessage("Pilih metode import:")
            .setNegativeButton("Batal", null)
            .setNeutralButton("Replace") { _, _ ->
                viewModel.importFromUri(uri)
                Toast.makeText(this, "Replace berhasil", Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton("Merge") { _, _ ->
                viewModel.mergeImport(uri)
                Toast.makeText(this, "Merge berhasil", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}