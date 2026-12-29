package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.TicketMachineDatabase
import com.example.data.TokenEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: TicketMachineDatabase

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, TicketMachineDatabase::class.java)
      .allowMainThreadQueries()
      .build()
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun readAppNameFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PY Ticket Machine", appName)
  }

  @Test
  fun insertAndObserveIssuedTokenInRoom() = runTest {
    val dao = db.tokenDao()
    val entity = TokenEntity(
      tokenId = "PY-1000-ABC123",
      originCode = "PY23",
      originName = "Tun Razak Exchange",
      destinationCode = "PY41",
      destinationName = "Putrajaya Sentral",
      fareSen = 450,
      insertedSen = 500,
      changeSen = 50,
      issuedAtMillis = 1_798_455_000_000L,
    )

    dao.insertToken(entity)
    val stored = dao.observeAllTokens().first()

    assertEquals(1, stored.size)
    assertEquals("PY-1000-ABC123", stored.first().tokenId)
    assertEquals(450, stored.first().fareSen)
    assertEquals(50, stored.first().changeSen)

    dao.clearAll()
    assertTrue(dao.observeAllTokens().first().isEmpty())
  }
}
