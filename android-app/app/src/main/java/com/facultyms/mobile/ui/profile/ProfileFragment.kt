package com.facultyms.mobile.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.FragmentProfileBinding
import com.facultyms.mobile.ui.admin.AdminApprovalsActivity
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.main.MainViewModel
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var selectedPhotoUri: Uri? = null

    private val viewModel: MainViewModel by activityViewModels {
        AppViewModelFactory(requireContext().appContainer().repository)
    }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            val binding = _binding ?: return@registerForActivityResult
            if (uri == null) {
                Toast.makeText(requireContext(), getString(R.string.no_image_selected), Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }

            selectedPhotoUri = uri
            val selectedUri = uri.toString()
            binding.tilPhotoUrl.error = null
            binding.etPhotoUrl.setText(selectedUri)
            renderAvatar(selectedUri)
            viewModel.updateProfilePhoto(selectedUri)
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(requireContext(), AdminApprovalsActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }

        binding.btnUpdatePhoto.setOnClickListener {
            val photoUrl = binding.etPhotoUrl.text?.toString()?.trim().orEmpty()
            when {
                photoUrl.isBlank() -> {
                    binding.tilPhotoUrl.error = null
                    pickImageLauncher.launch("image/*")
                }

                isValidPhotoUrl(photoUrl) -> {
                    binding.tilPhotoUrl.error = null
                    selectedPhotoUri = null
                    viewModel.updateProfilePhoto(photoUrl)
                }

                else -> {
                    binding.tilPhotoUrl.error = getString(R.string.invalid_photo_url)
                    Toast.makeText(requireContext(), getString(R.string.invalid_photo_url), Toast.LENGTH_SHORT).show()
                }
            }
        }

        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val user = state.user
                    binding.tvName.text = user?.fullName ?: "-"
                    binding.tvEmail.text = user?.email ?: "-"
                    binding.tvDepartment.text = "Department: ${user?.department ?: "-"}"

                    val avatarSource = selectedPhotoUri?.toString() ?: user?.photoUrl
                    renderAvatar(avatarSource)

                    if (binding.etPhotoUrl.text.isNullOrBlank() && !user?.photoUrl.isNullOrBlank()) {
                        binding.etPhotoUrl.setText(user?.photoUrl)
                    }

                    binding.progressPhoto.visibility = if (state.profileUpdating) View.VISIBLE else View.GONE
                    binding.btnUpdatePhoto.isEnabled = !state.profileUpdating
                    binding.etPhotoUrl.isEnabled = !state.profileUpdating
                    binding.btnUpdatePhoto.text =
                        getString(if (state.profileUpdating) R.string.updating_photo else R.string.update_photo)
                    binding.btnLogout.isEnabled = !state.profileUpdating
                    binding.btnAdmin.isEnabled = !state.profileUpdating
                    binding.btnAdmin.visibility = if (state.isAdmin) View.VISIBLE else View.GONE

                    state.profileMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        if (it.contains("updated", ignoreCase = true)) {
                            selectedPhotoUri = null
                        }
                        viewModel.clearProfileMessage()
                    }
                }
            }
        }
    }

    private fun renderAvatar(photoUrl: String?) {
        if (photoUrl.isNullOrBlank()) {
            binding.ivAvatar.load(R.drawable.ic_person_24)
            return
        }

        binding.ivAvatar.load(photoUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_person_24)
            error(R.drawable.ic_person_24)
        }
    }

    private fun isValidPhotoUrl(value: String): Boolean {
        return (value.startsWith("http://") || value.startsWith("https://")) &&
            Patterns.WEB_URL.matcher(value).matches()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
