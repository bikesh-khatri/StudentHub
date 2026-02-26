package com.example.studenthub.view.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.studenthub.R
import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReplyModel
import com.example.studenthub.repository.StudentRepoImpl
import com.example.studenthub.view.BookActivity
import com.example.studenthub.view.components.BookCard
import com.example.studenthub.view.components.BookDetailDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

@Composable
fun MyBooksScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val repo = remember { StudentRepoImpl() }
    var selectedBook by remember { mutableStateOf<BookModel?>(null) }
    var myBooks by remember { mutableStateOf<List<BookModel>>(emptyList()) }
    val primaryBlue = Color(0xFF0052CC)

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

    LaunchedEffect(Unit) {
        repo.getMyBooks { myBooks = it ?: emptyList() }
    }

    selectedBook?.let { book ->
        BookDetailDialog(
            book = book,
            isOwner = true,
            onDismiss = { selectedBook = null },
            onAddReview = {},
            onDeleteReview = { key ->
                repo.deleteReview(book.id, key)
                repo.getMyBooks { myBooks = it ?: emptyList() }
                selectedBook = null
            },
            onDelete = { b ->
                repo.deleteBook(b.id) { success, _ ->
                    if (success) {
                        myBooks = myBooks.filter { it.id != b.id }
                        Toast.makeText(context, "Book deleted", Toast.LENGTH_SHORT).show()
                    }
                }
                selectedBook = null
            },
            onAddReply = { reviewKey, replyText ->
                repo.addReply(book.id, reviewKey, ReplyModel(
                    replierName = currentUserName,
                    replyText = replyText
                ))
            }
        )
    }

    Box(
        Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(primaryBlue, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp)
            ) {
                Column {
                    Text("My Books", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                    Text("Books you've shared", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }

            if (myBooks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No books added yet. Tap + to add!")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    item { Spacer(Modifier.height(8.dp)) }
                    items(myBooks) { book ->
                        BookCard(book = book, isOwner = true, onClick = { selectedBook = book })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { context.startActivity(Intent(context, BookActivity::class.java)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = primaryBlue
        ) {
            Icon(painterResource(R.drawable.baseline_add_24), "Add", tint = Color.White)
        }
    }
}