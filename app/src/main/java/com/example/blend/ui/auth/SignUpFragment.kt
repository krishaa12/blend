package com.example.blend.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.blend.R
import com.example.blend.databinding.FragmentSignupBinding
import com.google.android.material.snackbar.Snackbar

class SignUpFragment : Fragment(R.layout.fragment_signup) {
    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private val vm: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentSignupBinding.bind(view)
        binding.btnSignUp.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            if (username.length < 3 || username.contains(" ")) {
                binding.tilUsername.error = "Min 3 chars, no spaces"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.tilPassword.error = "Min 6 chars"
                return@setOnClickListener
            }
            vm.signup(username, email, password, binding.etBio.text.toString())
        }
        binding.tvLogin.setOnClickListener { findNavController().navigateUp() }
        vm.success.observe(viewLifecycleOwner) { if (it) findNavController().navigate(R.id.feedFragment) }
        vm.error.observe(viewLifecycleOwner) { it?.let { msg -> Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show() } }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
