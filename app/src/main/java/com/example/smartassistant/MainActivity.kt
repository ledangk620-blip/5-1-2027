package com.example.smartassistant

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartassistant.databinding.ActivityMainBinding
import com.example.smartassistant.ui.activity.NoteDetailActivity
import com.example.smartassistant.ui.adapter.NoteAdapter
import com.example.smartassistant.ui.viewmodel.NoteViewModel
import com.example.smartassistant.util.AlarmScheduler
import com.example.smartassistant.util.NetworkUtils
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
        checkNetworkState()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        checkNetworkState()
    }

    private fun checkNetworkState() {
        val isConnected = NetworkUtils.isNetworkAvailable(this)
        if (!isConnected) {
            binding.tvNetworkStatus.visibility = View.VISIBLE
        } else {
            binding.tvNetworkStatus.visibility = View.GONE
        }
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            onItemClick = { note ->
                val intent = Intent(this, NoteDetailActivity::class.java).apply {
                    putExtra(NoteDetailActivity.EXTRA_NOTE, note)
                }
                startActivity(intent)
            },
            onDeleteClick = { note ->
                AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa lịch uống thuốc")
                    .setMessage("Bạn có chắc chắn muốn xóa thuốc '${note.title}' khỏi danh sách nhắc nhở?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteNote(note)
                        AlarmScheduler.cancelAlarm(this, note.id)
                        Toast.makeText(this, "Đã xóa lịch uống thuốc: '${note.title}'", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            },
        )
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddNote.setOnClickListener {
            val intent = Intent(this, NoteDetailActivity::class.java)
            startActivity(intent)
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allNotes.collect { notes ->
                    adapter.submitList(notes)
                    if (notes.isEmpty()) {
                        binding.layoutEmptyState.visibility = View.VISIBLE
                        binding.rvNotes.visibility = View.GONE
                    } else {
                        binding.layoutEmptyState.visibility = View.GONE
                        binding.rvNotes.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
}
