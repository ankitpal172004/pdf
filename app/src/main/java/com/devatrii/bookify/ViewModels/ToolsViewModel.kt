package com.devatrii.bookify.ViewModels

import androidx.lifecycle.ViewModel
import com.devatrii.bookify.PdfActivity
import com.devatrii.bookify.AppDatabase
import com.devatrii.bookify.entities.BookmarksEntity
import com.devatrii.bookify.entities.NotesEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ToolsViewModel(private val activity: PdfActivity) : ViewModel() {

    private var nightMode = false
    private val database = AppDatabase.getDatabase(activity)

    fun toggleNightMode() {
        nightMode = !nightMode
        activity.binding.pdfView.setNightMode(nightMode)
    }

    fun jumpToPage(page: Int) {
        activity.binding.pdfView.jumpTo(page, true)
    }

    fun addBookmark() {
        CoroutineScope(Dispatchers.IO).launch {
            val entity = BookmarksEntity(
                0,
                activity.bookId,
                activity.binding.pdfView.currentPage
            )
            database?.bookmarksDao()?.addBookmark(entity)
        }
    }

    fun addNote(note: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val entity = NotesEntity(0, activity.bookId, note)
            database?.notesDao()?.addNote(entity)
        }
    }
}
