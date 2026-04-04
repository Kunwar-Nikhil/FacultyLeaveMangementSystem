package com.facultyms.mobile.ui.common.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.facultyms.mobile.core.DateUtils
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.databinding.ItemAdminLeaveBinding

class AdminLeaveAdapter(
    private val onAction: (LeaveDto, String) -> Unit,
) : RecyclerView.Adapter<AdminLeaveAdapter.AdminLeaveViewHolder>() {

    private val items = mutableListOf<LeaveDto>()

    fun submitList(data: List<LeaveDto>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminLeaveViewHolder {
        val binding = ItemAdminLeaveBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return AdminLeaveViewHolder(binding, onAction)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: AdminLeaveViewHolder, position: Int) {
        holder.bind(items[position])
    }

    class AdminLeaveViewHolder(
        private val binding: ItemAdminLeaveBinding,
        private val onAction: (LeaveDto, String) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LeaveDto) {
            val facultyName = item.user?.fullName ?: "Faculty"
            val department = item.user?.department?.uppercase() ?: "-"
            val leaveType = item.leaveType?.name ?: "Leave"

            binding.tvFaculty.text = "$facultyName  •  $department"
            binding.tvLeaveInfo.text = "$leaveType (${item.totalDays} days) | ${DateUtils.formatIsoDate(item.fromDate)} to ${DateUtils.formatIsoDate(item.toDate)}"
            binding.tvReason.text = item.reason

            binding.btnApprove.setOnClickListener { onAction(item, "approved") }
            binding.btnReject.setOnClickListener { onAction(item, "rejected") }
        }
    }
}
