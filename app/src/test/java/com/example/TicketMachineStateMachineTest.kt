package com.example

import com.example.domain.CancelReason
import com.example.domain.FareTable
import com.example.domain.KioskEvent
import com.example.domain.KioskState
import com.example.domain.TicketMachineStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketMachineStateMachineTest {

  private val origin = FareTable.defaultOrigin // PY23 Tun Razak Exchange
  private val destination = FareTable.stations.first { it.code == "PY41" } // 450 sen
  private val coin50 = FareTable.supportedCoins.first { it.valueSen == 50 }
  private val note1 = FareTable.supportedNotes.first { it.valueSen == 100 }
  private val note5 = FareTable.supportedNotes.first { it.valueSen == 500 }

  @Test
  fun fullFlow_overPayment_transitionsThroughAllStatesAndComputesChange() {
    // 1. Idle -> DestinationChosen
    val chosenResult = TicketMachineStateMachine.reduce(
      currentState = KioskState.Idle,
      event = KioskEvent.SelectDestination(origin, destination),
      nowMillis = 10_000L,
    )
    assertTrue(chosenResult.newState is KioskState.DestinationChosen)
    assertTrue(chosenResult.resetTimer)
    val chosen = chosenResult.newState as KioskState.DestinationChosen
    assertEquals(450, chosen.fareSen)

    // 2. DestinationChosen -> AwaitingPayment
    val awaitingResult = TicketMachineStateMachine.reduce(
      currentState = chosen,
      event = KioskEvent.ProceedToPayment,
      nowMillis = 11_000L,
    )
    assertTrue(awaitingResult.newState is KioskState.AwaitingPayment)
    assertTrue(awaitingResult.resetTimer)

    // 3. Insert RM 5 (500 sen for 450 sen fare -> 50 sen change)
    val paidResult = TicketMachineStateMachine.reduce(
      currentState = awaitingResult.newState,
      event = KioskEvent.InsertCash(note5),
      nowMillis = 12_000L,
    )
    val paidState = paidResult.newState as KioskState.AwaitingPayment
    assertEquals(500, paidState.insertedSen)

    // 4. ConfirmIssue -> Issuing
    val issuingResult = TicketMachineStateMachine.reduce(
      currentState = paidState,
      event = KioskEvent.ConfirmIssue,
      nowMillis = 13_000L,
      tokenIdFactory = { "PY-TEST-001" },
    )
    assertTrue(issuingResult.newState is KioskState.Issuing)
    val draft = issuingResult.tokenToIssue
    assertNotNull(draft)
    assertEquals("PY-TEST-001", draft?.tokenId)
    assertEquals(450, draft?.fareSen)
    assertEquals(500, draft?.insertedSen)
    assertEquals(50, draft?.changeSen)

    // 5. FinishIssuing -> Complete
    val completeResult = TicketMachineStateMachine.reduce(
      currentState = issuingResult.newState,
      event = KioskEvent.FinishIssuing(draft!!),
      nowMillis = 14_000L,
    )
    assertTrue(completeResult.newState is KioskState.Complete)
    assertEquals("PY-TEST-001", (completeResult.newState as KioskState.Complete).token.tokenId)

    // 6. AcknowledgeReset -> Idle
    val resetResult = TicketMachineStateMachine.reduce(
      currentState = completeResult.newState,
      event = KioskEvent.AcknowledgeReset,
    )
    assertEquals(KioskState.Idle, resetResult.newState)
  }

  @Test
  fun confirmIssue_onShortPayment_staysInAwaitingPaymentWithError() {
    val awaiting = KioskState.AwaitingPayment(
      origin = origin,
      destination = destination,
      fareSen = 450,
      insertedSen = 150,
      insertedItems = listOf(note1, coin50),
    )

    val result = TicketMachineStateMachine.reduce(
      currentState = awaiting,
      event = KioskEvent.ConfirmIssue,
    )

    assertTrue(result.newState is KioskState.AwaitingPayment)
    assertTrue(result.feedbackIsError)
    assertTrue(result.feedbackMessage?.contains("300 sen") == true)
  }

  @Test
  fun cancel_fromAwaitingPayment_refundsInsertedCash() {
    val awaiting = KioskState.AwaitingPayment(
      origin = origin,
      destination = destination,
      fareSen = 450,
      insertedSen = 250,
      insertedItems = listOf(note1, note1, coin50),
    )

    val result = TicketMachineStateMachine.reduce(
      currentState = awaiting,
      event = KioskEvent.Cancel,
    )

    val cancelled = result.newState as KioskState.Cancelled
    assertEquals(CancelReason.USER_CANCEL, cancelled.reason)
    assertEquals(250, cancelled.refundedSen)
    assertEquals(250, cancelled.refundBreakdown.sumOf { it.first.valueSen * it.second })
  }

  @Test
  fun timeout_fromAwaitingPayment_refundsInsertedCashWithTimeoutReason() {
    val awaiting = KioskState.AwaitingPayment(
      origin = origin,
      destination = destination,
      fareSen = 450,
      insertedSen = 500,
      insertedItems = listOf(note5),
    )

    val result = TicketMachineStateMachine.reduce(
      currentState = awaiting,
      event = KioskEvent.Timeout,
    )

    val cancelled = result.newState as KioskState.Cancelled
    assertEquals(CancelReason.TIMEOUT, cancelled.reason)
    assertEquals(500, cancelled.refundedSen)
  }
}
