package com.example.onlineservice.activities

import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.onlineservice.R
import com.example.onlineservice.databinding.ActivityAddJasaBinding
import com.example.onlineservice.helpers.MediaHelper
import com.example.onlineservice.helpers.SessionHandler
import com.example.onlineservice.helpers.WindowInsetsHelper
import com.example.onlineservice.models.DefaultResponse
import com.example.onlineservice.models.User
import com.example.onlineservice.services.JasaService
import com.example.onlineservice.services.ServiceBuilder
import com.github.dhaval2404.imagepicker.ImagePicker
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import pub.devrel.easypermissions.EasyPermissions
import retrofit2.Call
import retrofit2.Response

class AddJasaActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityAddJasaBinding
    private val pickImage = 100
    private var imageFile: MultipartBody.Part? = null

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val resultCode = it.resultCode
            val data = it.data
            if (resultCode == RESULT_OK && data != null) {
                val imageUri: Uri? = data.data
                if (imageUri != null) {
                    Glide.with(this)
                        .load(imageUri)
                        .into(binding.imgJasa)
                    binding.tvImage.text = imageUri.lastPathSegment ?: "selected_image.jpg"
                    imageFile = MediaHelper.uriToMultipartBodyPart(this, imageUri, "file")
                }
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddJasaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowInsetsHelper.setupToolbarAndInsets(
            this,
            binding.appBar.toolbar,
            binding.appBar.appBarLayout,
            binding.contentContainer,
            R.string.tambah_jasa
        )

        val session = SessionHandler(applicationContext)
        val user: User? = session.getUser()

        binding.btnCari.setOnClickListener {
            val permission = MediaHelper.requiredImagePermission()
            if (EasyPermissions.hasPermissions(this, permission)) {
                openImagePicker()
            } else {
                EasyPermissions.requestPermissions(
                    this,
                    "This application need your permission to access photo gallery.",
                    pickImage,
                    permission
                )
            }
        }

        binding.btnAddJasa.setOnClickListener {
            val namaJasa = binding.etNamaJasa.text.toString().trim()
            val deskripsiSingkat = binding.etDeskripsiSingkat.text.toString().trim()
            val uraianDeskripsi = binding.etUraianDeskripsi.text.toString().trim()
            val rating = binding.tvRating.text.toString().trim()
            val gambar = binding.tvImage.text.toString().trim()

            if (TextUtils.isEmpty(namaJasa)) {
                binding.etNamaJasa.error = "Nama jasa tidak boleh kosong!"
                binding.etNamaJasa.requestFocus()
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(deskripsiSingkat)) {
                binding.etDeskripsiSingkat.error = "Deskripsi singkat tidak boleh kosong!"
                binding.etDeskripsiSingkat.requestFocus()
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(uraianDeskripsi)) {
                binding.etUraianDeskripsi.error = "Uraian deskripsi tidak boleh kosong!"
                binding.etUraianDeskripsi.requestFocus()
                return@setOnClickListener
            }
            if (gambar == "Pilih sebuah gambar!" || imageFile == null) {
                Toast.makeText(
                    applicationContext,
                    "Silahkan pilih satu gambar, klik button Cari disamping!",
                    Toast.LENGTH_SHORT
                ).show()
                binding.btnCari.requestFocus()
                return@setOnClickListener
            }

            val reqIdUser =
                (user?.id ?: 0).toString().toRequestBody("multipart/form-data".toMediaTypeOrNull())
            val reqNamaJasa = namaJasa.toRequestBody("multipart/form-data".toMediaTypeOrNull())
            val reqDeskripsiSingkat =
                deskripsiSingkat.toRequestBody("multipart/form-data".toMediaTypeOrNull())
            val reqUraianDeskripsi =
                uraianDeskripsi.toRequestBody("multipart/form-data".toMediaTypeOrNull())
            val reqRating = rating.toRequestBody("multipart/form-data".toMediaTypeOrNull())
            val reqGambar = gambar.toRequestBody("multipart/form-data".toMediaTypeOrNull())

            val jasaService = ServiceBuilder.buildService(JasaService::class.java)
            val requestCall: Call<DefaultResponse> = jasaService.addJasa(
                imageFile!!,
                reqIdUser,
                reqNamaJasa,
                reqDeskripsiSingkat,
                reqUraianDeskripsi,
                reqRating,
                reqGambar
            )
            showLoading(true)

            requestCall.enqueue(object : retrofit2.Callback<DefaultResponse> {
                override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                    showLoading(false)
                    Toast.makeText(
                        this@AddJasaActivity,
                        "Error terjadi ketika sedang menambahkan jasa: $t",
                        Toast.LENGTH_LONG
                    ).show()
                }

                override fun onResponse(
                    call: Call<DefaultResponse>,
                    response: Response<DefaultResponse>
                ) {
                    showLoading(false)
                    val defaultResponse = response.body()
                    if (response.isSuccessful && defaultResponse != null && !defaultResponse.error) {
                        Toast.makeText(
                            this@AddJasaActivity,
                            defaultResponse.message,
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        val errMsg = defaultResponse?.message ?: response.message()
                        Toast.makeText(
                            this@AddJasaActivity,
                            "Gagal menambahkan jasa: $errMsg",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            })
        }
    }

    private fun openImagePicker() {
        ImagePicker.with(this)
            .compress(1024)
            .maxResultSize(1080, 1080)
            .createIntent { intent ->
                startForProfileImageResult.launch(intent)
            }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        if (requestCode == pickImage) {
            openImagePicker()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        Toast.makeText(
            this,
            "Izin akses galeri ditolak.",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}
