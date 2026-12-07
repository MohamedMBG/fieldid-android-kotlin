package com.mohamedmbg.fieldid.domain

data class EnrollmentDraft(
    val fullName: String = "",
    val dateOfBirth: String = "",
    val documentType: DocumentType? = null,
    val documentReference: String = "",
){
    val isBlank get() = this == EnrollmentDraft()
}