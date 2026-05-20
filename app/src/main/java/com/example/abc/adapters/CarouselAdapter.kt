package com.example.abc.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.abc.R
import com.example.abc.data.model.Page
import com.example.abc.databinding.ItemCarouselPageBinding
import com.example.abc.utils.NetworkImageLoader

class CarouselAdapter : ListAdapter<Page, CarouselAdapter.CarouselViewHolder>(PageDiffCallback()) {

    init {
        setHasStableIds(true)
    }

    class CarouselViewHolder(val binding: ItemCarouselPageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarouselViewHolder {
        val binding =
            ItemCarouselPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CarouselViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CarouselViewHolder, position: Int) {
        val page = getItem(position)
        holder.binding.ivCarouselImage.setImageResource(R.drawable.ic_placeholder)
        holder.binding.tvCarouselCity.text = page.city
        NetworkImageLoader.load(
            imageView = holder.binding.ivCarouselImage,
            url = page.imageUrl,
            placeholder = R.drawable.ic_placeholder,
            error = R.drawable.ic_error
        )
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).id.hashCode().toLong()
    }
}

class PageDiffCallback : DiffUtil.ItemCallback<Page>() {
    override fun areItemsTheSame(oldItem: Page, newItem: Page): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Page, newItem: Page): Boolean =
        oldItem == newItem
}