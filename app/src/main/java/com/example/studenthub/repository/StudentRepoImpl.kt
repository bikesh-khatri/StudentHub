package com.example.studenthub.repository

import com.example.studenthub.model.BookModel
import com.example.studenthub.model.ReplyModel
import com.example.studenthub.model.ReviewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class StudentRepoImpl : StudentRepo {
    private val database = FirebaseDatabase.getInstance()
    private val bookRef = database.getReference("books")
    private val userRef = database.getReference("Students")
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun addBook(model: BookModel, callback: (Boolean, String) -> Unit) {
        // Fetch current user's name first
        userRef.child(currentUserId).get().addOnSuccessListener { snapshot ->
            val firstName = snapshot.child("firstName").getValue(String::class.java) ?: ""
            val lastName = snapshot.child("lastName").getValue(String::class.java) ?: ""
            val fullName = "$firstName $lastName".trim()

            val id = if (model.id.isEmpty()) bookRef.push().key ?: "" else model.id
            val finalModel = model.copy(
                id = id,
                userId = currentUserId,
                uploaderName = fullName
            )
            bookRef.child(id).updateChildren(finalModel.toMap()).addOnCompleteListener {
                callback(it.isSuccessful, if (it.isSuccessful) "Saved" else "Failed")
            }
        }.addOnFailureListener {
            callback(false, "Failed to fetch user info")
        }
    }

    override fun getAllBooks(callback: (List<BookModel>?) -> Unit) {
        bookRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(BookModel::class.java) }
                callback(list.filter { it.userId != currentUserId })
            }
            override fun onCancelled(error: DatabaseError) { callback(null) }
        })
    }

    override fun getMyBooks(callback: (List<BookModel>?) -> Unit) {
        bookRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(BookModel::class.java) }
                callback(list.filter { it.userId == currentUserId })
            }
            override fun onCancelled(error: DatabaseError) { callback(null) }
        })
    }

    override fun deleteBook(id: String, callback: (Boolean, String) -> Unit) {
        bookRef.child(id).removeValue().addOnCompleteListener {
            callback(it.isSuccessful, if (it.isSuccessful) "Deleted" else "Error")
        }
    }

    override fun addReview(bookId: String, review: ReviewModel) {
        bookRef.child(bookId).child("reviews").push().setValue(review)
    }

    override fun deleteReview(bookId: String, reviewKey: String) {
        bookRef.child(bookId).child("reviews").child(reviewKey).removeValue()
    }

    override fun addReply(bookId: String, reviewKey: String, reply: ReplyModel) {
        bookRef.child(bookId).child("reviews").child(reviewKey).child("replies").push().setValue(reply)
    }
}