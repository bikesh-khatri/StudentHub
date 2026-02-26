package com.example.studenthub.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.studenthub.R
import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReplyModel
import com.example.studenthub.model.ReviewModel
import com.example.studenthub.repository.StudentRepoImpl
import com.example.studenthub.view.components.BookCard
import com.example.studenthub.view.components.BookDetailDialog
import com.example.studenthub.viewModel.StudentViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(padding: PaddingValues, viewModel: StudentViewModel) {
    val repo = remember { StudentRepoImpl() }
    var selectedBook by remember { mutableStateOf<BookModel?>(null) }
    val books by viewModel.allBooks.observeAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    val primaryBlue = Color(0xFF0052CC)

    LaunchedEffect(Unit) { viewModel.fetchBooks() }

    // Fetch current user's name for reviews
    var currentUserName by remember { mutableStateOf("") }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    LaunchedEffect(currentUserId) {
        FirebaseDatabase.getInstance().getReference("Students")
            .child(currentUserId).get().addOnSuccessListener { snap ->
                val fn = snap.child("firstName").getValue(String::class.java) ?: ""
                val ln = snap.child("lastName").getValue(String::class.java) ?: ""
                currentUserName = "$fn $ln".trim()
            }
    }

    selectedBook?.let { book ->
        BookDetailDialog(
            book = book,
            isOwner = false,
            onDismiss = { selectedBook = null },
            onAddReview = { text ->
                val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
                repo.addReview(book.id, ReviewModel(
                    reviewerEmail = email,
                    reviewerName = currentUserName,
                    reviewText = text
                ))
                selectedBook = null
                viewModel.fetchBooks()
            },
            onDeleteReview = {},
            onDelete = {},
            onAddReply = { reviewKey, replyText ->
                repo.addReply(book.id, reviewKey, ReplyModel(
                    replierName = currentUserName,
                    replyText = replyText
                ))
            }
        )
    }

    Column(
        Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header
        Box(
            Modifier
                .fillMaxWidth()
                .background(primaryBlue, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp)
        ) {
            Column {
                Text("Community Library", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text("Discover books shared by others", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search books...", color = Color.White.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(painterResource(R.drawable.baseline_search_24), null, tint = Color.White) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        focusedBorderColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        cursorColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }

        val filtered = (books ?: emptyList()).filter {
            it.bookName.contains(searchQuery, ignoreCase = true) ||
                    it.author.contains(searchQuery, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (searchQuery.isEmpty()) "No books from others yet" else "No results found")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                item { Spacer(Modifier.height(8.dp)) }
                items(filtered) { book ->
                    BookCard(book = book, isOwner = false, onClick = { selectedBook = book })
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}