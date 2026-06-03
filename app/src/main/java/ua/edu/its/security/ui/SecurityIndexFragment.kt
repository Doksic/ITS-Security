package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ua.edu.its.security.databinding.FragmentIndexBinding
import ua.edu.its.security.model.SecurityIndexAssessment

class SecurityIndexFragment : Fragment() {

    private var _binding: FragmentIndexBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentIndexBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Organizational
        setupSb(binding.seekPolicy, binding.tvPolicyVal)
        setupSb(binding.seekTraining, binding.tvTrainingVal)
        setupSb(binding.seekIncident, binding.tvIncidentVal, 4)
        setupSb(binding.seekAudit, binding.tvAuditVal, 4)

        // Technical
        setupSb(binding.seekFirewall, binding.tvFirewallVal, 6)
        setupSb(binding.seekSiem, binding.tvSiemVal, 4)
        setupSb(binding.seekVpn, binding.tvVpnVal, 6)
        setupSb(binding.seekAntivirus, binding.tvAntivirusVal, 7)
        setupSb(binding.seekVulnScan, binding.tvVulnScanVal, 4)

        // Physical
        setupSb(binding.seekSkud, binding.tvSkudVal, 6)
        setupSb(binding.seekCctv, binding.tvCctvVal)

        binding.btnCalcIndex.setOnClickListener { calculate() }
    }

    private fun setupSb(sb: SeekBar, label: android.widget.TextView, default: Int = 5) {
        sb.max = 9
        sb.progress = default - 1
        label.text = default.toString()
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                label.text = (p + 1).toString()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
    }

    private fun v(sb: SeekBar) = (sb.progress + 1).toFloat()

    private fun calculate() {
        val assessment = SecurityIndexAssessment(
            securityPolicy = v(binding.seekPolicy),
            staffTraining = v(binding.seekTraining),
            incidentManagement = v(binding.seekIncident),
            securityAudit = v(binding.seekAudit),
            firewall = v(binding.seekFirewall),
            siemIdsIps = v(binding.seekSiem),
            vpnTls = v(binding.seekVpn),
            antivirus = v(binding.seekAntivirus),
            vulnerabilityScanning = v(binding.seekVulnScan),
            accessControl = v(binding.seekSkud),
            cctv = v(binding.seekCctv)
        )
        vm.updateSecurityIndex(assessment)
        showResults(assessment)
    }

    private fun showResults(a: SecurityIndexAssessment) {
        binding.layoutIndexResult.visibility = View.VISIBLE
        binding.tvIizScore.text = a.iizScore.toString()
        binding.tvIizLevel.text = getString(a.level.labelRes)
        binding.tvOrgScore.text = "%.1f / 10".format(a.orgScore)
        binding.tvTechScore.text = "%.1f / 10".format(a.techScore)
        binding.tvPhysScore.text = "%.1f / 10".format(a.physScore)
        binding.progressIiz.progress = a.iizScore
        binding.progressOrg.progress = (a.orgScore * 10).toInt()
        binding.progressTech.progress = (a.techScore * 10).toInt()
        binding.progressPhys.progress = (a.physScore * 10).toInt()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}