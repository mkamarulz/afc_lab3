package com.example

import com.example.domain.FareTable
import com.example.domain.PaymentCalculator
import com.example.domain.PaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentCalculatorTest {

  @Test
  fun exactPayment_singleNote_returnsZeroChangeAndSufficient() {
    val result = PaymentCalculator.evaluate(fareSen = 100, insertedSen = 100)

    assertEquals(PaymentStatus.EXACT, result.status)
    assertTrue(result.isSufficient)
    assertEquals(0, result.remainingSen)
    assertEquals(0, result.changeSen)
    assertTrue(result.changeBreakdown.isEmpty())
  }

  @Test
  fun exactPayment_mixedNotesAndCoins_returnsExact() {
    // RM 4.50 = 450 sen inserted as RM 1 + RM 1 + RM 1 + RM 1 + 50 sen
    val insertedSen = 100 + 100 + 100 + 100 + 50
    val result = PaymentCalculator.evaluate(fareSen = 450, insertedSen = insertedSen)

    assertEquals(PaymentStatus.EXACT, result.status)
    assertTrue(result.isSufficient)
    assertEquals(0, result.remainingSen)
    assertEquals(0, result.changeSen)
    assertTrue(result.changeBreakdown.isEmpty())
  }

  @Test
  fun overPayment_returnsExactChangeAndGreedyBreakdown() {
    // Fare: 330 sen (RM 3.30), Inserted: 1000 sen (RM 10.00), Change: 670 sen (RM 6.70)
    // Breakdown: 1x RM 5 (500) + 1x RM 1 (100) + 1x 50 sen + 1x 20 sen
    val result = PaymentCalculator.evaluate(fareSen = 330, insertedSen = 1000)

    assertEquals(PaymentStatus.OVER, result.status)
    assertTrue(result.isSufficient)
    assertEquals(0, result.remainingSen)
    assertEquals(670, result.changeSen)

    val mapped = result.changeBreakdown.associate { it.first.valueSen to it.second }
    assertEquals(mapOf(500 to 1, 100 to 1, 50 to 1, 20 to 1), mapped)
    assertEquals(670, result.changeBreakdown.sumOf { it.first.valueSen * it.second })
  }

  @Test
  fun overPayment_smallCoinExcess_returnsSingleCoinChange() {
    // Fare: 120 sen (RM 1.20), Inserted: 150 sen (RM 1 + 50 sen), Change: 30 sen (20 + 10 sen)
    val result = PaymentCalculator.evaluate(fareSen = 120, insertedSen = 150)

    assertEquals(PaymentStatus.OVER, result.status)
    assertEquals(30, result.changeSen)
    val mapped = result.changeBreakdown.associate { it.first.valueSen to it.second }
    assertEquals(mapOf(20 to 1, 10 to 1), mapped)
  }

  @Test
  fun shortPayment_zeroInserted_returnsFullFareRemainingAndNotSufficient() {
    val result = PaymentCalculator.evaluate(fareSen = 240, insertedSen = 0)

    assertEquals(PaymentStatus.SHORT, result.status)
    assertFalse(result.isSufficient)
    assertEquals(240, result.remainingSen)
    assertEquals(0, result.changeSen)
    assertTrue(result.changeBreakdown.isEmpty())
  }

  @Test
  fun shortPayment_partialInserted_returnsAccurateRemainingSen() {
    // Fare: 450 sen (RM 4.50), Inserted: 200 sen (RM 2.00), Remaining: 250 sen (RM 2.50)
    val result = PaymentCalculator.evaluate(fareSen = 450, insertedSen = 200)

    assertEquals(PaymentStatus.SHORT, result.status)
    assertFalse(result.isSufficient)
    assertEquals(250, result.remainingSen)
    assertEquals(0, result.changeSen)
    assertTrue(result.changeBreakdown.isEmpty())
  }

  @Test
  fun shortPayment_tenSenShort_stillNotSufficient() {
    val result = PaymentCalculator.evaluate(fareSen = 180, insertedSen = 170)

    assertEquals(PaymentStatus.SHORT, result.status)
    assertFalse(result.isSufficient)
    assertEquals(10, result.remainingSen)
    assertEquals(0, result.changeSen)
  }

  @Test(expected = IllegalArgumentException::class)
  fun evaluate_zeroFare_throwsIllegalArgument() {
    PaymentCalculator.evaluate(fareSen = 0, insertedSen = 100)
  }

  @Test(expected = IllegalArgumentException::class)
  fun evaluate_negativeInserted_throwsIllegalArgument() {
    PaymentCalculator.evaluate(fareSen = 120, insertedSen = -10)
  }

  @Test
  fun formatSen_formatsIntegerAmountsWithoutFloatingPoint() {
    assertEquals("RM 0.00", FareTable.formatSen(0))
    assertEquals("RM 0.50", FareTable.formatSen(50))
    assertEquals("RM 1.05", FareTable.formatSen(105))
    assertEquals("RM 4.50", FareTable.formatSen(450))
    assertEquals("RM 20.00", FareTable.formatSen(2000))
    assertEquals("-RM 1.20", FareTable.formatSen(-120))
  }
}
