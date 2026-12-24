package com.example.data.repository

import android.util.Log
import com.example.data.model.PracticeQuizResult
import com.example.data.model.PreClassWarmupResult
import com.example.data.model.QuizQuestion
import com.example.data.model.StudySummaryResult
import com.example.data.model.WarmupQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiStudyRepository {

    companion object {
        private const val TAG = "AiStudyRepo"
        private const val MODEL_NAME = "gemini-3.8-flash"
        private const val TIMEOUT_MS = 60_000L
    }

    private val summarySchema = Schema.obj(
        properties = mapOf(
            "overview" to Schema.string(description = "A concise 2-3 sentence overview of the lesson"),
            "bulletPoints" to Schema.array(
                items = Schema.string(),
                description = "5 to 7 scannable revision bullet points"
            ),
            "keyTakeaways" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 core formulas, definitions, or key takeaways"
            )
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear multiple-choice question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0-3) of the correct option"),
                        "explanation" to Schema.string(description = "Concise explanation of why the correct option is right")
                    )
                ),
                description = "Exactly 5 multiple-choice practice questions"
            )
        )
    )

    private val warmupSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Pre-class readiness question"),
                        "focusArea" to Schema.string(description = "Short 2-4 word prerequisite concept label"),
                        "sampleAnswer" to Schema.string(description = "Brief 1-2 sentence expected answer or hint")
                    )
                ),
                description = "Exactly 3 pre-class readiness questions"
            )
        )
    )

    private val summaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = summarySchema
            }
        )
    }

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    private val warmupModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = warmupSchema
            }
        )
    }

    private fun buildContextPrompt(
        subject: String,
        topic: String,
        agenda: String,
        notes: String
    ): String = buildString {
        appendLine("Subject: $subject")
        appendLine("Topic: $topic")
        if (agenda.isNotBlank()) {
            appendLine("Lesson Agenda: $agenda")
        }
        if (notes.isNotBlank()) {
            appendLine("Class Notes / Transcript:")
            appendLine(notes.take(6000))
        }
    }

    suspend fun generateStructuredSummary(
        subject: String,
        topic: String,
        agenda: String,
        notes: String
    ): Result<StudySummaryResult> {
        return try {
            val prompt = buildString {
                appendLine("You are an expert educational study guide creator.")
                appendLine("Generate a structured, scannable revision summary for a student based on the following class session:")
                appendLine(buildContextPrompt(subject, topic, agenda, notes))
            }
            val response = withTimeout(TIMEOUT_MS) {
                summaryModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI returned an empty summary."))
            val json = JSONObject(jsonText)
            val overview = json.optString("overview", "")
            val bulletsArray = json.optJSONArray("bulletPoints")
            val bullets = if (bulletsArray != null) {
                (0 until bulletsArray.length()).mapNotNull { idx ->
                    bulletsArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else emptyList()
            val takeawaysArray = json.optJSONArray("keyTakeaways")
            val takeaways = if (takeawaysArray != null) {
                (0 until takeawaysArray.length()).mapNotNull { idx ->
                    takeawaysArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else emptyList()
            Result.success(StudySummaryResult(overview = overview, bulletPoints = bullets, keyTakeaways = takeaways))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured summary timed out", e)
            Result.failure(Exception("Summary generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate structured summary", e)
            Result.failure(e)
        }
    }

    suspend fun generatePracticeQuiz(
        subject: String,
        topic: String,
        agenda: String,
        notes: String
    ): Result<PracticeQuizResult> {
        return try {
            val prompt = buildString {
                appendLine("You are an expert educator.")
                appendLine("Generate a 5-question multiple-choice practice quiz (4 options each, correctIndex 0-3, concise explanation) based on:")
                appendLine(buildContextPrompt(subject, topic, agenda, notes))
            }
            val response = withTimeout(TIMEOUT_MS) {
                quizModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI returned an empty quiz."))
            val json = JSONObject(jsonText)
            val arr = json.optJSONArray("questions")
                ?: return Result.failure(IllegalStateException("Quiz questions missing from AI response."))
            val questions = (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val q = obj.optString("question")
                val optsArr = obj.optJSONArray("options")
                val opts = if (optsArr != null) {
                    (0 until optsArr.length()).map { optsArr.optString(it) }
                } else emptyList()
                val correct = obj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
                val explanation = obj.optString("explanation")
                if (q.isNotBlank() && opts.size >= 2) {
                    QuizQuestion(question = q, options = opts, correctIndex = correct, explanation = explanation)
                } else null
            }
            if (questions.isEmpty()) {
                return Result.failure(IllegalStateException("Could not parse quiz questions."))
            }
            Result.success(PracticeQuizResult(questions = questions.take(5)))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Practice quiz timed out", e)
            Result.failure(Exception("Quiz generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate practice quiz", e)
            Result.failure(e)
        }
    }

    suspend fun generatePreClassWarmup(
        subject: String,
        topic: String,
        agenda: String,
        notes: String
    ): Result<PreClassWarmupResult> {
        return try {
            val prompt = buildString {
                appendLine("You are an expert tutor preparing a student right before joining a live class.")
                appendLine("Generate 3 quick pre-class readiness warm-up questions based on:")
                appendLine(buildContextPrompt(subject, topic, agenda, notes))
            }
            val response = withTimeout(TIMEOUT_MS) {
                warmupModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI returned an empty warm-up."))
            val json = JSONObject(jsonText)
            val arr = json.optJSONArray("questions")
                ?: return Result.failure(IllegalStateException("Warm-up questions missing from AI response."))
            val questions = (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val q = obj.optString("question")
                val focus = obj.optString("focusArea")
                val sample = obj.optString("sampleAnswer")
                if (q.isNotBlank()) {
                    WarmupQuestion(question = q, focusArea = focus, sampleAnswer = sample)
                } else null
            }
            if (questions.isEmpty()) {
                return Result.failure(IllegalStateException("Could not parse warm-up questions."))
            }
            Result.success(PreClassWarmupResult(questions = questions.take(3)))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Pre-class warm-up timed out", e)
            Result.failure(Exception("Warm-up generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate pre-class warm-up", e)
            Result.failure(e)
        }
    }
}
