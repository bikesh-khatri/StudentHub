package com.example.studenthub.view.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.studenthub.model.BookModel

@Composable
fun BookCard(book: BookModel, isOwner: Boolean, onClick: () -> Unit) {
    val expColor = experienceColor(book.experience)

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Card(shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.size(80.dp)) {
                if (book.imageUri.isNotEmpty()) {
                    when {
                        // New: Cloudinary URL
                        book.imageUri.startsWith("http") -> {
                            AsyncImage(
                                model = book.imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        // Old: Base64
                        else -> {
                            val bitmap = remember(book.imageUri) {
                                try {
                                    val bytes = Base64.decode(book.imageUri, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                } catch (_: Exception) { null }
                            }
                            if (bitmap != null) {
                                Image(bitmap = bitmap.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(book.bookName, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("by ${book.author}", fontSize = 13.sp, color = Color.Gray, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Text(book.description, fontSize = 12.sp, color = Color.DarkGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Surface(shape = RoundedCornerShape(20.dp), color = expColor.copy(alpha = 0.15f)) {
                        Text(book.experience, color = expColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                    if (!isOwner) { Text("${book.reviews.size} reviews", fontSize = 11.sp, color = Color.Gray) }
                }
            }
        }
    }
}