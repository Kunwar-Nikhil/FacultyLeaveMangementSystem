package com.facultyms.mobile.ui.common.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.facultyms.mobile.core.DateUtils
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.databinding.ItemNotificationBinding

class NotificationAdapter(
    private val onClick: (LeaveDto) -> Unit,
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    private val items = mutableListOf<LeaveDto>()

    fun submitList(data: List<LeaveDto>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return NotificationViewHolder(binding, onClick)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(items[position])
    }

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding,
        private val onClick: (LeaveDto) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LeaveDto) {
            val leaveType = item.leaveType?.name ?: "Leave"
            val status = item.status.replaceFirstChar { it.uppercase() }
            binding.tvMessage.text = "$leaveType request was $status"
            binding.tvMeta.text = "Updated on ${DateUtils.formatIsoDate(item.updatedAt ?: item.createdAt)}"
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
