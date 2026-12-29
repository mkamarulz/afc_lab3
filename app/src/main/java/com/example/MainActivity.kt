package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.TicketMachineViewModel
import com.example.ui.components.DestinationPanel
import com.example.ui.components.KioskDebugBar
import com.example.ui.components.OriginPickerDialog
import com.example.ui.components.PaymentPanel
import com.example.ui.components.TokenLogDialog
import com.example.ui.theme.KioskCanvas
import com.example.ui.theme.PyTicketMachineTheme
import com.example.ui.theme.RailInk

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PyTicketMachineTheme {
        PyTicketMachineApp()
      }
    }
  }
}

@Composable
fun PyTicketMachineApp(
  viewModel: TicketMachineViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val issuedTokens by viewModel.issuedTokens.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(RailInk)
      .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
      .background(KioskCanvas),
  ) {
    KioskDebugBar(
      uiState = uiState,
      savedTokenCount = issuedTokens.size,
      onOpenTokenLog = { viewModel.toggleTokenLog(true) },
      onToggleInspector = viewModel::toggleDebugInspector,
      onSimulateTimeout = viewModel::simulateTimeout,
      onResetToIdle = viewModel::returnToIdleNow,
    )

    Row(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      DestinationPanel(
        origin = uiState.origin,
        kioskState = uiState.kioskState,
        onSelectDestination = viewModel::selectDestination,
        onOpenOriginPicker = { viewModel.toggleOriginPicker(true) },
        modifier = Modifier
          .weight(0.54f)
          .fillMaxHeight(),
      )

      PaymentPanel(
        kioskState = uiState.kioskState,
        feedbackMessage = uiState.feedbackMessage,
        feedbackIsError = uiState.feedbackIsError,
        autoResetSeconds = uiState.autoResetSeconds,
        onProceedToPayment = viewModel::proceedToPayment,
        onInsertCash = viewModel::insertCash,
        onConfirmIssue = viewModel::confirmIssue,
        onCancel = viewModel::cancelTransaction,
        onReturnToIdle = viewModel::returnToIdleNow,
        onOpenTokenLog = { viewModel.toggleTokenLog(true) },
        modifier = Modifier
          .weight(0.46f)
          .fillMaxHeight(),
      )
    }
  }

  if (uiState.showTokenLog) {
    TokenLogDialog(
      tokens = issuedTokens,
      onClearAll = viewModel::clearAllTokens,
      onDismiss = { viewModel.toggleTokenLog(false) },
    )
  }

  if (uiState.showOriginPicker) {
    OriginPickerDialog(
      currentOrigin = uiState.origin,
      onSelectOrigin = viewModel::changeOrigin,
      onDismiss = { viewModel.toggleOriginPicker(false) },
    )
  }
}
