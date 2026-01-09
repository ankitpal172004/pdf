package com.devatrii.bookify.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.devatrii.bookify.Adapters.BookmarksAdapter
import com.devatrii.bookify.AppDatabase
import com.devatrii.bookify.PdfActivity
import com.devatrii.bookify.ViewModels.ToolsViewModel
import com.devatrii.bookify.ViewModels.ToolsViewModelFactory
import com.devatrii.bookify.databinding.FragmentBookmarksBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class BookmarksFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentBookmarksBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ToolsViewModel
    private val list = mutableListOf<Int>()

    private val adapter by lazy {
        BookmarksAdapter(
            list = list,
            context = requireActivity(),
            fragment = this,
            onBookmarkClick = { page ->
                viewModel.jumpToPage(page)
                dismiss()
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as PdfActivity

        viewModel = ViewModelProvider(
            activity,
            ToolsViewModelFactory(activity)
        ).get(ToolsViewModel::class.java)

        binding.mBookmarksRv.adapter = adapter
        loadBookmarks()
    }

    private fun loadBookmarks() {
        val activity = requireActivity() as PdfActivity
        val database = AppDatabase.getDatabase(activity)

        CoroutineScope(Dispatchers.IO).launch {
            val items = database?.bookmarksDao()?.getBookmarks(activity.bookId)
            list.clear()
            items?.map { list.add(it.pageNo) }

            activity.runOnUiThread { adapter.notifyDataSetChanged() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
