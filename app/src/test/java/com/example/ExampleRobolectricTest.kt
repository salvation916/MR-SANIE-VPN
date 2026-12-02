package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.VlessConfig
import com.example.data.repository.VpnRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MR SANIE VPN", appName)
  }

  @Test
  fun `verify trial code format`() {
    val randomPart = VpnRepository.generateRandomAlphanumeric(14)
    val code = "TRIAL-$randomPart"
    assertTrue(code.startsWith("TRIAL-"))
    assertEquals(20, code.length) // "TRIAL-" is 6 chars + 14 chars = 20
  }

  @Test
  fun `verify vless parsing for cell c`() {
    val sampleUri = "vless://4a8e2b10-91c3-4d7a-80e2-63b7e8d02c41@102.165.34.12:443?encryption=none&security=tls&sni=cellc.co.za&type=ws&path=%2Fvless#CellC-Special"
    val config = VlessConfig.parseFromUri(sampleUri, "Cell C 🇿🇦")
    assertEquals("102.165.34.12", config.serverAddress)
    assertEquals(443, config.port)
    assertEquals("4a8e2b10-91c3-4d7a-80e2-63b7e8d02c41", config.uuid)
    assertEquals("cellc.co.za", config.sniHost)
    assertEquals("Cell C 🇿🇦", config.targetNetwork)
  }
}
