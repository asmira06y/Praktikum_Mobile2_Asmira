package com.example.onlineservice.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineservice.activities.AddJasaActivity
import com.example.onlineservice.activities.EditJasaActivity
import com.example.onlineservice.adapters.JasaAdapter
import com.example.onlineservice.databinding.FragmentServiceBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.SessionHandler
import com.example.onlineservice.models.Jasa
import com.example.onlineservice.models.JasaResponse
import com.example.onlineservice.services.JasaService
import com.example.onlineservice.services.ServiceBuilder
import retrofit2.Call
import retrofit2.Response

class ServiceFragment : Fragment() {
    private var _binding: FragmentServiceBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: SessionHandler
    private lateinit var jasaAdapter: JasaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        session = SessionHandler(requireContext())
        jasaAdapter = JasaAdapter()
        _binding = FragmentServiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding?.rvData?.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(context)
            adapter = jasaAdapter
        }

        jasaAdapter.setOnItemClickCallback(object : JasaAdapter.OnItemClickCallback {
            override fun onItemClicked(data: Jasa) {
                val intent = Intent(context, EditJasaActivity::class.java)
                intent.putExtra(Config.EXTRA_JASA, data)
                startActivity(intent)
            }
        })

        _binding?.fabAddJasa?.setOnClickListener {
            val intent = Intent(context, AddJasaActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        loadService()
    }

    private fun loadService() {
        val jasaService: JasaService = ServiceBuilder.buildService(JasaService::class.java)
        val requestCall: Call<JasaResponse> = jasaService.getJasaUser(session.getUserId())

        showLoading(true)

        requestCall.enqueue(object : retrofit2.Callback<JasaResponse> {
            override fun onFailure(call: Call<JasaResponse>, t: Throwable) {
                if (!isAdded || _binding == null) return
                showLoading(false)
                _binding?.tvEmpty?.visibility =
                    if (jasaAdapter.itemCount == 0) View.VISIBLE else View.GONE
                Toast.makeText(
                    context,
                    "Error terjadi ketika sedang mengambil data jasa: $t",
                    Toast.LENGTH_LONG
                ).show()
            }

            override fun onResponse(
                call: Call<JasaResponse>,
                response: Response<JasaResponse>
            ) {
                if (!isAdded || _binding == null) return
                showLoading(false)
                val servicesResponse = response.body()
                if (response.isSuccessful && servicesResponse != null && !servicesResponse.error) {
                    val daftarJasa: ArrayList<Jasa> = servicesResponse.data
                    jasaAdapter.setData(daftarJasa)
                    _binding?.tvEmpty?.visibility =
                        if (daftarJasa.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    val errMsg = servicesResponse?.message ?: response.message()
                    _binding?.tvEmpty?.visibility =
                        if (jasaAdapter.itemCount == 0) View.VISIBLE else View.GONE
                    Toast.makeText(
                        context,
                        "Gagal menampilkan data jasa: $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })
    }

    private fun showLoading(isLoading: Boolean) {
        _binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}
