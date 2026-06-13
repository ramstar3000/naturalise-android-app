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

/**
 * Hard-mode heuristic. Longer passages tend to have subtler tells; AI items
 * with few flagged signals are also harder. This intentionally has no JSON
 * field so the existing dataset works without modification.
 */
fun Item.isHard(): Boolean {
    val long = bodyText.length >= 200
    val subtle = source == Source.AI && provenance.evidence.size <= 1
    return long || subtle
}
