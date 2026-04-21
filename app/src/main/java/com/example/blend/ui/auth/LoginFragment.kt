package com.example.blend.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.blend.R
import com.example.blend.databinding.FragmentLoginBinding
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment(R.layout.fragment_login) {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val vm: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentLoginBinding.bind(view)
        binding.btnSignIn.setOnClickListener {
            vm.login(binding.etEmail.text.toString().trim(), binding.etPassword.text.toString())
        }
        binding.tvSignUp.setOnClickListener { findNavController().navigate(R.id.signupFragment) }
        vm.success.observe(viewLifecycleOwner) {
            if (it) findNavController().navigate(R.id.feedFragment)
        }
        vm.error.observe(viewLifecycleOwner) { it?.let { msg -> Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show() } }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
