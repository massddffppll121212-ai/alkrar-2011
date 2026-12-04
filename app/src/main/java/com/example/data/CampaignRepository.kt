package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.ChronicleEntryItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface CampaignStorage {
  fun observeLatestCampaign(userId: String): Flow<PersistedCampaignState?>
  fun observeChronicle(userId: String, campaignId: String): Flow<List<ChronicleEntryItem>>
  suspend fun createCampaign(userId: String, state: PersistedCampaignState): Result<Unit>
  suspend fun updateCampaign(userId: String, state: PersistedCampaignState): Result<Unit>
  suspend fun appendChronicle(
    userId: String,
    campaignId: String,
    entry: ChronicleEntryItem,
  ): Result<Unit>
}

class FirestoreCampaignRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) : CampaignStorage {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل الوصول إلى الحفظ السحابي.")

  override fun observeLatestCampaign(userId: String): Flow<PersistedCampaignState?> = flow {
    require(userId.isNotBlank()) { "User ID must not be blank" }
    val path = "users/$userId/campaigns"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("campaigns")
        .snapshots()
        .map { snapshot ->
          val docs =
            snapshot.toObjects(
              CampaignDocument::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          val activeDoc =
            docs
              .filter { it.campaignStatus == "ACTIVE" }
              .maxByOrNull { it.createdAt ?: Timestamp(0, 0) }
          val chosen =
            activeDoc ?: docs.maxByOrNull { it.createdAt ?: Timestamp(0, 0) }
          chosen?.toPersistedState()
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  override fun observeChronicle(userId: String, campaignId: String): Flow<List<ChronicleEntryItem>> =
    flow {
      require(userId.isNotBlank() && campaignId.isNotBlank()) {
        "User ID and Campaign ID must not be blank"
      }
      val path = "users/$userId/campaigns/$campaignId/chronicle"
      emitAll(
        db.collection("users")
          .document(userId)
          .collection("campaigns")
          .document(campaignId)
          .collection("chronicle")
          .snapshots()
          .map { snapshot ->
            snapshot
              .toObjects(
                ChronicleEntryDocument::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )
              .sortedWith(
                compareByDescending<ChronicleEntryDocument> { it.monthNumber }
                  .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
              )
              .map { it.toDomainItem() }
          }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == userId) {
              handleFirestoreError(exceptionToLog, OperationType.LIST, path)
            }
            throw error
          }
      )
    }

  override suspend fun createCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> {
    var docPath = "users/$userId/campaigns/${state.campaignId}"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "تغير المستخدم المسجّل؛ تم رفض العملية." }
      require(state.campaignId.isNotBlank()) { "Campaign ID must not be blank" }
      val docRef =
        db.collection("users").document(uid).collection("campaigns").document(state.campaignId)
      docPath = docRef.path
      docRef.set(state.toCreatePayload(uid)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  override suspend fun updateCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> {
    var docPath = "users/$userId/campaigns/${state.campaignId}"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "تغير المستخدم المسجّل؛ تم رفض العملية." }
      require(state.campaignId.isNotBlank()) { "Campaign ID must not be blank" }
      val docRef =
        db.collection("users").document(uid).collection("campaigns").document(state.campaignId)
      docPath = docRef.path
      docRef.update(state.toUpdatePayload()).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  override suspend fun appendChronicle(
    userId: String,
    campaignId: String,
    entry: ChronicleEntryItem,
  ): Result<Unit> {
    var docPath = "users/$userId/campaigns/$campaignId/chronicle/${entry.id}"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "تغير المستخدم المسجّل؛ تم رفض العملية." }
      require(campaignId.isNotBlank() && entry.id.isNotBlank()) {
        "Campaign ID and Entry ID must not be blank"
      }
      val docRef =
        db.collection("users")
          .document(uid)
          .collection("campaigns")
          .document(campaignId)
          .collection("chronicle")
          .document(entry.id)
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "campaignId" to campaignId,
          "monthNumber" to entry.monthNumber.toLong().coerceIn(1L, 120L),
          "monthLabel" to entry.monthLabel.take(60),
          "category" to entry.category.name,
          "title" to entry.title.take(120),
          "summary" to entry.summary.take(500),
          "impactSummary" to entry.impactSummary.take(300),
          "createdAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }
}

class InMemoryCampaignStorage(
  initialCampaign: PersistedCampaignState? = null,
) : CampaignStorage {
  private val campaignFlow = MutableStateFlow(initialCampaign)
  private val chroniclesFlow = MutableStateFlow<Map<String, List<ChronicleEntryItem>>>(emptyMap())

  override fun observeLatestCampaign(userId: String): Flow<PersistedCampaignState?> = campaignFlow

  override fun observeChronicle(userId: String, campaignId: String): Flow<List<ChronicleEntryItem>> =
    chroniclesFlow.map { map -> map[campaignId].orEmpty() }

  override suspend fun createCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> {
    campaignFlow.value = state
    return Result.success(Unit)
  }

  override suspend fun updateCampaign(
    userId: String,
    state: PersistedCampaignState,
  ): Result<Unit> {
    campaignFlow.value = state
    return Result.success(Unit)
  }

  override suspend fun appendChronicle(
    userId: String,
    campaignId: String,
    entry: ChronicleEntryItem,
  ): Result<Unit> {
    val current = chroniclesFlow.value[campaignId].orEmpty()
    chroniclesFlow.value =
      chroniclesFlow.value + (campaignId to (listOf(entry) + current))
    return Result.success(Unit)
  }
}
