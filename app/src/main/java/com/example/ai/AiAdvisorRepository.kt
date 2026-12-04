package com.example.ai

import android.util.Log
import com.example.domain.GovernanceStats
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiAdvisorRepository"

data class DecisionEvaluationResult(
  val summary: String,
  val treasuryDeltaMillions: Int,
  val spentMillions: Int,
  val earnedMillions: Int,
  val lostMillions: Int,
  val peaceDelta: Int,
  val militaryDelta: Int,
  val stabilityDelta: Int,
  val satisfactionDelta: Int,
  val electricityDelta: Int,
  val waterDelta: Int,
  val securityDelta: Int,
)

class AiAdvisorRepository {

  private val advisorModel by lazy {
    Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
  }

  private val decisionSchema =
    Schema.obj(
      properties =
        mapOf(
          "summary" to Schema.string(description = "Arabic summary of the decision consequences in 2-3 sentences"),
          "treasuryDeltaMillions" to Schema.integer(description = "Net change to treasury in millions (-500 to +500)"),
          "spentMillions" to Schema.integer(description = "Amount spent in millions (0 to 500)"),
          "earnedMillions" to Schema.integer(description = "Amount earned in millions (0 to 500)"),
          "lostMillions" to Schema.integer(description = "Amount lost in millions (0 to 400)"),
          "peaceDelta" to Schema.integer(description = "Change in peace percentage (-20 to +20)"),
          "militaryDelta" to Schema.integer(description = "Change in military readiness (-20 to +20)"),
          "stabilityDelta" to Schema.integer(description = "Change in stability (-20 to +20)"),
          "satisfactionDelta" to Schema.integer(description = "Change in public satisfaction (-20 to +20)"),
          "electricityDelta" to Schema.integer(description = "Change in electricity coverage (-15 to +15)"),
          "waterDelta" to Schema.integer(description = "Change in water coverage (-15 to +15)"),
          "securityDelta" to Schema.integer(description = "Change in security (-15 to +15)"),
        )
    )

  private val decisionModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = decisionSchema
        },
    )
  }

  fun askAdvisorStream(
    question: String,
    stats: GovernanceStats,
    controlledCitiesCount: Int = 4,
  ): Flow<String> = flow {
    val prompt =
      """
      أنت مستشار رئاسي استراتيجي في لعبة محاكاة حكم الجمهورية اليمنية «القرار الأخير».
      الوضع الحالي للدولة (${stats.monthLabel}):
      - الخزينة: ${stats.treasuryMillions} مليون | المحاور الخاضعة للدولة: $controlledCitiesCount من 7
      - الاستقرار: ${stats.stabilityPercent}% | رضا الشعب: ${stats.satisfactionPercent}%
      - السلام: ${stats.peacePercent}% | الجاهزية العسكرية: ${stats.militaryReadinessPercent}%
      - الكهرباء: ${stats.electricityPercent}% | المياه: ${stats.waterPercent}% | الأمن: ${stats.securityPercent}%
      
      أجب عن سؤال الرئيس التالي باللغة العربية الواضحة وبأسلوب عملي موجز (3 إلى 5 نقاط أو فقرة مركزة):
      "$question"
      """.trimIndent()

    val accumulated = StringBuilder()
    withTimeout(60_000L) {
      advisorModel.generateContentStream(prompt).collect { chunk ->
        val piece = chunk.text.orEmpty()
        if (piece.isNotEmpty()) {
          accumulated.append(piece)
          emit(accumulated.toString())
        }
      }
    }
    if (accumulated.isBlank()) {
      throw IllegalStateException("لم يُرجع الذكاء الاصطناعي أي نص.")
    }
  }

  suspend fun evaluateDecision(
    decisionText: String,
    stats: GovernanceStats,
    controlledCitiesCount: Int = 4,
  ): DecisionEvaluationResult {
    val prompt =
      """
      أنت محرك تقييم القرارات الرئاسية في لعبة «القرار الأخير» (الجمهورية اليمنية).
      المؤشرات الحالية (${stats.monthLabel}):
      - الخزينة: ${stats.treasuryMillions} مليون | المحاور الخاضعة للدولة: $controlledCitiesCount من 7
      - الاستقرار: ${stats.stabilityPercent}% | رضا الشعب: ${stats.satisfactionPercent}%
      - السلام: ${stats.peacePercent}% | الجاهزية العسكرية: ${stats.militaryReadinessPercent}%
      - الكهرباء: ${stats.electricityPercent}% | المياه: ${stats.waterPercent}% | الأمن: ${stats.securityPercent}%
      
      كتب الرئيس هذا القرار:
      "$decisionText"
      
      قيّم تأثير هذا القرار واقعياً بالأرقام ضمن النطاقات المحددة، واكتب ملخصاً موجزاً بالعربية للنتائج.
      """.trimIndent()

    return try {
      val response =
        withTimeout(60_000L) {
          decisionModel.generateContent(prompt)
        }
      val jsonText = response.text ?: throw IllegalStateException("استجابة فارغة من النموذج.")
      val json = JSONObject(jsonText)
      DecisionEvaluationResult(
        summary = json.getString("summary"),
        treasuryDeltaMillions = json.optInt("treasuryDeltaMillions", 0).coerceIn(-500, 500),
        spentMillions = json.optInt("spentMillions", 0).coerceIn(0, 500),
        earnedMillions = json.optInt("earnedMillions", 0).coerceIn(0, 500),
        lostMillions = json.optInt("lostMillions", 0).coerceIn(0, 400),
        peaceDelta = json.optInt("peaceDelta", 0).coerceIn(-20, 20),
        militaryDelta = json.optInt("militaryDelta", 0).coerceIn(-20, 20),
        stabilityDelta = json.optInt("stabilityDelta", 0).coerceIn(-20, 20),
        satisfactionDelta = json.optInt("satisfactionDelta", 0).coerceIn(-20, 20),
        electricityDelta = json.optInt("electricityDelta", 0).coerceIn(-15, 15),
        waterDelta = json.optInt("waterDelta", 0).coerceIn(-15, 15),
        securityDelta = json.optInt("securityDelta", 0).coerceIn(-15, 15),
      )
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Decision evaluation timed out", e)
      throw e
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Decision evaluation failed", e)
      throw e
    }
  }
}
