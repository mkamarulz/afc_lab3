package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.KioskState
import com.example.domain.TicketMachineStateMachine
import com.example.ui.TicketMachineUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PyGold
import com.example.ui.theme.RailInk
import com.example.ui.theme.RailInkBorder
import com.example.ui.theme.RailInkElevated
import com.example.ui.theme.RailInkMuted
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StateAwaitingColor
import com.example.ui.theme.StateCancelledColor
import com.example.ui.theme.StateChosenColor
import com.example.ui.theme.StateCompleteColor
import com.example.ui.theme.StateIdleColor
import com.example.ui.theme.StateIssuingColor

private val AllFsmStates = listOf(
  "Idle",
  "DestinationChosen",
  "AwaitingPayment",
  "Issuing",
  "Complete",
  "Cancelled",
)

fun stateAccentColor(stateName: String): Color = when (stateName) {
  "Idle" -> StateIdleColor
  "DestinationChosen" -> StateChosenColor
  "AwaitingPayment" -> StateAwaitingColor
  "Issuing" -> StateIssuingColor
  "Complete" -> StateCompleteColor
  "Cancelled" -> StateCancelledColor
  else -> StateIdleColor
}

@Composable
fun KioskDebugBar(
  uiState: TicketMachineUiState,
  savedTokenCount: Int,
  onOpenTokenLog: () -> Unit,
  onToggleInspector: () -> Unit,
  onSimulateTimeout: () -> Unit,
  onResetToIdle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentName = uiState.kioskState.stateName
  val accentColor by animateColorAsState(
    targetValue = stateAccentColor(currentName),
    animationSpec = tween(220),
    label = "state_accent",
  )

  val timerColor by animateColorAsState(
    targetValue = when {
      !uiState.isTimeoutActive -> RailInkMuted
      uiState.remainingTimeoutSeconds <= 10 -> StateCancelledColor
      uiState.remainingTimeoutSeconds <= 20 -> StateAwaitingColor
      else -> Color(0xFFE2E8F0)
    },
    animationSpec = tween(220),
    label = "timer_color",
  )

  val timeoutFraction by animateFloatAsState(
    targetValue = if (uiState.isTimeoutActive) {
      uiState.remainingTimeoutSeconds.toFloat() / TicketMachineStateMachine.INACTIVITY_TIMEOUT_SECONDS.toFloat()
    } else {
      0f
    },
    animationSpec = tween(300),
    label = "timeout_progress",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(RailInk),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Brand block
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PyGold)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
          Text(
            text = "PY",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = RailInk,
          )
        }
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(R.string.kiosk_brand_title),
              style = MaterialTheme.typography.titleSmall,
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(RailInkElevated)
                .border(1.dp, RailInkBorder, RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
              Text(
                text = stringResource(R.string.kiosk_simulation_badge),
                style = MaterialTheme.typography.labelSmall,
                color = PyGold,
              )
            }
          }
          Text(
            text = stringResource(R.string.kiosk_brand_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = RailInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      // Divider
      Box(
        modifier = Modifier
          .width(1.dp)
          .height(28.dp)
          .background(RailInkBorder),
      )

      // Current FSM state pill
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(RailInkElevated)
          .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .testTag("debug_state_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(accentColor),
        )
        Text(
          text = stringResource(R.string.debug_bar_title),
          style = MaterialTheme.typography.labelSmall,
          color = RailInkMuted,
        )
        Text(
          text = currentName,
          style = MaterialTheme.typography.labelMedium,
          color = accentColor,
          maxLines = 1,
          modifier = Modifier.testTag("debug_state_text"),
        )
      }

      // Timeout countdown pill
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(RailInkElevated)
          .border(1.dp, if (uiState.isTimeoutActive && uiState.remainingTimeoutSeconds <= 15) timerColor.copy(alpha = 0.6f) else RailInkBorder, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .testTag("debug_timeout_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Timer,
          contentDescription = stringResource(R.string.cd_timeout_icon),
          tint = timerColor,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = if (uiState.isTimeoutActive) "${uiState.remainingTimeoutSeconds}s" else "--",
          style = MaterialTheme.typography.labelMedium,
          color = timerColor,
          modifier = Modifier.testTag("debug_timeout_text"),
        )
      }

      // Transition breadcrumb on spacious width
      Text(
        text = uiState.lastTransitionLabel,
        style = MaterialTheme.typography.labelSmall,
        color = RailInkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 4.dp),
      )

      // Inspector toggle button (min 48dp touch target)
      Surface(
        onClick = onToggleInspector,
        color = if (uiState.showDebugInspector) PyGold.copy(alpha = 0.16f) else RailInkElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .border(
            1.dp,
            if (uiState.showDebugInspector) PyGold else RailInkBorder,
            RoundedCornerShape(10.dp),
          )
          .testTag("debug_inspector_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BugReport,
            contentDescription = stringResource(R.string.cd_expand_debug),
            tint = if (uiState.showDebugInspector) PyGold else Color(0xFFD1DBE8),
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.debug_details_toggle),
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.showDebugInspector) PyGold else Color(0xFFD1DBE8),
          )
        }
      }

      // Token Log button (min 48dp touch target)
      Surface(
        onClick = onOpenTokenLog,
        color = RailInkElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .border(1.dp, RailInkBorder, RoundedCornerShape(10.dp))
          .testTag("open_token_log_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ConfirmationNumber,
            contentDescription = stringResource(R.string.cd_token_log),
            tint = PyGold,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${stringResource(R.string.debug_tokens_log)} ($savedTokenCount)",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
          )
        }
      }
    }

    // Expandable FSM inspector strip
    AnimatedVisibility(
      visible = uiState.showDebugInspector,
      enter = expandVertically(tween(200)),
      exit = shrinkVertically(tween(180)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(RailInkElevated)
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            items(AllFsmStates) { stateName ->
              val isActive = stateName == currentName
              val chipColor = stateAccentColor(stateName)
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isActive) chipColor.copy(alpha = 0.22f) else RailInk)
                  .border(
                    1.dp,
                    if (isActive) chipColor else RailInkBorder,
                    RoundedCornerShape(6.dp),
                  )
                  .padding(horizontal = 8.dp, vertical = 4.dp),
              ) {
                Text(
                  text = stateName,
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isActive) chipColor else RailInkMuted,
                  fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val canTimeout = uiState.kioskState is KioskState.DestinationChosen ||
              uiState.kioskState is KioskState.AwaitingPayment
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (canTimeout) StateCancelledColor.copy(alpha = 0.2f) else RailInk)
                .border(
                  1.dp,
                  if (canTimeout) StateCancelledColor.copy(alpha = 0.7f) else RailInkBorder,
                  RoundedCornerShape(8.dp),
                )
                .clickable(enabled = canTimeout, onClick = onSimulateTimeout)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("debug_simulate_timeout_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = stringResource(R.string.debug_simulate_timeout),
                tint = if (canTimeout) StateCancelledColor else RailInkMuted,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.debug_simulate_timeout),
                style = MaterialTheme.typography.labelSmall,
                color = if (canTimeout) StateCancelledColor else RailInkMuted,
              )
            }

            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(RailInk)
                .border(1.dp, RailInkBorder, RoundedCornerShape(8.dp))
                .clickable(onClick = onResetToIdle)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("debug_reset_idle_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = "Reset machine",
                tint = Color(0xFFD1DBE8),
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Reset",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD1DBE8),
              )
            }
          }
        }

        if (uiState.transitionHistory.isNotEmpty()) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(uiState.transitionHistory, key = { it.id }) { item ->
              Text(
                text = "${item.fromState}→${item.toState} [${item.eventLabel}]",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = RailInkMuted,
              )
            }
          }
        }
      }
    }

    // Timeout progress bar strip along the bottom edge of the debug bar
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(3.dp)
        .background(RailInkElevated),
    ) {
      if (uiState.isTimeoutActive) {
        Box(
          modifier = Modifier
            .fillMaxWidth(timeoutFraction.coerceIn(0f, 1f))
            .height(3.dp)
            .background(
              if (uiState.remainingTimeoutSeconds <= 10) StateCancelledColor
              else if (uiState.remainingTimeoutSeconds <= 20) StateAwaitingColor
              else PyGold,
            ),
        )
      }
    }
  }
}
