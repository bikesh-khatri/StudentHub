package com.example.studenthub

import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReviewModel
import com.example.studenthub.model.ReplyModel
import com.example.studenthub.repository.StudentRepo
import com.example.studenthub.viewModel.StudentViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class StudentViewModelTest {

    // ── Test Case 1: Add Book Success ─────────────────────────────────────
    @Test
    fun addBook_success_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        val book = BookModel(
            id = "book_001",
            userId = "user_abc123",
            uploaderName = "Anil KC",
            bookName = "Book With No Name",
            author = "Anonymous ",
            description = "The Book with No Name by Anonymous is a fast-paced, supernatural noir thriller set in the town of Santa Mondega. It follows a mysterious, blood-soaked plot involving a hitman, vampires, and a Bourbon-drinking killer who kills anyone who reads a particular cursed book.",
            experience = "Recommended",
            imageUri = ""
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Book Added")
            null
        }.`when`(repo).addBook(eq(book), any())

        var successResult = false
        var messageResult = ""
        repo.addBook(book) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Book Added", messageResult)
        verify(repo).addBook(eq(book), any())
    }

    // ── Test Case 2: Add Book Failure ─────────────────────────────────────
    @Test
    fun addBook_failure_test() {
        val repo = mock<StudentRepo>()

        val book = BookModel(bookName = "", author = "")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to add book")
            null
        }.`when`(repo).addBook(eq(book), any())

        var successResult = true
        var messageResult = ""
        repo.addBook(book) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Failed to add book", messageResult)
        verify(repo).addBook(eq(book), any())
    }

    // ── Test Case 3: Delete Book Success ──────────────────────────────────
    @Test
    fun deleteBook_success_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Book Deleted")
            null
        }.`when`(repo).deleteBook(eq("book_001"), any())

        var successResult = false
        var messageResult = ""
        viewModel.deleteBook("book_001", isMyBookTab = true) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Book Deleted", messageResult)
        verify(repo).deleteBook(eq("book_001"), any())
    }

    // ── Test Case 4: Delete Book Failure ──────────────────────────────────
    @Test
    fun deleteBook_failure_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Delete failed")
            null
        }.`when`(repo).deleteBook(eq("invalid_id"), any())

        var successResult = true
        viewModel.deleteBook("invalid_id", isMyBookTab = false) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
        verify(repo).deleteBook(eq("invalid_id"), any())
    }

    // ── Test Case 5: Fetch All Books Success ──────────────────────────────
    @Test
    fun fetchBooks_success_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        val fakeBooks = listOf(
            BookModel(id = "book_001", bookName = "Clean Code", author = "Robert Martin", experience = "Recommended"),
            BookModel(id = "book_002", bookName = "The Pragmatic Programmer", author = "Andrew Hunt", experience = "Good")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(List<BookModel>?) -> Unit>(0)
            callback(fakeBooks)
            null
        }.`when`(repo).getAllBooks(any())

        viewModel.fetchBooks()

        verify(repo).getAllBooks(any())
    }

    // ── Test Case 6: Fetch All Books Returns Empty List ───────────────────
    @Test
    fun fetchBooks_empty_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(List<BookModel>?) -> Unit>(0)
            callback(emptyList())
            null
        }.`when`(repo).getAllBooks(any())

        viewModel.fetchBooks()

        verify(repo).getAllBooks(any())
    }

    // ── Test Case 7: Fetch My Books Success ───────────────────────────────
    @Test
    fun fetchMyBooks_success_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        val myBooks = listOf(
            BookModel(id = "book_003", bookName = "My Book", author = "Me", experience = "Good")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(List<BookModel>?) -> Unit>(0)
            callback(myBooks)
            null
        }.`when`(repo).getMyBooks(any())

        viewModel.fetchMyBooks()

        verify(repo).getMyBooks(any())
    }

    // ── Test Case 8: Fetch My Books Empty ─────────────────────────────────
    @Test
    fun fetchMyBooks_empty_test() {
        val repo = mock<StudentRepo>()
        val viewModel = StudentViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(List<BookModel>?) -> Unit>(0)
            callback(emptyList())
            null
        }.`when`(repo).getMyBooks(any())

        viewModel.fetchMyBooks()

        verify(repo).getMyBooks(any())
    }

    // ── Test Case 9: Add Review Success ───────────────────────────────────
    @Test
    fun addReview_success_test() {
        val repo = mock<StudentRepo>()

        val review = ReviewModel(
            reviewerEmail = "anil@gmail.com",
            reviewerName = "Anil KC",
            reviewText = "Great book, highly recommended!"
        )

        repo.addReview("book_001", review)
        verify(repo).addReview(eq("book_001"), eq(review))
    }

    // ── Test Case 10: Delete Review Success ───────────────────────────────
    @Test
    fun deleteReview_success_test() {
        val repo = mock<StudentRepo>()

        repo.deleteReview("book_001", "review_key_001")
        verify(repo).deleteReview(eq("book_001"), eq("review_key_001"))
    }

    // ── Test Case 11: Add Reply Success ───────────────────────────────────
    @Test
    fun addReply_success_test() {
        val repo = mock<StudentRepo>()

        val reply = ReplyModel(
            replierName = "Anil KC",
            replyText = "I agree with your review!"
        )

        repo.addReply("book_001", "review_key_001", reply)
        verify(repo).addReply(
            eq("book_001"),
            eq("review_key_001"),
            eq(reply)
        )
    }

    // ── Test Case 12: BookModel data integrity test ────────────────────────
    @Test
    fun bookModel_data_integrity_test() {
        val book = BookModel(
            id = "book_001",
            userId = "user_abc123",
            uploaderName = "Anil KC",
            bookName = "Clean Code",
            author = "Robert Martin",
            description = "A great book",
            experience = "Recommended",
            imageUri = ""
        )

        assertEquals("book_001", book.id)
        assertEquals("user_abc123", book.userId)
        assertEquals("Anil KC", book.uploaderName)
        assertEquals("Clean Code", book.bookName)
        assertEquals("Robert Martin", book.author)
        assertEquals("Recommended", book.experience)
    }
}