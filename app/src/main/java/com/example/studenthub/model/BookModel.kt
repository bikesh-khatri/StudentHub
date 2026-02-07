package com.example.studenthub.model

data class ReviewModel(
    val reviewerEmail: String = "",
    val reviewerName: String = "",
    val reviewText: String = "",
    val replies: Map<String, ReplyModel> = emptyMap()
)

data class ReplyModel(
    val replierName: String = "",
    val replyText: String = ""
)

data class BookModel(
    val id: String = "",
    val userId: String = "",
    val uploaderName: String = "",
    val bookName: String = "",
    val author: String = "",
    val description: String = "",
    val experience: String = "Good",
    val imageUri: String = "",
    val reviews: Map<String, ReviewModel> = emptyMap()
) {
    fun toMap(): MutableMap<String, Any> {
        return mutableMapOf(
            "id" to id,
            "userId" to userId,
            "uploaderName" to uploaderName,
            "bookName" to bookName,
            "author" to author,
            "description" to description,
            "experience" to experience,
            "imageUri" to imageUri,
            "reviews" to reviews
        )
    }
}