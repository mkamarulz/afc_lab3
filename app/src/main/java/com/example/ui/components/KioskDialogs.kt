package com.example.ui.components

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.domain.FareTable
import com.example.domain.IssuedToken
import com.example.domain.Station
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KioskDivider
import com.example.ui.theme.KioskSurface
import com.example.ui.theme.KioskSurfaceSubtle
import com.example.ui.theme.PyGold
import com.example.ui.theme.PyGoldSoft
import com.example.ui.theme.RailInk
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TransitCrimson
import com.example.ui.theme.TransitEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TokenLogDialog(
  tokens: List<IssuedToken>,
  onClearAll: () -> Unit,
  onDismiss: () -> Unit,
) {
  val totalFareSen = remember(tokens) { tokens.sumOf { it.fareSen } }
  val dateFormatter = remember { SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault()) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = KioskSurface,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth(0.84f)
        .widthIn(max = 760.dp)
        .heightIn(max = 360.dp)
        .border(1.dp, KioskDivider, RoundedCornerShape(20.dp))
        .testTag("token_log_dialog"),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = stringResource(R.string.token_log_title),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
            Text(
              text = "${stringResource(R.string.token_log_subtitle)} • ${tokens.size} issued • Revenue ${FareTable.formatSen(totalFareSen)} ($totalFareSen sen)",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (tokens.isNotEmpty()) {
              TextButton(
                onClick = onClearAll,
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("clear_token_log_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = null,
                  tint = TransitCrimson,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.clear_log_button),
                  style = MaterialTheme.typography.labelLarge,
                  color = TransitCrimson,
                )
              }
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_token_log_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_dialog),
                tint = TextPrimary,
              )
            }
          }
        }

        HorizontalDivider(color = KioskDivider, modifier = Modifier.padding(vertical = 8.dp))

        if (tokens.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.ConfirmationNumber,
              contentDescription = null,
              tint = TextTertiary,
              modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.token_log_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.token_log_empty_desc),
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(tokens, key = { it.tokenId }) { token ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(KioskSurfaceSubtle)
                  .border(1.dp, KioskDivider, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(RailInk)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = token.tokenId,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = PyGold,
                      )
                    }
                    Text(
                      text = "${token.originCode} → ${token.destinationCode}",
                      fontFamily = JetBrainsMonoFontFamily,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = TextPrimary,
                    )
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${token.originName} to ${token.destinationName}",
                    fontFamily = SpaceGroteskFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "${FareTable.formatSen(token.fareSen)} (${token.fareSen}s)",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TransitEmerald,
                  )
                  Text(
                    text = "Paid ${FareTable.formatSen(token.insertedSen)} • Chg ${FareTable.formatSen(token.changeSen)} • ${dateFormatter.format(Date(token.issuedAtMillis))}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun OriginPickerDialog(
  currentOrigin: Station,
  onSelectOrigin: (Station) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = KioskSurface,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth(0.65f)
        .widthIn(max = 520.dp)
        .heightIn(max = 340.dp)
        .border(1.dp, KioskDivider, RoundedCornerShape(20.dp))
        .testTag("origin_picker_dialog"),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "Select Kiosk Origin Station",
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
            )
            Text(
              text = "Changing origin resets any in-progress selection to Idle",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close_dialog),
              tint = TextPrimary,
            )
          }
        }

        HorizontalDivider(color = KioskDivider, modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(FareTable.stations, key = { it.code }) { station ->
            val selected = station.code == currentOrigin.code
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) PyGoldSoft else KioskSurfaceSubtle)
                .border(1.dp, if (selected) PyGold else KioskDivider, RoundedCornerShape(10.dp))
                .clickable { onSelectOrigin(station) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("origin_option_${station.code}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) RailInk else PyGold)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                  Text(
                    text = station.code,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) PyGold else RailInk,
                  )
                }
                Text(
                  text = station.name,
                  fontFamily = SpaceGroteskFontFamily,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = TextPrimary,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = RailInk,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
