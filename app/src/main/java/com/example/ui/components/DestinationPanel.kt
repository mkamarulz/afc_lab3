package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.FareTable
import com.example.domain.KioskState
import com.example.domain.Station
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KioskDivider
import com.example.ui.theme.KioskSurface
import com.example.ui.theme.KioskSurfaceSubtle
import com.example.ui.theme.PyGold
import com.example.ui.theme.PyGoldBorder
import com.example.ui.theme.PyGoldSoft
import com.example.ui.theme.RailInk
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun DestinationPanel(
  origin: Station,
  kioskState: KioskState,
  onSelectDestination: (Station) -> Unit,
  onOpenOriginPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSelectionLocked = kioskState is KioskState.Issuing ||
    kioskState is KioskState.Complete ||
    kioskState is KioskState.Cancelled

  val selectedDestinationCode = when (kioskState) {
    is KioskState.DestinationChosen -> kioskState.destination.code
    is KioskState.AwaitingPayment -> kioskState.destination.code
    is KioskState.Issuing -> kioskState.tokenDraft.destinationCode
    is KioskState.Complete -> kioskState.token.destinationCode
    else -> null
  }

  val destinations = remember(origin) {
    FareTable.stations.filter { it.code != origin.code }
  }

  Surface(
    color = KioskSurface,
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 2.dp,
    modifier = modifier.border(1.dp, KioskDivider, RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp),
    ) {
      // Origin Station banner
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(KioskSurfaceSubtle)
          .border(1.dp, KioskDivider, RoundedCornerShape(12.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(RailInk),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Place,
              contentDescription = null,
              tint = PyGold,
              modifier = Modifier.size(16.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.origin_station_label),
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = origin.code,
                style = MaterialTheme.typography.labelMedium,
                color = RailInk,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = origin.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Surface(
          onClick = onOpenOriginPicker,
          enabled = !isSelectionLocked,
          color = KioskSurface,
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .border(1.dp, KioskDivider, RoundedCornerShape(8.dp))
            .alpha(if (isSelectionLocked) 0.5f else 1f)
            .testTag("change_origin_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SwapHoriz,
              contentDescription = stringResource(R.string.cd_swap_origin),
              tint = TextPrimary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Change",
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Section header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.destination_section_title),
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
        Text(
          text = stringResource(R.string.fare_table_caption),
          style = MaterialTheme.typography.labelSmall,
          color = TextTertiary,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 2-column compact transit station grid for effortless landscape browsing
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
          .fillMaxSize()
          .alpha(if (isSelectionLocked) 0.55f else 1f)
          .testTag("destination_grid"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 4.dp),
      ) {
        items(destinations, key = { it.code }) { station ->
          val fareSen = remember(origin.code, station.code) {
            FareTable.getFareSen(origin, station)
          }
          val isSelected = station.code == selectedDestinationCode
          DestinationStationTile(
            station = station,
            fareSen = fareSen,
            isSelected = isSelected,
            enabled = !isSelectionLocked,
            onClick = { onSelectDestination(station) },
          )
        }
      }
    }
  }
}

@Composable
private fun DestinationStationTile(
  station: Station,
  fareSen: Int,
  isSelected: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  val bgColor by animateColorAsState(
    targetValue = if (isSelected) PyGoldSoft else KioskSurface,
    animationSpec = tween(160),
    label = "tile_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (isSelected) PyGoldBorder else KioskDivider,
    animationSpec = tween(160),
    label = "tile_border",
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(bgColor)
      .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp)
      .testTag("station_tile_${station.code}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      // PY Line station code pill
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(if (isSelected) RailInk else PyGold)
          .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = station.code,
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (isSelected) PyGold else RailInk,
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = station.name,
          fontFamily = SpaceGroteskFontFamily,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "$fareSen sen",
          fontFamily = JetBrainsMonoFontFamily,
          style = MaterialTheme.typography.labelSmall,
          color = TextTertiary,
        )
      }
    }

    Spacer(modifier = Modifier.width(6.dp))

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = FareTable.formatSen(fareSen),
        fontFamily = JetBrainsMonoFontFamily,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = RailInk,
      )
      if (isSelected) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = RailInk,
          modifier = Modifier.size(14.dp),
        )
      }
    }
  }
}
