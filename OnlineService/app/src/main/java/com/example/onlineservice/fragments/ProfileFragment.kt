package com.example.onlineservice.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.onlineservice.R
import com.example.onlineservice.activities.EditProfileActivity
import com.example.onlineservice.activities.LoginActivity
import com.example.onlineservice.activities.MainActivity
import com.example.onlineservice.databinding.FragmentProfileBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.MediaHelper
import com.example.onlineservice.helpers.SessionHandler
import com.example.onlineservice.models.DefaultResponse
import com.example.onlineservice.models.LoginResponse
import com.example.onlineservice.models.User
import com.example.onlineservice.services.ServiceBuilder
import com.example.onlineservice.services.UserService
import com.example.onlineservice.viewmodel.ProfileViewModel
import com.github.dhaval2404.imagepicker.ImagePicker
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import pub.devrel.easypermissions.EasyPermissions
import retrofit2.Call
import retrofit2.Response

class ProfileFragment : Fragment(), EasyPermissions.PermissionCallbacks {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: SessionHandler
    private val pickImageRequestCode = 101

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val resultCode = result.resultCode
            val data = result.data
            if (resultCode == Activity.RESULT_OK && data != null) {
                val imageUri: Uri? = data.data
                if (imageUri != null) {
                    uploadProfilePhoto(imageUri)
                }
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(context, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Task Cancelled", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val profileViewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root

        profileViewModel.text.observe(viewLifecycleOwner) {
            // ViewModel retained per module structure
        }

        session = SessionHandler(requireContext())
        loadProfileData()

        binding.btnChangePhoto.setOnClickListener {
            val permission = MediaHelper.requiredImagePermission()
            if (EasyPermissions.hasPermissions(requireContext(), permission)) {
                openImagePicker()
            } else {
                EasyPermissions.requestPermissions(
                    this,
                    "Aplikasi membutuhkan izin akses galeri untuk mengubah foto profil.",
                    pickImageRequestCode,
                    permission
                )
            }
        }

        binding.btnEditProfil.setOnClickListener {
            val intent = Intent(context, EditProfileActivity::class.java)
            startActivity(intent)
        }

        binding.btnHapusUser.setOnClickListener {
            val user = session.getUser() ?: return@setOnClickListener
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Hapus Akun")
            builder.setMessage("Apakah anda yakin menghapus akun? Anda tidak akan bisa lagi login ke akun.")
            builder.setIcon(R.drawable.ic_baseline_delete_forever_black_24)
            builder.setPositiveButton("Ya") { dialog, _ ->
                val userService: UserService = ServiceBuilder.buildService(UserService::class.java)
                val requestCall: Call<DefaultResponse> = userService.deleteUser(user.id)
                showLoading(true)
                requestCall.enqueue(object : retrofit2.Callback<DefaultResponse> {
                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        if (!isAdded || _binding == null) return
                        showLoading(false)
                        Toast.makeText(
                            context,
                            "Error terjadi ketika sedang menghapus user: $t",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    override fun onResponse(
                        call: Call<DefaultResponse>,
                        response: Response<DefaultResponse>
                    ) {
                        if (!isAdded || _binding == null) return
                        showLoading(false)
                        val defaultResponse = response.body()
                        if (response.isSuccessful && defaultResponse != null && !defaultResponse.error) {
                            session.removeUser()
                            Toast.makeText(
                                context,
                                defaultResponse.message,
                                Toast.LENGTH_LONG
                            ).show()
                            val intent = Intent(context, LoginActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        } else {
                            val errMsg = defaultResponse?.message ?: response.message()
                            Toast.makeText(
                                context,
                                "Gagal menghapus user: $errMsg",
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

        return root
    }

    override fun onResume() {
        super.onResume()
        loadProfileData()
    }

    private fun loadProfileData() {
        val user: User? = session.getUser()
        val titikDua = ": "
        if (user != null) {
            val url = if (!user.gambar.isNullOrEmpty()) {
                Config.PROFILE_IMAGE_URL + user.gambar
            } else {
                ""
            }
            Glide.with(requireContext())
                .load(url)
                .apply(
                    RequestOptions()
                        .placeholder(R.drawable.user)
                        .error(R.drawable.user)
                )
                .into(binding.imgLogo)
            binding.tvNama.text = titikDua + user.nama
            binding.tvTanggalLahir.text = titikDua + user.tanggalLahir
            binding.tvJenisKelamin.text = titikDua + user.jenisKelamin
            binding.tvNomorHP.text = titikDua + user.nomorHP
            binding.tvAlamat.text = titikDua + user.alamat
            binding.tvEmail.text = titikDua + user.email
            binding.tvWaktuSesi.text = titikDua + session.getExpiredTime()
        }
    }

    private fun openImagePicker() {
        ImagePicker.with(this)
            .cropSquare()
            .compress(512)
            .maxResultSize(540, 540)
            .createIntent { intent ->
                startForProfileImageResult.launch(intent)
            }
    }

    private fun uploadProfilePhoto(imageUri: Uri) {
        val user = session.getUser() ?: return
        val imagePart = MediaHelper.uriToMultipartBodyPart(requireContext(), imageUri, "file")
        if (imagePart == null) {
            Toast.makeText(context, "Gagal membaca file gambar!", Toast.LENGTH_SHORT).show()
            return
        }

        val reqIdUser = user.id.toString().toRequestBody("multipart/form-data".toMediaTypeOrNull())
        val userService = ServiceBuilder.buildService(UserService::class.java)
        val requestCall = userService.updateProfilePhoto(imagePart, reqIdUser)

        showLoading(true)
        requestCall.enqueue(object : retrofit2.Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                if (!isAdded || _binding == null) return
                showLoading(false)
                Toast.makeText(
                    context,
                    "Error terjadi ketika mengunggah foto profil: $t",
                    Toast.LENGTH_LONG
                ).show()
            }

            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                if (!isAdded || _binding == null) return
                showLoading(false)
                val body = response.body()
                if (response.isSuccessful && body != null && !body.error) {
                    val updatedFile = body.data?.gambar
                    if (!updatedFile.isNullOrEmpty()) {
                        session.updatePhoto(updatedFile)
                        loadProfileData()
                    } else {
                        Glide.with(requireContext())
                            .load(imageUri)
                            .apply(
                                RequestOptions()
                                    .placeholder(R.drawable.user)
                                    .error(R.drawable.user)
                            )
                            .into(binding.imgLogo)
                    }
                    (activity as? MainActivity)?.updateNavHeader()
                    Toast.makeText(context, body.message, Toast.LENGTH_LONG).show()
                } else {
                    val errMsg = body?.message ?: response.message()
                    Toast.makeText(
                        context,
                        "Gagal mengubah foto profil: $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })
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
        if (requestCode == pickImageRequestCode) {
            openImagePicker()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        Toast.makeText(
            context,
            "Izin akses galeri ditolak, tidak dapat memilih foto profil.",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showLoading(isLoading: Boolean) {
        _binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}
