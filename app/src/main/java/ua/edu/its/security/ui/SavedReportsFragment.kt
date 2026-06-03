package ua.edu.its.security.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentSavedReportsBinding
import ua.edu.its.security.db.AppDatabase
import ua.edu.its.security.db.ReportEntity
import ua.edu.its.security.util.AuthManager
import ua.edu.its.security.util.ReportAdapter
import ua.edu.its.security.util.SettingsManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class SavedReportsFragment : Fragment() {

    private var _binding: FragmentSavedReportsBinding? = null
    private val binding get() = _binding!!
    private lateinit var authManager: AuthManager
    private lateinit var db: AppDatabase
    private lateinit var adapter: ReportAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentSavedReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())
        db = AppDatabase.getDatabase(requireContext())

        adapter = ReportAdapter(
            onView = { showReportContent(it) },
            onDownload = { downloadReport(it) },
            onDelete = { confirmDelete(it) }
        )
        
        binding.rvSavedReports.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSavedReports.adapter = adapter

        binding.btnImportReport.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "text/plain"
            }
            startActivityForResult(intent, 2002)
        }

        refreshList()
    }

    private fun refreshList() {
        viewLifecycleOwner.lifecycleScope.launch {
            val login = authManager.getCurrentUserLogin() ?: ""
            val reports = db.reportDao().getForUser(login)
            if (reports.isEmpty()) {
                binding.tvSavedEmpty.visibility = View.VISIBLE
                adapter.submitList(emptyList())
            } else {
                binding.tvSavedEmpty.visibility = View.GONE
                adapter.submitList(reports)
            }
        }
    }

    private fun showReportContent(report: ReportEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(report.systemName.ifEmpty { "Текст звіту" })
            .setMessage(report.reportText)
            .setPositiveButton("Закрити", null)
            .show()
    }

    private fun downloadReport(report: ReportEntity) {
        val settings = SettingsManager(requireContext())
        try {
            val dir = File(settings.reportPath)
            if (!dir.exists()) dir.mkdirs()
            val fileName = "Export_${report.systemName.replace(" ", "_")}_${System.currentTimeMillis()}.txt"
            val file = File(dir, fileName)
            file.writeText(report.reportText)
            Toast.makeText(requireContext(), "Збережено у: ${file.name}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Помилка скачування: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDelete(report: ReportEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Видалити звіт?")
            .setMessage("Ви впевнені, що хочете видалити цей звіт з бази даних?")
            .setPositiveButton("Видалити") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    db.reportDao().delete(report)
                    refreshList()
                }
            }
            .setNegativeButton("Відміна", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 2002 && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    val content = requireContext().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (content != null) {
                        importReport(content)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Помилка імпорту: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun importReport(text: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val login = authManager.getCurrentUserLogin() ?: "unknown"
            // Simple parsing or just store as is. Let's try to extract System Name from text if possible
            val systemName = if (text.contains("Система:")) {
                text.substringAfter("Система:").substringBefore("\n").trim()
            } else "Імпортований звіт"

            val entity = ReportEntity(
                userLogin = login,
                systemName = systemName,
                authorName = "Imported",
                securityClass = "-",
                date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()),
                totalCiaScore = 0f,
                iizScore = 0,
                reportText = text
            )
            db.reportDao().insert(entity)
            refreshList()
            Toast.makeText(requireContext(), "Звіт успішно імпортовано", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
