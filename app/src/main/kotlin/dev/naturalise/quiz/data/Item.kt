package dev.naturalise.quiz.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Source {
    @SerialName("human") HUMAN,
    @SerialName("ai") AI,
}

@Serializable
data class Item(
    val id: String,
    val topic: String,
    val bodyText: String,
    val source: Source,
    val provenance: Provenance,
)
