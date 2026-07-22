package com.xcroot.advancedpowermenu

import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.xcroot.advancedpowermenu.databinding.ItemPowerActionBinding

class PowerActionAdapter(
    private val items: List<PowerAction>,
    private val accent: Int,
    private val onClick: (PowerAction) -> Unit
) : RecyclerView.Adapter<PowerActionAdapter.VH>() {

    inner class VH(val binding: ItemPowerActionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPowerActionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val action = items[position]
        holder.binding.icon.setImageResource(action.iconRes)
        holder.binding.icon.setColorFilter(accent, PorterDuff.Mode.SRC_IN)
        holder.binding.title.setText(action.titleRes)
        holder.binding.root.setOnClickListener { onClick(action) }
    }

    override fun getItemCount() = items.size
}
