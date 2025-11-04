package com.mhmdabel.post5

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mhmdabel.post5.databinding.ItemAvatarBinding


data class Avatar(val name: String, val imageResId: Int)

val DUMMY_AVATARS = listOf(
    Avatar("DavinaKaramoy.", R.drawable.davina),
    Avatar("ONIC.Skylar", R.drawable.skylar),
    Avatar("TomHolland", R.drawable.tom),
    Avatar("ZaynMalik_", R.drawable.zayn),
    Avatar("Gabathaa", R.drawable.gab)
)

class AvatarAdapter : RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder>() {

    private val list = DUMMY_AVATARS

    inner class AvatarViewHolder(private val binding: ItemAvatarBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(avatar: Avatar) {
            binding.tvAvatarName.text = avatar.name
            binding.ivAvatar.setImageResource(avatar.imageResId)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
        val binding = ItemAvatarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AvatarViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: AvatarViewHolder, position: Int) {
        holder.bind(list[position])
    }
}