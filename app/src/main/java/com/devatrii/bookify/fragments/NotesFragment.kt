package com.devatrii.bookify.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.devatrii.bookify.Adapters.NotesAdpater
import com.devatrii.bookify.AppDatabase
import com.devatrii.bookify.PdfActivity
import com.devatrii.bookify.ViewModels.ToolsViewModel
import com.devatrii.bookify.ViewModels.ToolsViewModelFactory
import com.devatrii.bookify.databinding.FragmentNotesBinding
import com.devatrii.bookify.entities.NotesEntity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class NotesFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ToolsViewModel

    private val notesList = mutableListOf<NotesEntity>()
    private val adapter by lazy { NotesAdpater(notesList, requireActivity()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as PdfActivity
        viewModel = ViewModelProvider(
            activity,
            ToolsViewModelFactory(activity)
        ).get(ToolsViewModel::class.java)

        binding.mNotesRv.adapter = adapter

        loadNotes()
        setupAddNote()
    }

    private fun setupAddNote() {
        binding.btnAddNote.setOnClickListener {
            val note = binding.edtNote.text.toString()
            if (note.isEmpty()) {
                Toast.makeText(requireActivity(), "Add a note", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.addNote(note)
            binding.edtNote.text = null
            loadNotes()
        }
    }

    private fun loadNotes() {
        val activity = requireActivity() as PdfActivity
        val database = AppDatabase.getDatabase(activity)

        CoroutineScope(Dispatchers.IO).launch {
            notesList.clear()
            database?.notesDao()?.getNotes(activity.bookId)?.let { notesList.addAll(it) }

            activity.runOnUiThread { adapter.notifyDataSetChanged() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
