package com.facultyms.mobile.ui.common.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.facultyms.mobile.R
import com.facultyms.mobile.core.DateUtils
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.databinding.ItemLeaveBinding

class LeaveAdapter : RecyclerView.Adapter<LeaveAdapter.LeaveViewHolder>() {

    private val items = mutableListOf<LeaveDto>()

    fun submitList(data: List<LeaveDto>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaveViewHolder {
        val binding = ItemLeaveBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LeaveViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: LeaveViewHolder, position: Int) {
        holder.bind(items[position])
    }

    class LeaveViewHolder(
        private val binding: ItemLeaveBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LeaveDto) {
            val type = item.leaveType?.name ?: "Leave"
            binding.tvType.text = "$type (${item.totalDays} days)"
            binding.tvDates.text = "${DateUtils.formatIsoDate(item.fromDate)} - ${DateUtils.formatIsoDate(item.toDate)}"
            binding.tvReason.text = item.reason
            binding.tvLatestUpdate.text = buildLatestUpdateText(item)

            val statusText = item.status.replaceFirstChar { it.uppercase() }
            binding.tvStatus.text = statusText

            val color = when (item.status.lowercase()) {
                "approved" -> R.color.status_approved
                "rejected" -> R.color.status_rejected
                else -> R.color.status_pending
            }
            val statusColor = ContextCompat.getColor(binding.root.context, color)
            binding.tvStatus.setTextColor(statusColor)
            val chipBg = DrawableCompat.wrap(binding.tvStatus.background.mutate())
            DrawableCompat.setTint(chipBg, ColorUtils.setAlphaComponent(statusColor, 28))
            binding.tvStatus.background = chipBg
        }

        private fun buildLatestUpdateText(item: LeaveDto): String {
            val stage = when (item.status.lowercase()) {
                "approved" -> "Final decision: Approved"
                "rejected" -> {
                    if (item.hodStatus.equals("rejected", ignoreCase = true)) {
                        "Latest update: Rejected by HOD"
                    } else if (item.deanStatus.equals("rejected", ignoreCase = true)) {
                        "Latest update: Rejected by Dean"
                    } else {
                        "Latest update: Rejected"
                    }
                }
                else -> {
                    when {
                        item.hodStatus.equals("approved", ignoreCase = true) &&
                            item.deanStatus.equals("pending", ignoreCase = true) ->
                            "Latest update: HOD approved, awaiting Dean review"

                        item.hodStatus.equals("pending", ignoreCase = true) ->
                            "Latest update: Awaiting HOD review"

                        else -> "Latest update: Under review"
                    }
                }
            }

            val updatedOn = DateUtils.formatIsoDate(item.updatedAt ?: item.createdAt)
            return "$stage • Updated on $updatedOn"
        }
    }
}
