package com.example.studenthub.view.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.studenthub.R
import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReviewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

fun experienceColor(exp: String): Color = when (exp) {
    "Recommended" -> Color(0xFF4CAF50)
    "Good"        -> Color(0xFF2196F3)
    "Okay"        -> Color(0xFFFF9800)
    "Bad"         -> Color(0xFFFF5722)
    "Awful"       -> Color(0xFFF44336)
    else          -> Color.Gray
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailDialog(
    book: BookModel, isOwner: Boolean, onDismiss: () -> Unit,
    onAddReview: (String) -> Unit, onDeleteReview: (String) -> Unit,
    onDelete: (BookModel) -> Unit, onAddReply: (String, String) -> Unit
) {
    val currentUserEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    var reviewText by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val expColor = experienceColor(book.experience)
    val context = LocalContext.current

    var uploaderImageUrl by remember { mutableStateOf("") }
    LaunchedEffect(book.userId) {
        FirebaseDatabase.getInstance().getReference("Students")
            .child(book.userId).child("profileImageUrl").get()
            .addOnSuccessListener { snap -> uploaderImageUrl = snap.getValue(String::class.java) ?: "" }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Book") },
            text = { Text("Are you sure you want to delete \"${book.bookName}\"?") },
            confirmButton = {
                Button(onClick = { showDeleteConfirm = false; onDelete(book) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Delete", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(book.bookName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 18.sp)
                if (isOwner) {
                    IconButton(onClick = {
                        context.startActivity(android.content.Intent(context, com.example.studenthub.view.BookActivity::class.java).putExtra("BOOK_ID", book.id))
                        onDismiss()
                    }) { Icon(painterResource(R.drawable.baseline_edit_24), "Edit", tint = Color(0xFF0052CC)) }
                    IconButton(onClick = { showDeleteConfirm = true }) { Icon(painterResource(R.drawable.baseline_delete_24), "Delete", tint = Color.Red) }
                }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {

                // ── Book cover: format-aware ──────────────────────────
                if (book.imageUri.isNotEmpty()) {
                    when {
                        book.imageUri.startsWith("http") -> {
                            AsyncImage(
                                model = book.imageUri, contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            val bitmap = remember(book.imageUri) {
                                try { val b = Base64.decode(book.imageUri, Base64.DEFAULT); BitmapFactory.decodeByteArray(b, 0, b.size) }
                                catch (_: Exception) { null }
                            }
                            bitmap?.let {
                                Image(bitmap = it.asImageBitmap(), null,
                                    Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Uploader avatar: format-aware ─────────────────────
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when {
                        uploaderImageUrl.startsWith("http") -> {
                            AsyncImage(
                                model = uploaderImageUrl, contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        uploaderImageUrl.isNotEmpty() -> {
                            val bitmap = remember(uploaderImageUrl) {
                                try { val b = Base64.decode(uploaderImageUrl, Base64.DEFAULT); BitmapFactory.decodeByteArray(b, 0, b.size) }
                                catch (_: Exception) { null }
                            }
                            if (bitmap != null) {
                                Image(bitmap = bitmap.asImageBitmap(), null, Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            } else { DefaultAvatar() }
                        }
                        else -> { DefaultAvatar() }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(book.uploaderName.ifEmpty { "Unknown" }, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Publisher", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("by ${book.author}", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = expColor.copy(alpha = 0.15f)) {
                    Text(book.experience, color = expColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(book.description, fontSize = 14.sp)
                Divider(Modifier.padding(vertical = 12.dp))
                Text("Reviews", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))

                if (book.reviews.isEmpty()) {
                    Text("No reviews yet.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    book.reviews.forEach { (reviewKey, review) ->
                        ReviewItem(
                            reviewKey = reviewKey, review = review, isOwner = isOwner,
                            canReply = review.reviewerEmail != currentUserEmail,
                            onDeleteReview = { onDeleteReview(reviewKey) },
                            onAddReply = { replyText -> onAddReply(reviewKey, replyText) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (!isOwner) {
                    Spacer(Modifier.height(12.dp))
                    Text("Add a Review", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(value = reviewText, onValueChange = { reviewText = it }, label = { Text("Write your review...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                }
            }
        },
        confirmButton = {
            if (!isOwner) { Button(onClick = { if (reviewText.isNotBlank()) onAddReview(reviewText) }, enabled = reviewText.isNotBlank()) { Text("Submit Review") } }
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun DefaultAvatar() {
    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE0E0E0)), contentAlignment = Alignment.Center) {
        Icon(painterResource(R.drawable.baseline_person_24), null, tint = Color.Gray, modifier = Modifier.size(22.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewItem(reviewKey: String, review: ReviewModel, isOwner: Boolean, canReply: Boolean, onDeleteReview: () -> Unit, onAddReply: (String) -> Unit) {
    var showReplyField by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(review.reviewerName.ifEmpty { review.reviewerEmail }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0052CC))
                    Text(review.reviewText, fontSize = 14.sp)
                }
                if (isOwner) {
                    IconButton(onClick = onDeleteReview, modifier = Modifier.size(32.dp)) {
                        Icon(painterResource(R.drawable.baseline_delete_24), null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (review.replies.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                review.replies.forEach { (_, reply) ->
                    Row(Modifier.padding(start = 12.dp, top = 4.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.width(2.dp).height(36.dp).background(Color(0xFF0052CC)))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(reply.replierName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                            Text(reply.replyText, fontSize = 13.sp)
                        }
                    }
                }
            }
            if (canReply) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = { showReplyField = !showReplyField }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                    Text("Reply", fontSize = 12.sp, color = Color(0xFF0052CC))
                }
                if (showReplyField) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = replyText, onValueChange = { replyText = it }, placeholder = { Text("Write a reply...", fontSize = 12.sp) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), singleLine = true)
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = { if (replyText.isNotBlank()) { onAddReply(replyText); replyText = ""; showReplyField = false } }) {
                            Icon(painterResource(R.drawable.baseline_arrow_forward_ios_24), null, tint = Color(0xFF0052CC))
                        }
                    }
                }
            }
        }
    }
}