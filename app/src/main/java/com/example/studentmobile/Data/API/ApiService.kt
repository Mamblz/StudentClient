// Data/API/ApiService.kt
package com.example.studentmobile.Data.API

import com.example.studentmobile.Data.Model.*
import com.google.gson.annotations.SerializedName
import retrofit2.http.*

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): User

    @GET("courses")
    suspend fun getCourses(): List<Course>

    @GET("courses/group/{groupId}")
    suspend fun getCoursesByGroup(@Path("groupId") groupId: Int): List<Course>

    @GET("courses/student/{studentId}")
    suspend fun getCoursesByStudent(@Path("studentId") studentId: Int): List<Course>

    @GET("courses/{courseId}/assignments")
    suspend fun getAssignmentsByCourse(@Path("courseId") courseId: Int): List<Assignment>

    @GET("students/{studentId}/submissions")
    suspend fun getSubmissionsByStudent(@Path("studentId") studentId: Int): List<Submission>

    @GET("modules/{moduleId}/lessons")
    suspend fun getLessonsByModule(@Path("moduleId") moduleId: Int): List<Lesson>

    @GET("students/{studentId}/lesson-progress")
    suspend fun getLessonProgressByStudent(@Path("studentId") studentId: Int): List<LessonProgress>

    @GET("users/{userId}/notifications")
    suspend fun getNotificationsByUser(@Path("userId") userId: Int): List<Notification>

    @GET("users/{userId}/messages")
    suspend fun getMessagesByUser(@Path("userId") userId: Int): List<Message>

    @GET("users/{userId}/conversations")
    suspend fun getUserConversations(@Path("userId") userId: Int): List<ConversationResponse>

    @GET("messages/conversation/{user1Id}/{user2Id}")
    suspend fun getConversation(
        @Path("user1Id") user1Id: Int,
        @Path("user2Id") user2Id: Int
    ): List<Message>

    @GET("courses/{courseId}/modules")
    suspend fun getModulesByCourse(@Path("courseId") courseId: Int): List<Module>

    @POST("messages")
    suspend fun sendMessage(@Body message: MessageRequest): Message
    @POST("submissions")
    suspend fun createSubmission(@Body submission: SubmissionRequest): Submission
    @GET("assignments/{assignmentId}/questions")
    suspend fun getQuestionsByAssignment(@Path("assignmentId") assignmentId: Int): List<Question>

    @PUT("submissions")
    suspend fun updateSubmission(@Body submission: SubmissionRequest): Submission
    @PUT("messages/conversation/{userId}/{otherUserId}/read")
    suspend fun markConversationAsRead(
        @Path("userId") userId: Int,
        @Path("otherUserId") otherUserId: Int
    )

    @POST("progress")
    suspend fun updateLessonProgress(@Body progress: LessonProgress): LessonProgress

}

data class ConversationResponse(
    val user: User,
    val lastMessage: Message?,
    val unreadCount: Int
)

data class MessageRequest(
    val senderId: Int,
    val recipientId: Int,
    @SerializedName("message1")
    val message: String
)

data class SubmissionRequest(
    val id: Int = 0,
    val studentId: Int,
    val assignmentId: Int,
    val answer: String
)