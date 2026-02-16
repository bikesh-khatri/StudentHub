package com.example.studenthub.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.studenthub.model.BookModel
import com.example.studenthub.repository.StudentRepo

class StudentViewModel(private val repo: StudentRepo) : ViewModel() {
    // We only need one LiveData for Books now
    val allBooks = MutableLiveData<List<BookModel>?>()

    // Fetches books added by others (Community)
    fun fetchBooks() {
        repo.getAllBooks { allBooks.postValue(it) }
    }

    // Fetches books added by the current user (My Books)
    fun fetchMyBooks() {
        repo.getMyBooks { allBooks.postValue(it) }
    }

    fun deleteBook(id: String, isMyBookTab: Boolean, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.deleteBook(id) { success, msg ->
            callback(success, msg)
            if (success) {
                if (isMyBookTab) fetchMyBooks() else fetchBooks()
            }
        }
    }
}