package com.example.smartassistant.ui.activity

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartassistant.R
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.databinding.ActivityNoteDetailBinding
import com.example.smartassistant.ui.state.NoteUiState
import com.example.smartassistant.ui.viewmodel.NoteViewModel
import com.example.smartassistant.util.ImageUtils
import kotlinx.coroutines.launch

class NoteDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteDetailBinding
    private val viewModel: NoteViewModel by viewModels()

    private var currentNote: NoteEntity? = null
    private var isEditMode = false

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val base64 = ImageUtils.uriToBase64(this, it)
            if (base64 != null) {
                viewModel.generateFromImage(getString(R.string.prompt_ocr), base64)
            } else {
                Toast.makeText(this, getString(R.string.msg_no_image_data), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            @Suppress("DEPRECATION")
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                val base64 = ImageUtils.bitmapToBase64(bitmap)
                viewModel.generateFromImage(getString(R.string.prompt_ocr), base64)
            } else {
                Toast.makeText(this, getString(R.string.msg_no_camera_data), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkIntentData()
        setupListeners()
        observeViewModel()
    }

    private fun checkIntentData() {
        if (intent.hasExtra(EXTRA_NOTE)) {
            @Suppress("DEPRECATION")
            currentNote = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getSerializableExtra(EXTRA_NOTE, NoteEntity::class.java)
            } else {
                intent.getSerializableExtra(EXTRA_NOTE) as? NoteEntity
            }

            currentNote?.let { note ->
                isEditMode = true
                binding.etTitle.setText(note.title)
                binding.etContent.setText(note.content)
                if (!note.aiSummary.isNullOrBlank()) {
                    binding.tvAiResult.visibility = View.VISIBLE
                    binding.tvAiResult.text = note.aiSummary
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnSummarize.setOnClickListener {
            val content = binding.etContent.text?.toString().orEmpty()
            if (content.isNotBlank()) {
                viewModel.generateWithAi(getString(R.string.prompt_summarize_prefix, content))
            } else {
                Toast.makeText(this, getString(R.string.msg_input_content_required), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnTakePhoto.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra("android.intent.extras.CAMERA_FACING", 1)
                putExtra("android.intent.extras.LENS_FACING_FRONT", 1)
                putExtra("useFrontCamera", true)
            }
            try {
                takePhotoLauncher.launch(cameraIntent)
            } catch (_: Exception) {
                Toast.makeText(this, getString(R.string.msg_no_camera_data), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty().trim()
            val content = binding.etContent.text?.toString().orEmpty().trim()
            val aiSummary = binding.tvAiResult.text?.toString()

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, getString(R.string.msg_input_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val noteToUpdate = currentNote
            if (isEditMode && (noteToUpdate != null)) {
                val updatedNote = noteToUpdate.copy(
                    title = title,
                    content = content,
                    aiSummary = aiSummary,
                )
                viewModel.updateNote(updatedNote)
                Toast.makeText(this, getString(R.string.msg_note_updated), Toast.LENGTH_SHORT).show()
            } else {
                viewModel.addManualNote(title, content, aiSummary)
                Toast.makeText(this, getString(R.string.msg_note_saved), Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is NoteUiState.Idle -> {
                            binding.progressBarAi.visibility = View.GONE
                            binding.btnSummarize.isEnabled = true
                            binding.btnSelectImage.isEnabled = true
                            binding.btnTakePhoto.isEnabled = true
                        }
                        is NoteUiState.Loading -> {
                            binding.progressBarAi.visibility = View.VISIBLE
                            binding.btnSummarize.isEnabled = false
                            binding.btnSelectImage.isEnabled = false
                            binding.btnTakePhoto.isEnabled = false
                        }
                        is NoteUiState.Success -> {
                            binding.progressBarAi.visibility = View.GONE
                            binding.btnSummarize.isEnabled = true
                            binding.btnSelectImage.isEnabled = true
                            binding.btnTakePhoto.isEnabled = true
                            binding.tvAiResult.visibility = View.VISIBLE
                            binding.tvAiResult.text = state.message

                            if (binding.etTitle.text.isNullOrBlank()) {
                                binding.etTitle.setText(getString(R.string.title_ai_prefix, state.message.take(20)))
                            }
                        }
                        is NoteUiState.Error -> {
                            binding.progressBarAi.visibility = View.GONE
                            binding.btnSummarize.isEnabled = true
                            binding.btnSelectImage.isEnabled = true
                            binding.btnTakePhoto.isEnabled = true
                            Toast.makeText(this@NoteDetailActivity, state.errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_NOTE = "extra_note"
    }
}
