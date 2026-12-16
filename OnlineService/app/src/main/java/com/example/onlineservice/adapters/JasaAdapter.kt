package com.example.onlineservice.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.onlineservice.R
import com.example.onlineservice.databinding.JasaListBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.models.Jasa

class JasaAdapter : RecyclerView.Adapter<JasaAdapter.ServiceHolder>() {

    private var onItemClickCallback: OnItemClickCallback? = null

    var jasaList: ArrayList<Jasa> = arrayListOf()

    fun setData(items: ArrayList<Jasa>) {
        jasaList.clear()
        jasaList.addAll(items)
        notifyDataSetChanged()
    }

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    interface OnItemClickCallback {
        fun onItemClicked(data: Jasa)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceHolder {
        val binding = JasaListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiceHolder(binding)
    }

    override fun getItemCount(): Int = jasaList.size

    override fun onBindViewHolder(holder: ServiceHolder, position: Int) {
        val service = jasaList[position]
        holder.binding.tvNamaJasa.text = service.namaJasa
        holder.binding.tvDeskripsiSingkat.text = service.deskripsiSingkat
        holder.binding.tvRating.text = service.rating.toString()

        Glide.with(holder.binding.imageView.context)
            .load(Config.IMAGE_URL + service.gambar)
            .placeholder(R.drawable.ic_baseline_broken_image_24)
            .error(R.drawable.ic_baseline_broken_image_24)
            .into(holder.binding.imageView)

        holder.itemView.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onItemClickCallback?.onItemClicked(jasaList[pos])
            }
        }
    }

    inner class ServiceHolder(val binding: JasaListBinding) :
        RecyclerView.ViewHolder(binding.root)
}
