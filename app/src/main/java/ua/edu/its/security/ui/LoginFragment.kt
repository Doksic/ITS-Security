package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentLoginBinding
import ua.edu.its.security.util.AuthManager

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var authManager: AuthManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            val savedLogins = authManager.getAllSavedLogins()
            if (savedLogins.isNotEmpty()) {
                binding.btnSavedAccounts.visibility = View.VISIBLE
                binding.btnSavedAccounts.setOnClickListener {
                    showSavedAccountsDialog(savedLogins)
                }
            }
        }

        binding.btnLogin.setOnClickListener {
            val login = binding.etLogin.text?.toString()?.trim() ?: ""
            val pass = binding.etPassword.text?.toString()?.trim() ?: ""

            viewLifecycleOwner.lifecycleScope.launch {
                if (authManager.loginUser(login, pass)) {
                    findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
                } else {
                    Toast.makeText(requireContext(), R.string.msg_wrong_auth, Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    private fun showSavedAccountsDialog(logins: List<String>) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_choose_acc)
            .setItems(logins.toTypedArray()) { _, which ->
                val login = logins[which]
                binding.etLogin.setText(login)
                binding.etPassword.setText(authManager.getPasswordFor(login))
                // Автоматичний вхід після вибору
                binding.btnLogin.performClick()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}