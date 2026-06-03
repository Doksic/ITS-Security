package ua.edu.its.security.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ua.edu.its.security.R
import ua.edu.its.security.databinding.FragmentRegisterBinding
import ua.edu.its.security.util.AuthManager

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var authManager: AuthManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())

        binding.btnRegister.setOnClickListener {
            val login = binding.etRegLogin.text?.toString()?.trim() ?: ""
            val pass = binding.etRegPassword.text?.toString()?.trim() ?: ""

            if (login.length < 3 || pass.length < 4) {
                Toast.makeText(requireContext(), R.string.msg_short_data, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                if (authManager.registerUser(login, pass)) {
                    Toast.makeText(requireContext(), R.string.msg_reg_success, Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } else {
                    Toast.makeText(requireContext(), R.string.msg_user_exists, Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.tvBackToLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}