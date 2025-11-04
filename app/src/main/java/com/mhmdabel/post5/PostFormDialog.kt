package com.mhmdabel.post5

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.mhmdabel.post5.databinding.DialogPostFormBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PostFormDialog(
    private val post: Post?,
    private val onSave: (Post) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var binding: DialogPostFormBinding
    private var imageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {

            requireContext().contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            imageUri = it
            binding.ivPreview.setImageURI(it)
            binding.ivPreview.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogPostFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupForm()

        binding.btnTambahGambar.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnSimpan.setOnClickListener {
            savePost()
        }
    }

    private fun setupForm() {
        if (post != null) {
            // Mode EDIT
            binding.tvFormTitle.text = "Edit Post"
            binding.etUsername.setText(post.username)
            binding.etCaption.setText(post.caption)
            if (post.imageUri.isNotEmpty()) {
                imageUri = Uri.parse(post.imageUri)
                binding.ivPreview.setImageURI(imageUri)
                binding.ivPreview.visibility = View.VISIBLE
            }
        } else {
            // Mode ADD
            binding.tvFormTitle.text = "Buat Post Baru"
        }
    }

    private fun savePost() {
        val username = binding.etUsername.text.toString().trim()
        val caption = binding.etCaption.text.toString().trim()
        val uriString = imageUri?.toString() ?: ""

        if (username.isEmpty() || caption.isEmpty()) {
            Toast.makeText(requireContext(), "Username dan caption harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val newPost = post?.copy(
            username = username,
            caption = caption,
            imageUri = uriString
        ) ?: Post(
            username = username,
            caption = caption,
            imageUri = uriString
        )
        onSave(newPost)
        dismiss()
    }
}