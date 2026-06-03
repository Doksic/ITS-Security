package ua.edu.its.security.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.github.mikephil.charting.data.RadarData
import com.github.mikephil.charting.data.RadarDataSet
import com.github.mikephil.charting.data.RadarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import ua.edu.its.security.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vm.result.observe(viewLifecycleOwner) { res ->
            updateUI(res)
        }
        setupChart()
    }

    private fun updateUI(res: ua.edu.its.security.model.AssessmentResult) {
        // IIZ
        res.securityIndex?.let {
            binding.tvIizValue.text = it.iizScore.toString()
            binding.tvIizLevel.text = getString(it.level.labelRes)
            binding.progressIiz.progress = it.iizScore
        }

        // CIA
        res.cia?.let {
            binding.tvCiaValue.text = "%.0f%%".format(it.totalScore)
            binding.tvCiaLevel.text = getString(it.level.labelRes)
        }

        // Vulns
        binding.tvVulnCount.text = res.vulnerabilities.size.toString()
        binding.tvAvgCvss.text = res.avgCvss?.let { "%.1f".format(it) } ?: "—"
        binding.tvCritCount.text = res.criticalVulns.toString()

        // Alerts
        binding.tvAlerts.text = res.getRecommendations { id, param ->
            if (param != null) getString(id, param) else getString(id)
        }.joinToString("\n\n")

        updateChart(res)
    }

    private fun setupChart() {
        binding.radarChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            val xAxis = xAxis
            xAxis.valueFormatter = IndexAxisValueFormatter(listOf("C", "I", "A", "Org", "Tech", "Phys"))
            xAxis.textColor = Color.GRAY
            yAxis.apply {
                axisMinimum = 0f
                axisMaximum = 5f
                setLabelCount(5, true)
                isEnabled = false
            }
        }
    }

    private fun updateChart(res: ua.edu.its.security.model.AssessmentResult) {
        val entries = mutableListOf<RadarEntry>()
        
        // Scale all to 0-5
        val c = res.cia?.confidentialityScore ?: 0f
        val i = res.cia?.integrityScore ?: 0f
        val a = res.cia?.availabilityScore ?: 0f
        val org = (res.securityIndex?.orgScore ?: 0f) / 2f
        val tech = (res.securityIndex?.techScore ?: 0f) / 2f
        val phys = (res.securityIndex?.physScore ?: 0f) / 2f

        entries.add(RadarEntry(c))
        entries.add(RadarEntry(i))
        entries.add(RadarEntry(a))
        entries.add(RadarEntry(org))
        entries.add(RadarEntry(tech))
        entries.add(RadarEntry(phys))

        val set = RadarDataSet(entries, "Security Profile")
        set.color = Color.rgb(103, 58, 183)
        set.fillColor = Color.rgb(103, 58, 183)
        set.setDrawFilled(true)
        set.fillAlpha = 180
        set.lineWidth = 2f
        set.isDrawHighlightCircleEnabled = true
        set.setDrawHighlightIndicators(false)

        binding.radarChart.data = RadarData(set)
        binding.radarChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}