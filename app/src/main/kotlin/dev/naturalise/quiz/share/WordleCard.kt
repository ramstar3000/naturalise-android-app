package dev.naturalise.quiz.share

import android.content.Context
import android.content.Intent

/**
 * Builds a shareable Wordle-style text summary for the day's Naturalise daily.
 * Designed to be pasted into WhatsApp / iMessage / Twitter without losing
 * shape on any client.
 */
object WordleCard {

    private const val CORRECT = "🟩" // green square
    private const val WRONG = "🟥"  // red square

    fun renderText(
        date: String,
        score: Int,
        correctness: List<Boolean>,
    ): String {
        val grid = correctness.joinToString("") { if (it) CORRECT else WRONG }
        val gotCount = correctness.count { it }
        return buildString {
            appendLine("Naturalise · $date")
            appendLine("$score pts · $gotCount/${correctness.size}")
            appendLine(grid)
            append("Spot the AI: naturalise.app")
        }
    }

    fun share(context: Context, date: String, score: Int, correctness: List<Boolean>) {
        val text = renderText(date, score, correctness)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share your Naturalise").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
