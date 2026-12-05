package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalFileCampaignStorage
import com.example.data.PersistedCampaignState
import com.example.domain.ChronicleCategory
import com.example.domain.ChronicleEntryItem
import com.example.domain.CityControlStatus
import com.example.domain.GovernanceStats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalFileCampaignStorageTest {

  @Test
  fun localFileCampaignStorage_savesAndRestoresStateAndChronicle() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Clear any previous test files
    File(context.filesDir, "qarar_campaign_state.json").delete()
    File(context.filesDir, "qarar_chronicle_entries.json").delete()

    val storage = LocalFileCampaignStorage(context)

    val sampleStats = GovernanceStats(
      monthNumber = 5,
      monthLabel = "مايو 2026",
      treasuryMillions = 2400,
      stabilityPercent = 75,
      satisfactionPercent = 68,
    )
    val sampleState = PersistedCampaignState(
      campaignId = "camp_local_test_123",
      stats = sampleStats,
      pendingCrisisId = null,
      cityControllers = mapOf("sanaa" to CityControlStatus.STATE, "aden" to CityControlStatus.STATE),
      builtProjectKeys = listOf("hospital_sanaa", "port_aden"),
    )

    val saveResult = storage.updateCampaign("local_device", sampleState)
    assertTrue(saveResult.isSuccess)

    val entry = ChronicleEntryItem(
      id = "entry_1",
      monthNumber = 5,
      monthLabel = "مايو 2026",
      category = ChronicleCategory.DECISION,
      title = "قرار تنموي في عدن",
      summary = "بناء مرافق جديدة بالميناء",
      impactSummary = "+15% حركة تجارية",
    )
    val appendResult = storage.appendChronicle("local_device", "camp_local_test_123", entry)
    assertTrue(appendResult.isSuccess)

    // Recreate storage instance to verify cold-start load from phone disk
    val coldStorage = LocalFileCampaignStorage(context)
    val loadedState = coldStorage.observeLatestCampaign("local_device").first()
    assertNotNull(loadedState)
    assertEquals("camp_local_test_123", loadedState?.campaignId)
    assertEquals(5, loadedState?.stats?.monthNumber)
    assertEquals(2400, loadedState?.stats?.treasuryMillions)
    assertEquals(CityControlStatus.STATE, loadedState?.cityControllers?.get("sanaa"))
    assertTrue(loadedState?.builtProjectKeys?.contains("hospital_sanaa") == true)

    val loadedChronicles = coldStorage.observeChronicle("local_device", "camp_local_test_123").first()
    assertEquals(1, loadedChronicles.size)
    assertEquals("قرار تنموي في عدن", loadedChronicles.first().title)
  }
}
