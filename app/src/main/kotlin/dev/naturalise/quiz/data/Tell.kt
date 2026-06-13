package dev.naturalise.quiz.data

import kotlinx.serialization.Serializable

@Serializable
data class Tell(
    val id: String,
    val name: String,
    val oneLiner: String,
    val whatToLookFor: String,
    val evidenceCues: List<String> = emptyList(),
    val beforeExample: String,
    val afterExample: String,
)
