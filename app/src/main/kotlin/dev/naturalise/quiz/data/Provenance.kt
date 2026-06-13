package dev.naturalise.quiz.data

import kotlinx.serialization.Serializable

/**
 * Flattened mirror of the TS ProvenanceSchema in packages/core. For HUMAN items,
 * the meaningful fields are author/work/sourceUrl. For AI items, model/recipe.
 * Each field is nullable so the reveal screen can render whichever fields exist.
 */
@Serializable
data class Provenance(
    val kind: String,
    val author: String? = null,
    val work: String? = null,
    val sourceUrl: String? = null,
    val model: String? = null,
    val recipe: String? = null,
)
