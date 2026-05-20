package com.example.abc.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.abc.R
import com.example.abc.data.model.Attraction
import com.example.abc.databinding.ItemAttractionBinding
import com.example.abc.utils.NetworkImageLoader

class AttractionAdapter :
    ListAdapter<Attraction, AttractionAdapter.ViewHolder>(AttractionDiffCallback()) {

    init {
        setHasStableIds(true)
    }

    class ViewHolder(val binding: ItemAttractionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemAttractionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val attraction = getItem(position)
        holder.binding.ivCity.setImageResource(R.drawable.ic_placeholder)
        holder.binding.tvTitle.text = attraction.title
        holder.binding.tvDescription.text = attraction.description
        holder.binding.tvCategory.text = attraction.category
        NetworkImageLoader.load(
            imageView = holder.binding.ivCity,
            url = attraction.imageUrl,
            placeholder = R.drawable.ic_placeholder,
            error = R.drawable.ic_error
        )
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).id.hashCode().toLong()
    }
}

class AttractionDiffCallback : DiffUtil.ItemCallback<Attraction>() {
    override fun areItemsTheSame(oldItem: Attraction, newItem: Attraction): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Attraction, newItem: Attraction): Boolean =
        oldItem == newItem
}