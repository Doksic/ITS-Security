package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentCiaBinding
import ua.edu.its.security.model.CIAAssessment
import ua.edu.its.security.model.DataType

class CIAFragment : Fragment() {

    private var _binding: FragmentCiaBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()
    private var selectedDataType = DataType.CONFIDENTIAL

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentCiaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // DataType spinner
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item,
            DataType.values().map { getString(it.labelRes) })
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.spinnerDataType.adapter = adapter
        binding.spinnerDataType.setSelection(2) // CONFIDENTIAL default
        binding.spinnerDataType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedDataType = DataType.values()[pos]
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        // Setup all seekbars with live value labels
        setupSeekBar(binding.seekAccessControl, binding.tvAccessControlVal)
        setupSeekBar(binding.seekEncryption, binding.tvEncryptionVal)
        setupSeekBar(binding.seekAudit, binding.tvAuditVal)
        setupSeekBar(binding.seekIntegrityControl, binding.tvIntegrityControlVal)
        setupSeekBar(binding.seekModProtection, binding.tvModProtectionVal)
        setupSeekBar(binding.seekBackup, binding.tvBackupVal, 2)
        setupSeekBar(binding.seekDigitalSign, binding.tvDigitalSignVal, 2)
        setupSeekBar(binding.seekSla, binding.tvSlaVal)
        setupSeekBar(binding.seekFaultTolerance, binding.tvFaultToleranceVal)
        setupSeekBar(binding.seekDdos, binding.tvDdosVal, 2)
        setupSeekBar(binding.seekMonitoring, binding.tvMonitoringVal)

        binding.btnCalcCia.setOnClickListener { calculate() }
    }

    private fun setupSeekBar(sb: SeekBar, label: android.widget.TextView, default: Int = 3) {
        sb.max = 4  // 0..4 → 1..5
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

    private fun seekVal(sb: SeekBar) = (sb.progress + 1).toFloat()

    private fun calculate() {
        val assessment = CIAAssessment(
            dataType = selectedDataType,
            accessControl = seekVal(binding.seekAccessControl),
            encryption = seekVal(binding.seekEncryption),
            accessAudit = seekVal(binding.seekAudit),
            integrityControl = seekVal(binding.seekIntegrityControl),
            modificationProtection = seekVal(binding.seekModProtection),
            backup = seekVal(binding.seekBackup),
            digitalSignature = seekVal(binding.seekDigitalSign),
            slaLevel = seekVal(binding.seekSla),
            faultTolerance = seekVal(binding.seekFaultTolerance),
            ddosProtection = seekVal(binding.seekDdos),
            monitoring = seekVal(binding.seekMonitoring)
        )
        vm.updateCIA(assessment)
        showResults(a = assessment)
    }

    private fun showResults(a: CIAAssessment) {
        binding.layoutCiaResult.visibility = View.VISIBLE
        binding.tvCScore.text = "%.2f / 5".format(a.confidentialityScore)
        binding.tvIScore.text = "%.2f / 5".format(a.integrityScore)
        binding.tvAScore.text = "%.2f / 5".format(a.availabilityScore)
        binding.tvCiaTotalScore.text = "%.1f%%".format(a.totalScore)
        binding.tvCiaLevel.text = getString(a.level.labelRes)
        binding.progressC.progress = (a.confidentialityScore / 5f * 100).toInt()
        binding.progressI.progress = (a.integrityScore / 5f * 100).toInt()
        binding.progressA.progress = (a.availabilityScore / 5f * 100).toInt()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
