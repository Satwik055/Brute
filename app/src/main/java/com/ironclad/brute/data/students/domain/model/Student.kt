package com.ironclad.brute.data.students.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Student(
    val id: Int,
    val password: String? = null,
    val phone: String? = null,
    val category:String? = null,
    val email: String? = null,
    val roll: String? = null,
    val address: String? = null,
    val session: String? = null,
    val dob: String? = null,
    val gender: String? = null,
    @SerialName("father_name")
    val fatherName: String? = null,
    @SerialName("mother_name")
    val motherName: String? = null,
    @SerialName("student_id")
    val studentId: String? = null,
    @SerialName("student_name")
    val studentName: String?  = null,
    @SerialName("student_type")
    val studentType: String? = null,
    @SerialName("enrollment_no")
    val enrollmentNo: String? = null,
    @SerialName("admission_date")
    val admissionDate: String? = null,
    @SerialName("time_taken")
    val timeTaken: String? = null,
)