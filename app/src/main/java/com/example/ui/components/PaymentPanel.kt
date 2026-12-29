package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.CancelReason
import com.example.domain.CashDenomination
import com.example.domain.FareTable
import com.example.domain.KioskState
import com.example.domain.PaymentStatus
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinSilver
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KioskDivider
import com.example.ui.theme.KioskSurface
import com.example.ui.theme.KioskSurfaceSubtle
import com.example.ui.theme.NoteRm10Color
import com.example.ui.theme.NoteRm1Color
import com.example.ui.theme.NoteRm20Color
import com.example.ui.theme.NoteRm5Color
import com.example.ui.theme.PyGold
import com.example.ui.theme.PyGoldBorder
import com.example.ui.theme.PyGoldSoft
import com.example.ui.theme.RailInk
import com.example.ui.theme.RailInkElevated
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TransitAmber
import com.example.ui.theme.TransitAmberSoft
import com.example.ui.theme.TransitCrimson
import com.example.ui.theme.TransitCrimsonBorder
import com.example.ui.theme.TransitCrimsonSoft
import com.example.ui.theme.TransitEmerald
import com.example.ui.theme.TransitEmeraldBorder
import com.example.ui.theme.TransitEmeraldSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PaymentPanel(
  kioskState: KioskState,
  feedbackMessage: String?,
  feedbackIsError: Boolean,
  autoResetSeconds: Int?,
  onProceedToPayment: () -> Unit,
  onInsertCash: (CashDenomination) -> Unit,
  onConfirmIssue: () -> Unit,
  onCancel: () -> Unit,
  onReturnToIdle: () -> Unit,
  onOpenTokenLog: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = KioskSurface,
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 2.dp,
    modifier = modifier.border(1.dp, KioskDivider, RoundedCornerShape(18.dp)),
  ) {
    AnimatedContent(
      targetState = kioskState,
      transitionSpec = {
        (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 16 }) togetherWith
          (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 18 })
      },
      contentKey = { it.stateName },
      label = "payment_panel_state",
      modifier = Modifier.fillMaxSize(),
    ) { state ->
      when (state) {
        KioskState.Idle -> IdleView()
        is KioskState.DestinationChosen -> DestinationChosenView(
          state = state,
          onProceedToPayment = onProceedToPayment,
          onCancel = onCancel,
        )
        is KioskState.AwaitingPayment -> AwaitingPaymentView(
          state = state,
          feedbackMessage = feedbackMessage,
          feedbackIsError = feedbackIsError,
          onInsertCash = onInsertCash,
          onConfirmIssue = onConfirmIssue,
          onCancel = onCancel,
        )
        is KioskState.Issuing -> IssuingView(state = state)
        is KioskState.Complete -> CompleteView(
          state = state,
          autoResetSeconds = autoResetSeconds,
          onBuyAnother = onReturnToIdle,
          onOpenTokenLog = onOpenTokenLog,
        )
        is KioskState.Cancelled -> CancelledView(
          state = state,
          autoResetSeconds = autoResetSeconds,
          onReturnToIdle = onReturnToIdle,
        )
      }
    }
  }
}

@Composable
private fun TransitTokenArt(
  sizeDp: Int,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_transit_token_1798455363627)
  } else {
    null
  }
  AsyncImage(
    model = R.drawable.img_transit_token_1798455363627,
    contentDescription = stringResource(R.string.cd_transit_token),
    placeholder = previewPainter,
    error = previewPainter,
    contentScale = ContentScale.Crop,
    modifier = modifier
      .size(sizeDp.dp)
      .clip(CircleShape)
      .border(2.dp, PyGoldBorder.copy(alpha = 0.5f), CircleShape),
  )
}

@Composable
private fun IdleView() {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(20.dp)
      .testTag("idle_panel"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    TransitTokenArt(sizeDp = 128)
    Spacer(modifier = Modifier.height(14.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier
        .clip(RoundedCornerShape(20.dp))
        .background(PyGoldSoft)
        .border(1.dp, PyGoldBorder.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.TouchApp,
        contentDescription = null,
        tint = RailInk,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "READY TO ISSUE",
        fontFamily = JetBrainsMonoFontFamily,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = RailInk,
      )
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Choose your destination",
      style = MaterialTheme.typography.headlineMedium,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Tap any station on the PY Line fare board to calculate your single-journey fare and simulate payment.",
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 16.dp),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MiniInfoChip(label = "COINS", value = "10c • 20c • 50c")
      MiniInfoChip(label = "NOTES", value = "RM 1 – RM 20")
      MiniInfoChip(label = "TIMEOUT", value = "60s")
    }
  }
}

@Composable
private fun MiniInfoChip(label: String, value: String) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(KioskSurfaceSubtle)
      .border(1.dp, KioskDivider, RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextTertiary,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFontFamily,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = TextPrimary,
    )
  }
}

@Composable
private fun DestinationChosenView(
  state: KioskState.DestinationChosen,
  onProceedToPayment: () -> Unit,
  onCancel: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(18.dp)
      .testTag("destination_chosen_panel"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = "Confirm Journey",
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )

      // Stylized route ticket card
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(KioskSurfaceSubtle)
          .border(1.dp, KioskDivider, RoundedCornerShape(14.dp))
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RouteEndpointRow(tag = "FROM", code = state.origin.code, name = state.origin.name, isOrigin = true)
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .padding(start = 18.dp),
        ) {
          drawLine(
            color = PyGold,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
          )
        }
        RouteEndpointRow(tag = "TO", code = state.destination.code, name = state.destination.name, isOrigin = false)
      }

      // Big Fare readout
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(RailInk)
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "SINGLE JOURNEY FARE",
            style = MaterialTheme.typography.labelSmall,
            color = PyGold,
          )
          Text(
            text = FareTable.formatSenUnits(state.fareSen),
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFA5B4C7),
          )
        }
        Text(
          text = FareTable.formatSen(state.fareSen),
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.testTag("chosen_fare_text"),
        )
      }

      Text(
        text = "You may also change your destination on the left, or press Proceed to insert simulated coins and notes.",
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = onCancel,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TransitCrimson),
        modifier = Modifier
          .heightIn(min = 52.dp)
          .testTag("cancel_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Cancel,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.cancel_button),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Button(
        onClick = onProceedToPayment,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = PyGold,
          contentColor = RailInk,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .testTag("proceed_payment_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Payments,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.proceed_to_payment),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun RouteEndpointRow(
  tag: String,
  code: String,
  name: String,
  isOrigin: Boolean,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(6.dp))
        .background(if (isOrigin) RailInk else PyGold)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Text(
        text = code,
        fontFamily = JetBrainsMonoFontFamily,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = if (isOrigin) PyGold else RailInk,
      )
    }
    Column {
      Text(
        text = tag,
        style = MaterialTheme.typography.labelSmall,
        color = TextTertiary,
      )
      Text(
        text = name,
        fontFamily = SpaceGroteskFontFamily,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AwaitingPaymentView(
  state: KioskState.AwaitingPayment,
  feedbackMessage: String?,
  feedbackIsError: Boolean,
  onInsertCash: (CashDenomination) -> Unit,
  onConfirmIssue: () -> Unit,
  onCancel: () -> Unit,
) {
  val evaluation = remember(state.fareSen, state.insertedSen) { state.evaluation }
  val statusBg = when (evaluation.status) {
    PaymentStatus.SHORT -> TransitAmberSoft
    PaymentStatus.EXACT -> TransitEmeraldSoft
    PaymentStatus.OVER -> TransitEmeraldSoft
  }
  val statusFg = when (evaluation.status) {
    PaymentStatus.SHORT -> TransitAmber
    PaymentStatus.EXACT -> TransitEmerald
    PaymentStatus.OVER -> TransitEmerald
  }
  val statusBorder = when (evaluation.status) {
    PaymentStatus.SHORT -> PyGoldBorder.copy(alpha = 0.7f)
    PaymentStatus.EXACT -> TransitEmeraldBorder
    PaymentStatus.OVER -> TransitEmeraldBorder
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp, vertical = 12.dp)
      .verticalScroll(rememberScrollState())
      .testTag("awaiting_payment_panel"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Route mini header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = state.origin.code,
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = PyGoldBorder,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = "${state.destination.code} ${state.destination.name}",
          style = MaterialTheme.typography.titleSmall,
          fontFamily = SpaceGroteskFontFamily,
          fontWeight = FontWeight.Bold,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(statusBg)
          .border(1.dp, statusBorder, RoundedCornerShape(6.dp))
          .padding(horizontal = 8.dp, vertical = 3.dp)
          .testTag("payment_status_badge"),
      ) {
        Text(
          text = evaluation.status.name,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = statusFg,
        )
      }
    }

    // 3-column Cash Ledger
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(RailInk)
        .padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      LedgerMetric(
        label = stringResource(R.string.fare_due_label),
        amountSen = evaluation.fareSen,
        valueColor = Color.White,
        modifier = Modifier.weight(1f),
        testTag = "ledger_fare_text",
      )
      LedgerDivider()
      LedgerMetric(
        label = stringResource(R.string.inserted_total_label),
        amountSen = evaluation.insertedSen,
        valueColor = PyGold,
        modifier = Modifier.weight(1f),
        testTag = "ledger_inserted_text",
      )
      LedgerDivider()
      if (evaluation.status == PaymentStatus.SHORT) {
        LedgerMetric(
          label = stringResource(R.string.remaining_due_label),
          amountSen = evaluation.remainingSen,
          valueColor = Color(0xFFFCA5A5),
          modifier = Modifier.weight(1f),
          testTag = "ledger_remaining_text",
        )
      } else {
        LedgerMetric(
          label = stringResource(R.string.change_due_label),
          amountSen = evaluation.changeSen,
          valueColor = Color(0xFF4ADE80),
          modifier = Modifier.weight(1f),
          testTag = "ledger_change_text",
        )
      }
    }

    // Inline Feedback banner
    if (feedbackMessage != null) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(if (feedbackIsError) TransitCrimsonSoft else statusBg)
          .border(
            1.dp,
            if (feedbackIsError) TransitCrimsonBorder else statusBorder,
            RoundedCornerShape(8.dp),
          )
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .testTag("payment_feedback_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = if (feedbackIsError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = if (feedbackIsError) TransitCrimson else statusFg,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = feedbackMessage,
          style = MaterialTheme.typography.bodySmall,
          color = if (feedbackIsError) TransitCrimson else TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Coins row
    Text(
      text = stringResource(R.string.coins_label),
      style = MaterialTheme.typography.labelSmall,
      color = TextTertiary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      FareTable.supportedCoins.forEach { coin ->
        CoinButton(
          denomination = coin,
          onClick = { onInsertCash(coin) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Notes row
    Text(
      text = stringResource(R.string.notes_label),
      style = MaterialTheme.typography.labelSmall,
      color = TextTertiary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FareTable.supportedNotes.forEach { note ->
        NoteButton(
          denomination = note,
          onClick = { onInsertCash(note) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Inserted cash summary strip
    if (state.insertedItems.isNotEmpty()) {
      val grouped = remember(state.insertedItems) {
        state.insertedItems.groupingBy { it }.eachCount()
      }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        grouped.forEach { (denom, count) ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(KioskSurfaceSubtle)
              .border(1.dp, KioskDivider, RoundedCornerShape(6.dp))
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "${count}× ${denom.label}",
              fontFamily = JetBrainsMonoFontFamily,
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    // Action buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = onCancel,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TransitCrimson),
        modifier = Modifier
          .heightIn(min = 50.dp)
          .testTag("cancel_refund_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.CurrencyExchange,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (state.insertedSen > 0) {
            stringResource(R.string.cancel_and_refund_button)
          } else {
            stringResource(R.string.cancel_button)
          },
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
        )
      }

      Button(
        onClick = onConfirmIssue,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (evaluation.isSufficient) TransitEmerald else KioskSurfaceSubtle,
          contentColor = if (evaluation.isSufficient) Color.White else TextSecondary,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 50.dp)
          .testTag("issue_token_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ConfirmationNumber,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (evaluation.isSufficient) {
            stringResource(R.string.issue_token_button)
          } else {
            "Need ${FareTable.formatSen(evaluation.remainingSen)}"
          },
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun LedgerDivider() {
  Box(
    modifier = Modifier
      .width(1.dp)
      .height(38.dp)
      .background(Color(0xFF2B3748)),
  )
}

@Composable
private fun LedgerMetric(
  label: String,
  amountSen: Int,
  valueColor: Color,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label.uppercase(Locale.getDefault()),
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFF94A3B8),
      maxLines = 1,
    )
    Text(
      text = FareTable.formatSen(amountSen),
      fontFamily = JetBrainsMonoFontFamily,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = valueColor,
      maxLines = 1,
      modifier = Modifier.testTag(testTag),
    )
    Text(
      text = "$amountSen sen",
      fontFamily = JetBrainsMonoFontFamily,
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFF7B8CA3),
      maxLines = 1,
    )
  }
}

@Composable
private fun CoinButton(
  denomination: CashDenomination,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rimColor = if (denomination.valueSen == 50) CoinGold else CoinSilver
  val innerColor = if (denomination.valueSen == 50) Color(0xFFFFF8DC) else Color(0xFFF1F5F9)
  val shortText = "${denomination.valueSen}c"

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = innerColor,
    shadowElevation = 1.dp,
    modifier = modifier
      .heightIn(min = 50.dp)
      .border(2.dp, rimColor, RoundedCornerShape(12.dp))
      .testTag("coin_button_${denomination.valueSen}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier
          .size(26.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(listOf(Color.White, rimColor)),
          )
          .border(1.dp, Color(0xFF94A3B8).copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = shortText,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = RailInk,
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = denomination.label,
        fontFamily = JetBrainsMonoFontFamily,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun NoteButton(
  denomination: CashDenomination,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val noteColor = when (denomination.valueSen) {
    100 -> NoteRm1Color
    500 -> NoteRm5Color
    1000 -> NoteRm10Color
    else -> NoteRm20Color
  }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = noteColor,
    shadowElevation = 1.dp,
    modifier = modifier
      .heightIn(min = 52.dp)
      .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
      .testTag("note_button_${denomination.valueSen}"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = denomination.label,
        fontFamily = SpaceGroteskFontFamily,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
      )
      Text(
        text = "${denomination.valueSen}s",
        fontFamily = JetBrainsMonoFontFamily,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.85f),
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun IssuingView(state: KioskState.Issuing) {
  val infiniteTransition = rememberInfiniteTransition(label = "dispense_token")
  val slideY by infiniteTransition.animateFloat(
    initialValue = -8f,
    targetValue = 16f,
    animationSpec = infiniteRepeatable(
      animation = tween(750, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "token_slide_y",
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
      .testTag("issuing_panel"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    // Dispenser slot illustration
    Box(
      modifier = Modifier
        .width(160.dp)
        .height(14.dp)
        .clip(RoundedCornerShape(7.dp))
        .background(RailInkElevated)
        .border(1.dp, RailInk, RoundedCornerShape(7.dp)),
    )
    TransitTokenArt(
      sizeDp = 112,
      modifier = Modifier.offset(y = slideY.dp),
    )
    Spacer(modifier = Modifier.height(26.dp))
    Text(
      text = stringResource(R.string.issuing_title),
      style = MaterialTheme.typography.headlineMedium,
      color = TextPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "${state.tokenDraft.originCode} → ${state.tokenDraft.destinationCode} • ${state.tokenDraft.tokenId}",
      fontFamily = JetBrainsMonoFontFamily,
      style = MaterialTheme.typography.labelMedium,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = stringResource(R.string.issuing_subtitle),
      style = MaterialTheme.typography.bodySmall,
      color = TextTertiary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(18.dp))
    LinearProgressIndicator(
      color = PyGold,
      trackColor = KioskSurfaceSubtle,
      modifier = Modifier
        .fillMaxWidth(0.75f)
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp)),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompleteView(
  state: KioskState.Complete,
  autoResetSeconds: Int?,
  onBuyAnother: () -> Unit,
  onOpenTokenLog: () -> Unit,
) {
  val token = state.token
  val formattedTime = remember(token.issuedAtMillis) {
    SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(token.issuedAtMillis))
  }
  val changeBreakdown = remember(token.changeSen) {
    com.example.domain.PaymentCalculator.calculateChangeBreakdown(token.changeSen)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .verticalScroll(rememberScrollState())
      .testTag("complete_panel"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TransitTokenArt(sizeDp = 52)
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = stringResource(R.string.cd_check_icon),
                tint = TransitEmerald,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.complete_title),
                style = MaterialTheme.typography.titleLarge,
                color = TransitEmerald,
              )
            }
            Text(
              text = stringResource(R.string.complete_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
        if (autoResetSeconds != null) {
          Text(
            text = "Idle in ${autoResetSeconds}s",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
          )
        }
      }

      // Digital Token Receipt card
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(KioskSurfaceSubtle)
          .border(1.dp, TransitEmeraldBorder, RoundedCornerShape(14.dp))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ReceiptLine("TOKEN ID", token.tokenId, highlight = true, testTag = "complete_token_id")
        ReceiptLine("ROUTE", "${token.originCode} → ${token.destinationCode}")
        ReceiptLine("JOURNEY", "${token.originName} to ${token.destinationName}")
        ReceiptLine("TIME", formattedTime)
        HorizontalDivider(color = KioskDivider, modifier = Modifier.padding(vertical = 2.dp))
        ReceiptLine("FARE PAID", "${FareTable.formatSen(token.fareSen)} (${token.fareSen} sen)")
        ReceiptLine("CASH INSERTED", "${FareTable.formatSen(token.insertedSen)} (${token.insertedSen} sen)")
        ReceiptLine(
          "CHANGE RETURNED",
          "${FareTable.formatSen(token.changeSen)} (${token.changeSen} sen)",
          valueColor = if (token.changeSen > 0) TransitEmerald else TextPrimary,
          testTag = "complete_change_text",
        )

        if (changeBreakdown.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 4.dp),
          ) {
            changeBreakdown.forEach { (denom, count) ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(TransitEmeraldSoft)
                  .border(1.dp, TransitEmeraldBorder, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 3.dp),
              ) {
                Text(
                  text = "${count}× ${denom.label}",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = TransitEmerald,
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TextButton(
        onClick = onOpenTokenLog,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("complete_view_log_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ReceiptLong,
          contentDescription = null,
          tint = RailInk,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "View Log",
          style = MaterialTheme.typography.labelLarge,
          color = RailInk,
        )
      }

      Button(
        onClick = onBuyAnother,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = PyGold,
          contentColor = RailInk,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 50.dp)
          .testTag("buy_another_button"),
      ) {
        Text(
          text = stringResource(R.string.buy_another_token),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun ReceiptLine(
  label: String,
  value: String,
  highlight: Boolean = false,
  valueColor: Color = TextPrimary,
  testTag: String? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextTertiary,
    )
    Text(
      text = value,
      fontFamily = if (highlight || value.contains("RM") || value.contains(":")) {
        JetBrainsMonoFontFamily
      } else {
        SpaceGroteskFontFamily
      },
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
      color = if (highlight) RailInk else valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CancelledView(
  state: KioskState.Cancelled,
  autoResetSeconds: Int?,
  onReturnToIdle: () -> Unit,
) {
  val isTimeout = state.reason == CancelReason.TIMEOUT
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(20.dp)
      .testTag("cancelled_panel"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(4.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(TransitCrimsonSoft)
          .border(2.dp, TransitCrimsonBorder, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isTimeout) Icons.Rounded.TimerOff else Icons.Rounded.Cancel,
          contentDescription = stringResource(R.string.cd_refund_icon),
          tint = TransitCrimson,
          modifier = Modifier.size(32.dp),
        )
      }

      Text(
        text = stringResource(
          if (isTimeout) R.string.cancelled_title_timeout else R.string.cancelled_title_user,
        ),
        style = MaterialTheme.typography.headlineMedium,
        color = TransitCrimson,
        textAlign = TextAlign.Center,
      )

      Text(
        text = if (isTimeout) {
          "No activity detected for 60 seconds. Your session was reset automatically."
        } else {
          "Your ticket purchase was cancelled."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )

      // Refund Box
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(if (state.refundedSen > 0) TransitCrimsonSoft else KioskSurfaceSubtle)
          .border(
            1.dp,
            if (state.refundedSen > 0) TransitCrimsonBorder else KioskDivider,
            RoundedCornerShape(14.dp),
          )
          .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = stringResource(R.string.refunded_label).uppercase(Locale.getDefault()),
          style = MaterialTheme.typography.labelSmall,
          color = if (state.refundedSen > 0) TransitCrimson else TextTertiary,
        )
        Text(
          text = "${FareTable.formatSen(state.refundedSen)} (${state.refundedSen} sen)",
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = if (state.refundedSen > 0) TransitCrimson else TextPrimary,
          modifier = Modifier.testTag("refund_amount_text"),
        )
        if (state.refundedSen == 0) {
          Text(
            text = stringResource(R.string.no_refund_needed),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
        } else if (state.refundBreakdown.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            state.refundBreakdown.forEach { (denom, count) ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(KioskSurface)
                  .border(1.dp, TransitCrimsonBorder, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 3.dp),
              ) {
                Text(
                  text = "${count}× ${denom.label}",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = TransitCrimson,
                )
              }
            }
          }
        }
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      if (autoResetSeconds != null) {
        Text(
          text = "Returning to Idle automatically in ${autoResetSeconds}s",
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = TextTertiary,
        )
      }
      Button(
        onClick = onReturnToIdle,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = RailInk,
          contentColor = Color.White,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .testTag("return_idle_button"),
      ) {
        Text(
          text = stringResource(R.string.return_to_idle_now),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
