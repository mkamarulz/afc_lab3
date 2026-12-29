package com.example.domain

import java.util.UUID

enum class CancelReason {
  USER_CANCEL,
  TIMEOUT,
}

data class IssuedToken(
  val tokenId: String,
  val originCode: String,
  val originName: String,
  val destinationCode: String,
  val destinationName: String,
  val fareSen: Int,
  val insertedSen: Int,
  val changeSen: Int,
  val issuedAtMillis: Long,
)

sealed interface KioskState {
  val stateName: String

  data object Idle : KioskState {
    override val stateName: String = "Idle"
  }

  data class DestinationChosen(
    val origin: Station,
    val destination: Station,
    val fareSen: Int,
  ) : KioskState {
    override val stateName: String = "DestinationChosen"
  }

  data class AwaitingPayment(
    val origin: Station,
    val destination: Station,
    val fareSen: Int,
    val insertedSen: Int,
    val insertedItems: List<CashDenomination>,
  ) : KioskState {
    override val stateName: String = "AwaitingPayment"

    val evaluation: PaymentEvaluation
      get() = PaymentCalculator.evaluate(fareSen = fareSen, insertedSen = insertedSen)
  }

  data class Issuing(
    val tokenDraft: IssuedToken,
  ) : KioskState {
    override val stateName: String = "Issuing"
  }

  data class Complete(
    val token: IssuedToken,
  ) : KioskState {
    override val stateName: String = "Complete"
  }

  data class Cancelled(
    val reason: CancelReason,
    val refundedSen: Int,
    val refundBreakdown: List<Pair<CashDenomination, Int>>,
    val origin: Station? = null,
    val destination: Station? = null,
  ) : KioskState {
    override val stateName: String = "Cancelled"
  }
}

sealed interface KioskEvent {
  data class SelectDestination(val origin: Station, val destination: Station) : KioskEvent
  data object ProceedToPayment : KioskEvent
  data class InsertCash(val denomination: CashDenomination) : KioskEvent
  data object ConfirmIssue : KioskEvent
  data class FinishIssuing(val savedToken: IssuedToken) : KioskEvent
  data object Cancel : KioskEvent
  data object Timeout : KioskEvent
  data object AcknowledgeReset : KioskEvent
}

data class TransitionResult(
  val newState: KioskState,
  val eventLabel: String,
  val resetTimer: Boolean,
  val tokenToIssue: IssuedToken? = null,
  val feedbackMessage: String? = null,
  val feedbackIsError: Boolean = false,
)

object TicketMachineStateMachine {
  const val INACTIVITY_TIMEOUT_SECONDS = 60

  fun generateTokenId(nowMillis: Long = System.currentTimeMillis()): String {
    val shortUuid = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
    val epochTail = (nowMillis / 1000L % 10000L).toString().padStart(4, '0')
    return "PY-$epochTail-$shortUuid"
  }

  fun reduce(
    currentState: KioskState,
    event: KioskEvent,
    nowMillis: Long = System.currentTimeMillis(),
    tokenIdFactory: (Long) -> String = ::generateTokenId,
  ): TransitionResult {
    return when (event) {
      is KioskEvent.SelectDestination -> {
        if (currentState is KioskState.Issuing || currentState is KioskState.Complete ||
          currentState is KioskState.Cancelled
        ) {
          return TransitionResult(
            newState = currentState,
            eventLabel = "SelectDestination (ignored)",
            resetTimer = false,
          )
        }
        if (event.origin.code == event.destination.code) {
          return TransitionResult(
            newState = currentState,
            eventLabel = "SelectDestination (same station)",
            resetTimer = false,
            feedbackMessage = "Destination cannot be the same as origin.",
            feedbackIsError = true,
          )
        }
        val fareSen = FareTable.getFareSen(event.origin, event.destination)
        TransitionResult(
          newState = KioskState.DestinationChosen(
            origin = event.origin,
            destination = event.destination,
            fareSen = fareSen,
          ),
          eventLabel = "SelectDestination(${event.destination.code})",
          resetTimer = true,
        )
      }

      KioskEvent.ProceedToPayment -> {
        when (currentState) {
          is KioskState.DestinationChosen -> TransitionResult(
            newState = KioskState.AwaitingPayment(
              origin = currentState.origin,
              destination = currentState.destination,
              fareSen = currentState.fareSen,
              insertedSen = 0,
              insertedItems = emptyList(),
            ),
            eventLabel = "ProceedToPayment",
            resetTimer = true,
          )
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "ProceedToPayment (ignored)",
            resetTimer = false,
          )
        }
      }

      is KioskEvent.InsertCash -> {
        when (currentState) {
          is KioskState.AwaitingPayment -> {
            val updatedTotal = currentState.insertedSen + event.denomination.valueSen
            val updatedItems = currentState.insertedItems + event.denomination
            val eval = PaymentCalculator.evaluate(currentState.fareSen, updatedTotal)
            val feedback = when (eval.status) {
              PaymentStatus.SHORT -> "Inserted ${event.denomination.label}. Remaining: ${FareTable.formatSen(eval.remainingSen)}."
              PaymentStatus.EXACT -> "Exact fare reached! Ready to issue token."
              PaymentStatus.OVER -> "Change due: ${FareTable.formatSen(eval.changeSen)}. Ready to issue."
            }
            TransitionResult(
              newState = currentState.copy(
                insertedSen = updatedTotal,
                insertedItems = updatedItems,
              ),
              eventLabel = "InsertCash(${event.denomination.valueSen}s)",
              resetTimer = true,
              feedbackMessage = feedback,
              feedbackIsError = false,
            )
          }
          is KioskState.DestinationChosen -> {
            // Convenience: inserting cash directly transitions to AwaitingPayment with that cash counted.
            val eval = PaymentCalculator.evaluate(currentState.fareSen, event.denomination.valueSen)
            val feedback = when (eval.status) {
              PaymentStatus.SHORT -> "Inserted ${event.denomination.label}. Remaining: ${FareTable.formatSen(eval.remainingSen)}."
              PaymentStatus.EXACT -> "Exact fare reached! Ready to issue token."
              PaymentStatus.OVER -> "Change due: ${FareTable.formatSen(eval.changeSen)}. Ready to issue."
            }
            TransitionResult(
              newState = KioskState.AwaitingPayment(
                origin = currentState.origin,
                destination = currentState.destination,
                fareSen = currentState.fareSen,
                insertedSen = event.denomination.valueSen,
                insertedItems = listOf(event.denomination),
              ),
              eventLabel = "InsertCash(${event.denomination.valueSen}s)",
              resetTimer = true,
              feedbackMessage = feedback,
              feedbackIsError = false,
            )
          }
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "InsertCash (ignored)",
            resetTimer = false,
          )
        }
      }

      KioskEvent.ConfirmIssue -> {
        when (currentState) {
          is KioskState.AwaitingPayment -> {
            val eval = currentState.evaluation
            if (!eval.isSufficient) {
              TransitionResult(
                newState = currentState,
                eventLabel = "ConfirmIssue (short)",
                resetTimer = true,
                feedbackMessage = "Short by ${FareTable.formatSen(eval.remainingSen)} (${eval.remainingSen} sen). Please insert more cash.",
                feedbackIsError = true,
              )
            } else {
              val token = IssuedToken(
                tokenId = tokenIdFactory(nowMillis),
                originCode = currentState.origin.code,
                originName = currentState.origin.name,
                destinationCode = currentState.destination.code,
                destinationName = currentState.destination.name,
                fareSen = currentState.fareSen,
                insertedSen = currentState.insertedSen,
                changeSen = eval.changeSen,
                issuedAtMillis = nowMillis,
              )
              TransitionResult(
                newState = KioskState.Issuing(tokenDraft = token),
                eventLabel = "ConfirmIssue -> Issuing",
                resetTimer = false,
                tokenToIssue = token,
              )
            }
          }
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "ConfirmIssue (ignored)",
            resetTimer = false,
          )
        }
      }

      is KioskEvent.FinishIssuing -> {
        when (currentState) {
          is KioskState.Issuing -> TransitionResult(
            newState = KioskState.Complete(token = event.savedToken),
            eventLabel = "FinishIssuing(${event.savedToken.tokenId})",
            resetTimer = false,
          )
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "FinishIssuing (ignored)",
            resetTimer = false,
          )
        }
      }

      KioskEvent.Cancel -> {
        when (currentState) {
          is KioskState.DestinationChosen -> TransitionResult(
            newState = KioskState.Cancelled(
              reason = CancelReason.USER_CANCEL,
              refundedSen = 0,
              refundBreakdown = emptyList(),
              origin = currentState.origin,
              destination = currentState.destination,
            ),
            eventLabel = "Cancel (0s refund)",
            resetTimer = false,
          )
          is KioskState.AwaitingPayment -> TransitionResult(
            newState = KioskState.Cancelled(
              reason = CancelReason.USER_CANCEL,
              refundedSen = currentState.insertedSen,
              refundBreakdown = PaymentCalculator.calculateChangeBreakdown(currentState.insertedSen),
              origin = currentState.origin,
              destination = currentState.destination,
            ),
            eventLabel = "Cancel (refund ${currentState.insertedSen}s)",
            resetTimer = false,
          )
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "Cancel (ignored)",
            resetTimer = false,
          )
        }
      }

      KioskEvent.Timeout -> {
        when (currentState) {
          is KioskState.DestinationChosen -> TransitionResult(
            newState = KioskState.Cancelled(
              reason = CancelReason.TIMEOUT,
              refundedSen = 0,
              refundBreakdown = emptyList(),
              origin = currentState.origin,
              destination = currentState.destination,
            ),
            eventLabel = "Timeout (60s, 0s refund)",
            resetTimer = false,
          )
          is KioskState.AwaitingPayment -> TransitionResult(
            newState = KioskState.Cancelled(
              reason = CancelReason.TIMEOUT,
              refundedSen = currentState.insertedSen,
              refundBreakdown = PaymentCalculator.calculateChangeBreakdown(currentState.insertedSen),
              origin = currentState.origin,
              destination = currentState.destination,
            ),
            eventLabel = "Timeout (60s, refund ${currentState.insertedSen}s)",
            resetTimer = false,
          )
          else -> TransitionResult(
            newState = currentState,
            eventLabel = "Timeout (ignored)",
            resetTimer = false,
          )
        }
      }

      KioskEvent.AcknowledgeReset -> {
        TransitionResult(
          newState = KioskState.Idle,
          eventLabel = "Reset -> Idle",
          resetTimer = false,
        )
      }
    }
  }
}
