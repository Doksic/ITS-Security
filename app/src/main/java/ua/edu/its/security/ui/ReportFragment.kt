package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentReportBinding
import ua.edu.its.security.db.AppDatabase
import ua.edu.its.security.db.ReportEntity
import ua.edu.its.security.model.AssessmentResult
import ua.edu.its.security.model.SecurityClass
import ua.edu.its.security.util.AuthManager
import ua.edu.its.security.util.SettingsManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()
    private var selectedClass = SecurityClass.CLASS_2
    private lateinit var settings: SettingsManager
    private lateinit var auth: AuthManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settings = SettingsManager(requireContext())
        auth = AuthManager(requireContext())

        binding.etDate.setText(SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()))

        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item,
            SecurityClass.values().map { getString(it.labelRes) })
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.spinnerClass.adapter = adapter
        binding.spinnerClass.setSelection(1)
        binding.spinnerClass.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedClass = SecurityClass.values()[pos]
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        binding.btnGenerateReport.setOnClickListener {
            val name = binding.etSystemName.text?.toString()?.trim() ?: ""
            val author = binding.etAuthor.text?.toString()?.trim() ?: ""
            vm.updateMeta(name, author, selectedClass)
            generateReport(vm.getResult())
        }

        binding.btnSaveToFile.setOnClickListener {
            saveReport()
        }
    }

    private fun saveReport() {
        val result = vm.getResult()
        val content = binding.tvReportContent.text.toString()
        if (content.isEmpty()) {
            Toast.makeText(requireContext(), "First generate report", Toast.LENGTH_SHORT).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val db = AppDatabase.getDatabase(requireContext())
                val entity = ReportEntity(
                    userLogin = auth.getCurrentUserLogin() ?: "unknown",
                    systemName = result.systemName,
                    authorName = result.authorName,
                    securityClass = getString(result.securityClass.labelRes),
                    date = result.date,
                    totalCiaScore = result.cia?.totalScore ?: 0f,
                    iizScore = result.securityIndex?.iizScore ?: 0,
                    reportText = content
                )
                db.reportDao().insert(entity)

                val dir = File(settings.reportPath)
                if (!dir.exists()) dir.mkdirs()
                
                val fileName = "Security_Report_${System.currentTimeMillis()}.txt"
                val file = File(dir, fileName)
                file.writeText(content)
                
                Toast.makeText(requireContext(), "Saved: ${file.name}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateReport(r: AssessmentResult) {
        binding.layoutReport.visibility = View.VISIBLE
        val sb = StringBuilder()

        sb.appendLine("════════════════════════════════════")
        sb.appendLine("  ${getString(R.string.report_header)}")
        sb.appendLine("════════════════════════════════════")
        sb.appendLine()
        sb.appendLine("${getString(R.string.report_system)}: ${r.systemName.ifEmpty { "—" }}")
        sb.appendLine("${getString(R.string.report_class)}: ${getString(r.securityClass.labelRes)}")
        sb.appendLine("${getString(R.string.report_author)}: ${r.authorName.ifEmpty { "—" }}")
        sb.appendLine("${getString(R.string.report_date)}: ${r.date}")
        sb.appendLine()

        sb.appendLine("────────────────────────────────────")
        sb.appendLine(getString(R.string.report_sec_1))
        sb.appendLine("────────────────────────────────────")
        sb.appendLine("${getString(R.string.label_iiz)}: ${r.securityIndex?.iizScore ?: "—"}")
        sb.appendLine("${getString(R.string.label_cia)}: ${r.cia?.totalScore?.let { "%.1f%%".format(it) } ?: "—"}")
        sb.appendLine("${getString(R.string.label_vulns)}: ${r.vulnerabilities.size}")
        sb.appendLine()

        r.cia?.let { cia ->
            sb.appendLine("────────────────────────────────────")
            sb.appendLine(getString(R.string.report_sec_2))
            sb.appendLine("────────────────────────────────────")
            sb.appendLine("${getString(R.string.confidentiality)} (C): ${"%.2f".format(cia.confidentialityScore)} / 5")
            sb.appendLine("${getString(R.string.integrity)} (I):       ${"%.2f".format(cia.integrityScore)} / 5")
            sb.appendLine("${getString(R.string.availability)} (A):      ${"%.2f".format(cia.availabilityScore)} / 5")
            sb.appendLine("${getString(R.string.label_level)}:               ${getString(cia.level.labelRes)}")
            sb.appendLine()
        }

        r.securityIndex?.let { idx ->
            sb.appendLine("────────────────────────────────────")
            sb.appendLine(getString(R.string.report_sec_3))
            sb.appendLine("────────────────────────────────────")
            sb.appendLine("IIZ: ${idx.iizScore} | ${getString(idx.level.labelRes)}")
            sb.appendLine()
        }

        if (r.vulnerabilities.isNotEmpty()) {
            sb.appendLine("────────────────────────────────────")
            sb.appendLine(getString(R.string.report_sec_4))
            sb.appendLine("────────────────────────────────────")
            r.vulnerabilities.forEach { v ->
                sb.appendLine("• ${v.name} | CVSS: ${"%.1f".format(v.cvssScore)} | ${getString(v.severity.labelRes)}")
            }
            sb.appendLine()
        }

        sb.appendLine("────────────────────────────────────")
        sb.appendLine(getString(R.string.report_sec_5))
        sb.appendLine("────────────────────────────────────")
        r.getRecommendations { id, param -> 
            if (param != null) getString(id, param) else getString(id) 
        }.forEach { rec -> sb.appendLine(rec) }
        sb.appendLine()

        sb.appendLine("════════════════════════════════════")
        sb.appendLine(getString(R.string.report_footer))
        sb.appendLine(SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date()))

        binding.tvReportContent.text = sb.toString()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}