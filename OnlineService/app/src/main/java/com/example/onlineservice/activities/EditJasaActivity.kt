package com.example.onlineservice.activities

import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.onlineservice.R
import com.example.onlineservice.databinding.ActivityEditJasaBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.Config.Companion.EXTRA_JASA
import com.example.onlineservice.helpers.MediaHelper
import com.example.onlineservice.helpers.WindowInsetsHelper
import com.example.onlineservice.helpers.getSerializableCompat
import com.example.onlineservice.models.DefaultResponse
import com.example.onlineservice.models.Jasa
import com.example.onlineservice.services.JasaService
import com.example.onlineservice.services.ServiceBuilder
import com.github.dhaval2404.imagepicker.ImagePicker
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import pub.devrel.easypermissions.EasyPermissions
import retrofit2.Call
import retrofit2.Response

class EditJasaActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityEditJasaBinding
    private val pickImage = 100
    private var imageUri: Uri? = null
    private var imageFile: MultipartBody.Part? = null

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val resultCode = it.resultCode
            val data = it.data
            if (resultCode == RESULT_OK && data != null) {
                imageUri = data.data
                val uri = imageUri
                if (uri != null) {
                    Glide.with(this)
                        .load(uri)
                        .into(binding.imgJasa)
                    binding.tvImage.text = uri.lastPathSegment ?: "selected_image.jpg"
                    imageFile = MediaHelper.uriToMultipartBodyPart(this, uri, "file")
                }
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditJasaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowInsetsHelper.setupToolbarAndInsets(
            this,
            binding.appBar.toolbar,
            binding.appBar.appBarLayout,
            binding.contentContainer,
            R.string.ubah_jasa
        )

        val receiveJasa = intent.getSerializableCompat<Jasa>(EXTRA_JASA)

        if (receiveJasa != null) {
            binding.etNamaJasa.setText(receiveJasa.namaJasa)
            binding.etDeskripsiSingkat.setText(receiveJasa.deskripsiSingkat)
            binding.etUraianDeskripsi.setText(receiveJasa.uraianDeskripsi)
            binding.tvRating.text = receiveJasa.rating.toString()
            binding.tvImage.text = receiveJasa.gambar
            Glide.with(this)
                .load(Config.IMAGE_URL + receiveJasa.gambar)
                .placeholder(R.drawable.ic_baseline_broken_image_24)
                .error(R.drawable.ic_baseline_broken_image_24)
                .into(binding.imgJasa)
        }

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

        binding.btnEditJasa.setOnClickListener {
            val idJasa = receiveJasa?.idJasa ?: return@setOnClickListener
            val namaJasa = binding.etNamaJasa.text.toString().trim()
            val deskripsiSingkat = binding.etDeskripsiSingkat.text.toString().trim()
            val uraianDeskripsi = binding.etUraianDeskripsi.text.toString().trim()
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

            val isUpdateImage = gambar != receiveJasa.gambar && imageFile != null
            val jasaService: JasaService = ServiceBuilder.buildService(JasaService::class.java)
            showLoading(true)

            if (isUpdateImage) {
                val reqIdJasa =
                    idJasa.toString().toRequestBody("multipart/form-data".toMediaTypeOrNull())
                val reqNamaJasa = namaJasa.toRequestBody("multipart/form-data".toMediaTypeOrNull())
                val reqDeskripsiSingkat =
                    deskripsiSingkat.toRequestBody("multipart/form-data".toMediaTypeOrNull())
                val reqUraianDeskripsi =
                    uraianDeskripsi.toRequestBody("multipart/form-data".toMediaTypeOrNull())
                val reqGambar = gambar.toRequestBody("multipart/form-data".toMediaTypeOrNull())

                val requestCall: Call<DefaultResponse> = jasaService.editJasaReplaceImage(
                    imageFile!!,
                    reqIdJasa,
                    reqNamaJasa,
                    reqDeskripsiSingkat,
                    reqUraianDeskripsi,
                    reqGambar
                )

                requestCall.enqueue(object : retrofit2.Callback<DefaultResponse> {
                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        showLoading(false)
                        Toast.makeText(
                            this@EditJasaActivity,
                            "Error terjadi ketika sedang mengedit data jasa: $t",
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
                                this@EditJasaActivity,
                                defaultResponse.message,
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        } else {
                            val errMsg = defaultResponse?.message ?: response.message()
                            Toast.makeText(
                                this@EditJasaActivity,
                                "Gagal mengedit data jasa: $errMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                })
            } else {
                val requestCall: Call<DefaultResponse> = jasaService.editJasa(
                    idJasa,
                    namaJasa,
                    deskripsiSingkat,
                    uraianDeskripsi
                )

                requestCall.enqueue(object : retrofit2.Callback<DefaultResponse> {
                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        showLoading(false)
                        Toast.makeText(
                            this@EditJasaActivity,
                            "Error terjadi ketika sedang mengubah data jasa: $t",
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
                                this@EditJasaActivity,
                                defaultResponse.message,
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        } else {
                            val errMsg = defaultResponse?.message ?: response.message()
                            Toast.makeText(
                                this@EditJasaActivity,
                                "Gagal mengubah data jasa: $errMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                })
            }
        }

        binding.btnHapusJasa.setOnClickListener {
            val jasaId = receiveJasa?.idJasa ?: return@setOnClickListener
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Hapus Jasa")
            builder.setMessage("Apakah anda yakin menghapus jasa?\n${receiveJasa.namaJasa}")
            builder.setIcon(R.drawable.ic_baseline_delete_forever_black_24)
            builder.setPositiveButton("Ya") { dialog, _ ->
                val jasaService: JasaService =
                    ServiceBuilder.buildService(JasaService::class.java)
                val requestCall: Call<DefaultResponse> = jasaService.deleteJasa(jasaId)
                showLoading(true)
                requestCall.enqueue(object : retrofit2.Callback<DefaultResponse> {
                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        showLoading(false)
                        Toast.makeText(
                            this@EditJasaActivity,
                            "Error terjadi ketika sedang menghapus jasa: $t",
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
                                this@EditJasaActivity,
                                defaultResponse.message,
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        } else {
                            val errMsg = defaultResponse?.message ?: response.message()
                            Toast.makeText(
                                this@EditJasaActivity,
                                "Gagal menghapus jasa: $errMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                })
                dialog.dismiss()
            }

            builder.setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            val alertDialog: AlertDialog = builder.create()
            alertDialog.show()
        }
    }

    private fun openImagePicker() {
        ImagePicker.with(this)
            .compress(512)
            .maxResultSize(540, 540)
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
