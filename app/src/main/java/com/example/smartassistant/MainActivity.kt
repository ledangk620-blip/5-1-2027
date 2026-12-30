package com.example.smartassistant

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartassistant.databinding.ActivityMainBinding
import com.example.smartassistant.ui.adapter.NoteAdapter
import com.example.smartassistant.ui.state.NoteUiState
import com.example.smartassistant.ui.viewmodel.NoteViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter { note ->
            viewModel.deleteNote(note)
            Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnAskAi.setOnClickListener {
            val prompt = binding.etPrompt.text?.toString().orEmpty()
            viewModel.generateWithAi(prompt)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.allNotes.collect { notes ->
                        adapter.submitList(notes)
                    }
                }

                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is NoteUiState.Idle -> {
                                binding.progressBar.visibility = View.GONE
                                binding.btnAskAi.isEnabled = true
                            }
                            is NoteUiState.Loading -> {
                                binding.progressBar.visibility = View.VISIBLE
                                binding.btnAskAi.isEnabled = false
                            }
                            is NoteUiState.Success -> {
                                binding.progressBar.visibility = View.GONE
                                binding.btnAskAi.isEnabled = true
                                binding.etPrompt.setText("")
                                Toast.makeText(this@MainActivity, "Tạo thành công: ${state.message.take(40)}...", Toast.LENGTH_LONG).show()
                                viewModel.resetUiState()
                            }
                            is NoteUiState.Error -> {
                                binding.progressBar.visibility = View.GONE
                                binding.btnAskAi.isEnabled = true
                                Toast.makeText(this@MainActivity, state.errorMessage, Toast.LENGTH_LONG).show()
                                viewModel.resetUiState()
                            }
                        }
                    }
                }
            }
        }
    }
}
