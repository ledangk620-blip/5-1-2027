package com.example.smartassistant.ui.activity

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
                viewModel.generateFromImage("Hãy trích xuất toàn bộ văn bản và tóm tắt nội dung từ hình ảnh này:", base64)
            } else {
                Toast.makeText(this, "Không thể đọc dữ liệu hình ảnh", Toast.LENGTH_SHORT).show()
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
            currentNote = intent.getSerializableExtra(EXTRA_NOTE) as? NoteEntity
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
                viewModel.generateWithAi("Tóm tắt ngắn gọn nội dung sau thành các ý chính: $content")
            } else {
                Toast.makeText(this, "Vui lòng nhập nội dung ghi chú trước khi tóm tắt", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty().trim()
            val content = binding.etContent.text?.toString().orEmpty().trim()
            val aiSummary = binding.tvAiResult.text?.toString()

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập tiêu đề và nội dung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isEditMode && currentNote != null) {
                val updatedNote = currentNote!!.copy(
                    title = title,
                    content = content,
                    aiSummary = aiSummary
                )
                viewModel.updateNote(updatedNote)
                Toast.makeText(this, "Đã cập nhật ghi chú!", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.addManualNote(title, content, aiSummary)
                Toast.makeText(this, "Đã lưu ghi chú mới!", Toast.LENGTH_SHORT).show()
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
                        }
                        is NoteUiState.Loading -> {
                            binding.progressBarAi.visibility = View.VISIBLE
                            binding.btnSummarize.isEnabled = false
                            binding.btnSelectImage.isEnabled = false
                        }
                        is NoteUiState.Success -> {
                            binding.progressBarAi.visibility = View.GONE
                            binding.btnSummarize.isEnabled = true
                            binding.btnSelectImage.isEnabled = true
                            binding.tvAiResult.visibility = View.VISIBLE
                            binding.tvAiResult.text = state.message

                            if (binding.etTitle.text.isNullOrBlank()) {
                                binding.etTitle.setText("Ghi chú AI (${state.message.take(20)}...)")
                            }
                        }
                        is NoteUiState.Error -> {
                            binding.progressBarAi.visibility = View.GONE
                            binding.btnSummarize.isEnabled = true
                            binding.btnSelectImage.isEnabled = true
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
