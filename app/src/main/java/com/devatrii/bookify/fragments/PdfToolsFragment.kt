package com.devatrii.bookify.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.devatrii.bookify.Adapters.ToolsAdapter
import com.devatrii.bookify.Models.ToolsModel
import com.devatrii.bookify.PdfActivity
import com.devatrii.bookify.R
import com.devatrii.bookify.ViewModels.ToolsViewModel
import com.devatrii.bookify.ViewModels.ToolsViewModelFactory
import com.devatrii.bookify.databinding.FragmentPdfToolsBinding
import com.devatrii.bookify.enums.ToolsType
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PdfToolsFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentPdfToolsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ToolsViewModel

    private val list = mutableListOf<ToolsModel>()

    private val adapter by lazy {
        ToolsAdapter(
            list = list,
            onToolClick = { type -> handleToolClick(type) },
            fragment = this,
            context = requireActivity()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPdfToolsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as PdfActivity

        viewModel = ViewModelProvider(activity, ToolsViewModelFactory(activity))
            .get(ToolsViewModel::class.java)

        binding.mToolsRV.adapter = adapter

        loadTools()
    }

    private fun loadTools() {
        list.apply {
            add(ToolsModel("Bookmark Me", R.drawable.ic_bookmarks, ToolsType.ADD_TO_BOOKMARKS))
            add(ToolsModel("My Bookmarks", R.drawable.ic_all_bookmarks, ToolsType.BOOKMARKS))
            add(ToolsModel("My Notes", R.drawable.ic_note, ToolsType.NOTES))
            add(ToolsModel("Night Mode", R.drawable.ic_night_mode, ToolsType.NIGHT_MODE))
        }
        adapter.notifyDataSetChanged()
    }

    private fun handleToolClick(type: ToolsType) {
        when (type) {

            ToolsType.ADD_TO_BOOKMARKS -> {
                viewModel.addBookmark()
                dismiss()
            }

            ToolsType.BOOKMARKS -> {
                val f = BookmarksFragment()
                f.show(parentFragmentManager, f.tag)
            }

            ToolsType.NOTES -> {
                val f = NotesFragment()
                f.show(parentFragmentManager, f.tag)
            }

            ToolsType.NIGHT_MODE -> {
                viewModel.toggleNightMode()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
