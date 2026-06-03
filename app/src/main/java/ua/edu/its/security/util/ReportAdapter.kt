package ua.edu.its.security.util

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ua.edu.its.security.databinding.ItemSavedReportBinding
import ua.edu.its.security.db.ReportEntity

class ReportAdapter(
    private val onView: (ReportEntity) -> Unit,
    private val onDownload: (ReportEntity) -> Unit,
    private val onDelete: (ReportEntity) -> Unit
) : ListAdapter<ReportEntity, ReportAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemSavedReportBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: ReportEntity) {
            b.tvReportSystemName.text = r.systemName.ifEmpty { "[Без назви]" }
            b.tvReportDate.text = r.date
            b.tvReportIiz.text = "ІІЗ: ${r.iizScore}"
            b.tvReportCia.text = "CIA: %.1f%%".format(r.totalCiaScore)

            b.root.setOnClickListener { onView(r) }
            b.btnDownload.setOnClickListener { onDownload(r) }
            b.btnDelete.setOnClickListener { onDelete(r) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, vt: Int) = VH(
        ItemSavedReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ReportEntity>() {
            override fun areItemsTheSame(a: ReportEntity, b: ReportEntity) = a.id == b.id
            override fun areContentsTheSame(a: ReportEntity, b: ReportEntity) = a == b
        }
    }
}