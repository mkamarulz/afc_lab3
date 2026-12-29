package com.example.domain

import kotlin.math.abs

enum class DenominationKind {
  COIN,
  NOTE,
}

data class CashDenomination(
  val id: String,
  val label: String,
  val valueSen: Int,
  val kind: DenominationKind,
)

data class Station(
  val code: String,
  val name: String,
  val orderIndex: Int,
  val travelMinutesFromTrx: Int,
)

object FareTable {
  val supportedCoins: List<CashDenomination> = listOf(
    CashDenomination("c10", "10 sen", 10, DenominationKind.COIN),
    CashDenomination("c20", "20 sen", 20, DenominationKind.COIN),
    CashDenomination("c50", "50 sen", 50, DenominationKind.COIN),
  )

  val supportedNotes: List<CashDenomination> = listOf(
    CashDenomination("n100", "RM 1", 100, DenominationKind.NOTE),
    CashDenomination("n500", "RM 5", 500, DenominationKind.NOTE),
    CashDenomination("n1000", "RM 10", 1000, DenominationKind.NOTE),
    CashDenomination("n2000", "RM 20", 2000, DenominationKind.NOTE),
  )

  val allDenominationsDescending: List<CashDenomination> =
    (supportedNotes + supportedCoins).sortedByDescending { it.valueSen }

  val stations: List<Station> = listOf(
    Station("PY01", "Kwasa Damansara", 0, 34),
    Station("PY08", "Sri Damansara Sentral", 1, 24),
    Station("PY14", "Kepong Baru", 2, 18),
    Station("PY19", "Sentul Barat", 3, 12),
    Station("PY20", "Titiwangsa", 4, 9),
    Station("PY21", "Hospital Kuala Lumpur", 5, 6),
    Station("PY22", "Raja Uda", 6, 3),
    Station("PY23", "Tun Razak Exchange", 7, 0),
    Station("PY24", "Chan Sow Lin", 8, 4),
    Station("PY26", "Kuchai", 9, 10),
    Station("PY28", "Sungai Besi", 10, 15),
    Station("PY34", "UPM", 11, 23),
    Station("PY39", "Cyberjaya Utara", 12, 31),
    Station("PY41", "Putrajaya Sentral", 13, 38),
  )

  val defaultOrigin: Station = stations.first { it.code == "PY23" }

  // Explicit sample fare table (in integer sen) from PY23 Tun Razak Exchange.
  private val sampleFaresFromTrxSen: Map<String, Int> = mapOf(
    "PY01" to 380,
    "PY08" to 310,
    "PY14" to 250,
    "PY19" to 180,
    "PY20" to 160,
    "PY21" to 140,
    "PY22" to 120,
    "PY24" to 130,
    "PY26" to 190,
    "PY28" to 240,
    "PY34" to 330,
    "PY39" to 410,
    "PY41" to 450,
  )

  /**
   * Returns sample single-journey fare in integer sen between [origin] and [destination].
   * Always returns a multiple of 10 sen and rejects identical origin/destination.
   */
  fun getFareSen(origin: Station, destination: Station): Int {
    require(origin.code != destination.code) {
      "Origin and destination must be different stations."
    }
    if (origin.code == defaultOrigin.code) {
      sampleFaresFromTrxSen[destination.code]?.let { return it }
    }
    if (destination.code == defaultOrigin.code) {
      sampleFaresFromTrxSen[origin.code]?.let { return it }
    }
    val hops = abs(origin.orderIndex - destination.orderIndex)
    return 100 + (hops * 30)
  }

  /**
   * Formats an integer sen amount as Malaysian Ringgit currency using pure integer math.
   * Examples: 0 -> "RM 0.00", 50 -> "RM 0.50", 450 -> "RM 4.50".
   */
  fun formatSen(sen: Int): String {
    val sign = if (sen < 0) "-" else ""
    val absolute = abs(sen)
    val ringgit = absolute / 100
    val remainder = absolute % 100
    return "$sign" + "RM $ringgit.${remainder.toString().padStart(2, '0')}"
  }

  /**
   * Formats integer sen strictly in sen notation (e.g., "450 sen").
   */
  fun formatSenUnits(sen: Int): String = "$sen sen"
}
