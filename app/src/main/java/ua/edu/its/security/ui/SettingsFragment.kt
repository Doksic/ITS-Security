package ua.edu.its.security.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import ua.edu.its.security.databinding.FragmentSettingsBinding
import ua.edu.its.security.util.SettingsManager

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var settings: SettingsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settings = SettingsManager(requireContext())

        // Theme init
        if (settings.theme == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.rbThemeDark.isChecked = true
        } else {
            binding.rbThemeLight.isChecked = true
        }

        binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
            settings.theme = if (checkedId == binding.rbThemeDark.id) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        }

        // Language init
        if (settings.language == "uk") {
            binding.rbLangUa.isChecked = true
        } else {
            binding.rbLangEn.isChecked = true
        }

        binding.rgLanguage.setOnCheckedChangeListener { _, checkedId ->
            val newLang = if (checkedId == binding.rbLangUa.id) "uk" else "en"
            if (settings.language != newLang) {
                settings.language = newLang
                // AppCompatDelegate.setApplicationLocales handles recreation/update 
                // in most cases, but for immediate effect on some versions:
                activity?.recreate()
            }
        }

        // Path init
        binding.tvCurrentPath.text = settings.reportPath
        binding.btnChangePath.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            startActivityForResult(intent, 1001)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                // Simple way to get path from URI for demo, might need more robust handling
                val path = uri.path ?: return@let
                settings.reportPath = path
                binding.tvCurrentPath.text = path
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}