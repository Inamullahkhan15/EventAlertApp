package com.codealpha.eventalert

data class Event(
	val id: String = "",
	val title: String = "",
	val description: String = "",
	val timestampUtcMillis: Long = 0L,
	val category: Category = Category.NOTICES
)

enum class Category { SEMINARS, EXAMS, FESTS, NOTICES }