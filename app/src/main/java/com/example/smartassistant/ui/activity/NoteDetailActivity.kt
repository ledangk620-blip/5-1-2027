package com.example.smartassistant.ui.activity

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartassistant.R
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.databinding.ActivityNoteDetailBinding
import com.example.smartassistant.ui.state.NoteUiState
import com.example.smartassistant.ui.viewmodel.NoteViewModel
import com.example.smartassistant.util.AlarmScheduler
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteDetailBinding
    private val viewModel: NoteViewModel by viewModels()

    private var currentNote: NoteEntity? = null
    private var isEditMode = false
    private var photoUri: Uri? = null

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    viewModel.generateFromBitmap(getString(R.string.prompt_ocr), bitmap)
                } else {
                    Toast.makeText(this, getString(R.string.msg_no_image_data), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, getString(R.string.msg_no_image_data), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        val currentUri = photoUri
        if (success && (currentUri != null)) {
            try {
                val inputStream = contentResolver.openInputStream(currentUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    viewModel.generateFromBitmap(getString(R.string.prompt_ocr), bitmap)
                } else {
                    Toast.makeText(this, getString(R.string.msg_no_image_data), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, getString(R.string.msg_no_image_data), Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, getString(R.string.msg_no_camera_data), Toast.LENGTH_SHORT).show()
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

    private fun createImageUri(): Uri {
        val imageFile = File(cacheDir, "captured_photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            imageFile,
        )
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
            val title = binding.etTitle.text?.toString().orEmpty().trim()
            val content = binding.etContent.text?.toString().orEmpty().trim()

            val textToConsult = when {
                content.isNotBlank() && title.isNotBlank() -> "Tên thuốc: $title. Triệu chứng/Mô tả: $content"
                content.isNotBlank() -> content
                title.isNotBlank() -> title
                else -> "Tư vấn các loại thuốc phổ biến và lời khuyên y tế tổng quát khi bị đau đầu, cảm sốt hoặc đau bụng."
            }

            viewModel.generateWithAi(getString(R.string.prompt_summarize_prefix, textToConsult))
        }

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnTakePhoto.setOnClickListener {
            try {
                val uri = createImageUri()
                photoUri = uri
                takePhotoLauncher.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, getString(R.string.msg_no_camera_data), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSave.setOnClickListener {
            var title = binding.etTitle.text?.toString().orEmpty().trim()
            var content = binding.etContent.text?.toString().orEmpty().trim()
            val aiSummary = binding.tvAiResult.text?.toString()

            val timeFormat = SimpleDateFormat("HH:mm dd/MM", Locale.getDefault())
            if (title.isBlank()) {
                title = "Thuốc nhắc nhở (${timeFormat.format(Date())})"
            }
            if (content.isBlank()) {
                content = if (!aiSummary.isNullOrBlank()) aiSummary else "Uống theo chỉ định của bác sĩ."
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

            val noteId = currentNote?.id ?: System.currentTimeMillis()
            AlarmScheduler.scheduleAlarm(this, noteId, title, content, 8, 0)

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
                                binding.etTitle.setText(getString(R.string.title_ai_prefix, state.message.take(15)))
                            }
                            if (binding.etContent.text.isNullOrBlank()) {
                                binding.etContent.setText(state.message)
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
