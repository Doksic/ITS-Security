package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentCvssBinding
import ua.edu.its.security.model.*
import ua.edu.its.security.util.VulnerabilityAdapter

class CVSSFragment : Fragment() {

    private var _binding: FragmentCvssBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()
    private lateinit var adapter: VulnerabilityAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentCvssBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        setupRecycler()

        binding.btnAddVuln.setOnClickListener { addVulnerability() }

        vm.result.observe(viewLifecycleOwner) { r ->
            adapter.submitList(r.vulnerabilities.toMutableList())
            binding.tvVulnEmpty.visibility =
                if (r.vulnerabilities.isEmpty()) View.VISIBLE else View.GONE
        }

        updatePreview()
    }

    private fun setupSpinners() {
        fun <T> spinner(resId: Int, values: Array<T>, labels: (T) -> String, onChange: () -> Unit): android.widget.Spinner {
            val sp = binding.root.findViewById<android.widget.Spinner>(resId)
            val arr = ArrayAdapter(requireContext(), R.layout.spinner_item, values.map(labels))
            arr.setDropDownViewResource(R.layout.spinner_dropdown_item)
            sp.adapter = arr
            sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { onChange() }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
            return sp
        }
        spinner(R.id.spinnerAV, AttackVector.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerAC, AttackComplexity.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerPR, PrivilegesRequired.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerUI, UserInteraction.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerVC, Impact.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerVI, Impact.values(), { getString(it.labelRes) }) { updatePreview() }
        spinner(R.id.spinnerVA, Impact.values(), { getString(it.labelRes) }) { updatePreview() }
    }

    private fun currentVuln(name: String = "", comp: String = "") = Vulnerability(
        name = name,
        component = comp,
        attackVector = AttackVector.values()[binding.spinnerAV.selectedItemPosition],
        attackComplexity = AttackComplexity.values()[binding.spinnerAC.selectedItemPosition],
        privilegesRequired = PrivilegesRequired.values()[binding.spinnerPR.selectedItemPosition],
        userInteraction = UserInteraction.values()[binding.spinnerUI.selectedItemPosition],
        impactC = Impact.values()[binding.spinnerVC.selectedItemPosition],
        impactI = Impact.values()[binding.spinnerVI.selectedItemPosition],
        impactA = Impact.values()[binding.spinnerVA.selectedItemPosition]
    )

    private fun updatePreview() {
        val v = currentVuln()
        binding.tvCvssPreview.text = "%.1f".format(v.cvssScore)
        val sev = v.severity
        binding.tvCvssPreviewSeverity.text = getString(sev.labelRes)
        binding.cardCvssPreview.setCardBackgroundColor(
            ContextCompat.getColor(requireContext(), severityCardColor(sev))
        )
    }

    private fun severityCardColor(s: VulnerabilitySeverity) = when (s) {
        VulnerabilitySeverity.CRITICAL -> R.color.severity_critical_bg
        VulnerabilitySeverity.HIGH     -> R.color.severity_high_bg
        VulnerabilitySeverity.MEDIUM   -> R.color.severity_medium_bg
        VulnerabilitySeverity.LOW      -> R.color.severity_low_bg
        else                           -> R.color.card_background
    }

    private fun addVulnerability() {
        val name = binding.etVulnName.text?.toString()?.trim() ?: ""
        val comp = binding.etVulnComponent.text?.toString()?.trim() ?: ""
        if (name.isEmpty()) {
            binding.etVulnName.error = getString(R.string.hint_vuln_name)
            return
        }
        vm.addVulnerability(currentVuln(name, comp.ifEmpty { "—" }))
        binding.etVulnName.text?.clear()
        binding.etVulnComponent.text?.clear()
    }

    private fun setupRecycler() {
        adapter = VulnerabilityAdapter { vm.removeVulnerability(it) }
        binding.rvVulnerabilities.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVulnerabilities.adapter = adapter
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}