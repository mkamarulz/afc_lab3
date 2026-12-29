package com.example.domain

enum class PaymentStatus {
  SHORT,
  EXACT,
  OVER,
}

data class PaymentEvaluation(
  val fareSen: Int,
  val insertedSen: Int,
  val status: PaymentStatus,
  val remainingSen: Int,
  val changeSen: Int,
  val changeBreakdown: List<Pair<CashDenomination, Int>>,
) {
  val isSufficient: Boolean
    get() = status == PaymentStatus.EXACT || status == PaymentStatus.OVER
}

object PaymentCalculator {

  /**
   * Evaluates a simulated cash payment strictly in integer sen.
   */
  fun evaluate(fareSen: Int, insertedSen: Int): PaymentEvaluation {
    require(fareSen > 0) { "Fare must be positive (was $fareSen sen)." }
    require(insertedSen >= 0) { "Inserted amount cannot be negative (was $insertedSen sen)." }

    val difference = insertedSen - fareSen
    return when {
      difference < 0 -> PaymentEvaluation(
        fareSen = fareSen,
        insertedSen = insertedSen,
        status = PaymentStatus.SHORT,
        remainingSen = -difference,
        changeSen = 0,
        changeBreakdown = emptyList(),
      )
      difference == 0 -> PaymentEvaluation(
        fareSen = fareSen,
        insertedSen = insertedSen,
        status = PaymentStatus.EXACT,
        remainingSen = 0,
        changeSen = 0,
        changeBreakdown = emptyList(),
      )
      else -> PaymentEvaluation(
        fareSen = fareSen,
        insertedSen = insertedSen,
        status = PaymentStatus.OVER,
        remainingSen = 0,
        changeSen = difference,
        changeBreakdown = calculateChangeBreakdown(difference),
      )
    }
  }

  /**
   * Returns a greedy denomination breakdown (notes and coins) for any non-negative sen amount.
   */
  fun calculateChangeBreakdown(amountSen: Int): List<Pair<CashDenomination, Int>> {
    require(amountSen >= 0) { "Amount cannot be negative (was $amountSen sen)." }
    if (amountSen == 0) return emptyList()

    var remaining = amountSen
    val result = mutableListOf<Pair<CashDenomination, Int>>()
    for (denomination in FareTable.allDenominationsDescending) {
      if (remaining <= 0) break
      val count = remaining / denomination.valueSen
      if (count > 0) {
        result.add(denomination to count)
        remaining -= count * denomination.valueSen
      }
    }
    return result
  }
}
