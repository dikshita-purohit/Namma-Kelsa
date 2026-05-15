package com.example.mindmatrixnammakelsa.data.model

data class Inquiry(
    val id: String = "",
    val workerUid: String = "",
    val homeownerUid: String = "",
    val homeownerName: String = "",
    val homeownerPhone: String = "",
    val message: String = "",
    val status: InquiryStatus = InquiryStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)

enum class InquiryStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    COMPLETED
}
