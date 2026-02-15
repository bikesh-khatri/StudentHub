package com.example.studenthub.repository

import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReplyModel
import com.example.studenthub.model.ReviewModel

interface StudentRepo {
    fun addBook(model: BookModel, callback: (Boolean, String) -> Unit)
    fun getAllBooks(callback: (List<BookModel>?) -> Unit)
    fun deleteBook(id: String, callback: (Boolean, String) -> Unit)
    fun getMyBooks(callback: (List<BookModel>?) -> Unit)
    fun addReview(bookId: String, review: ReviewModel)
    fun deleteReview(bookId: String, reviewKey: String)
    fun addReply(bookId: String, reviewKey: String, reply: ReplyModel)
}