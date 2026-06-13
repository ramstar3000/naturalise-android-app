package dev.naturalise.quiz.data

import kotlinx.serialization.Serializable

/**
 * Flattened mirror of the TS ProvenanceSchema in packages/core. For HUMAN items,
 * the meaningful fields are author/work/sourceUrl. For AI items, model/recipe,
 * plus the optional dominantTellId + evidence used by the v0.3 reveal card.
 */
@Serializable
data class Provenance(
    val kind: String,
    val author: String? = null,
    val work: String? = null,
    val sourceUrl: String? = null,
    val model: String? = null,
    val recipe: String? = null,
    val dominantTellId: String? = null,
    val evidence: List<String> = emptyList(),
)
