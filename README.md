# PY Ticket Machine

A native Android **landscape** transit kiosk simulation built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, and a deterministic 6-state finite state machine.

> **Simulation Notice:** No real payment processing or hardware dispensing is performed. All coins, notes, fares (stored strictly as integer **sen**), and issued RFID tokens are simulated locally for demonstration and testing.

## Features

- **6-State Finite State Machine** (`Idle`, `DestinationChosen`, `AwaitingPayment`, `Issuing`, `Complete`, `Cancelled`) with an always-visible dark **Debug Bar** displaying the active state, 60-second inactivity countdown, last transition, expandable state pipeline inspector, and `Test Timeout` shortcut.
- **Sample PY Line Fare Table (integer sen):** Choose an origin station (defaults to `PY23 Tun Razak Exchange`) and tap any destination across the PY Line corridor. All fare and change math uses integer sen (`100 sen = RM 1.00`) to avoid floating-point rounding bugs.
- **Simulated Cash Input:** Tap coin (`10 sen`, `20 sen`, `50 sen`) and note (`RM 1`, `RM 5`, `RM 10`, `RM 20`) buttons with live running total, `SHORT` / `EXACT` / `OVER` payment status badge, remaining balance, and greedy change breakdown.
- **Room Token Persistence:** Upon dispensing a token, a unique token record (`tokenId`, `origin`, `destination`, `fareSen`, `insertedSen`, `changeSen`, `issuedAtMillis`) is persisted in a local Room SQLite database and viewable from the **Token Log** dialog.
- **60-Second Inactivity Timeout:** Active sessions (`DestinationChosen` / `AwaitingPayment`) count down from `60s`. Any user interaction resets the timer; hitting `0s` transitions to `Cancelled`, refunds all inserted cash, and resets cleanly back to `Idle`.
- **Cancel & Refund:** Pressing **Cancel** / **Cancel & Refund** immediately terminates the session and displays the refunded amount and denomination breakdown.

## State Machine Diagram

### Mermaid (`stateDiagram-v2`)

```mermaid
stateDiagram-v2
    [*] --> Idle

    Idle --> DestinationChosen : SelectDestination(origin, dest)

    DestinationChosen --> DestinationChosen : SelectDestination(newDest)\n[reset 60s timer]
    DestinationChosen --> AwaitingPayment : ProceedToPayment\n[reset 60s timer]
    DestinationChosen --> AwaitingPayment : InsertCash(denom)\n[shortcut, reset 60s timer]
    DestinationChosen --> Cancelled : Cancel [refund 0 sen]
    DestinationChosen --> Cancelled : Timeout (60s) [refund 0 sen]

    AwaitingPayment --> AwaitingPayment : InsertCash(denom)\n[reset 60s timer]
    AwaitingPayment --> AwaitingPayment : ConfirmIssue [SHORT]\n[show error, reset 60s timer]
    AwaitingPayment --> DestinationChosen : SelectDestination(newDest)\n[reset 60s timer]
    AwaitingPayment --> Issuing : ConfirmIssue [EXACT or OVER]\n[stop timer, persist to Room]
    AwaitingPayment --> Cancelled : Cancel\n[refund insertedSen]
    AwaitingPayment --> Cancelled : Timeout (60s)\n[refund insertedSen]

    Issuing --> Complete : FinishIssuing(savedToken)
    Issuing --> Idle : PersistenceError

    Complete --> Idle : AcknowledgeReset / AutoReset (30s)
    Cancelled --> Idle : AcknowledgeReset / AutoReset (15s)
```

### ASCII Overview

```
  [Idle]
    │  SelectDestination
    ▼
  [DestinationChosen] ──Cancel / Timeout(60s)──► [Cancelled (refund 0s)] ──Reset──► [Idle]
    │  ProceedToPayment (or InsertCash)
    ▼
  [AwaitingPayment] ───Cancel / Timeout(60s)──► [Cancelled (refund insertedSen)] ─► [Idle]
    │  ▲
    │  └── InsertCash / ConfirmIssue (SHORT)
    │
    │  ConfirmIssue (EXACT or OVER)
    ▼
  [Issuing] ──(save TokenEntity in Room + dispense animation)──► [Complete] ──Reset──► [Idle]
```

## Sample Fare Table (from `PY23 Tun Razak Exchange`)

| Code | Station | Fare (sen) | Display |
| :--- | :--- | ---: | :--- |
| PY01 | Kwasa Damansara | 380 | RM 3.80 |
| PY08 | Sri Damansara Sentral | 310 | RM 3.10 |
| PY14 | Kepong Baru | 250 | RM 2.50 |
| PY19 | Sentul Barat | 180 | RM 1.80 |
| PY20 | Titiwangsa | 160 | RM 1.60 |
| PY21 | Hospital Kuala Lumpur | 140 | RM 1.40 |
| PY22 | Raja Uda | 120 | RM 1.20 |
| PY24 | Chan Sow Lin | 130 | RM 1.30 |
| PY26 | Kuchai | 190 | RM 1.90 |
| PY28 | Sungai Besi | 240 | RM 2.40 |
| PY34 | UPM | 330 | RM 3.30 |
| PY39 | Cyberjaya Utara | 410 | RM 4.10 |
| PY41 | Putrajaya Sentral | 450 | RM 4.50 |

*(If the origin station is changed via the kiosk UI, fares between any two stations fall back deterministically to `100 + (|orderIndexA - orderIndexB| * 30)` sen.)*

## Room Database Schema (`issued_tokens`)

| Column | Type | Description |
| :--- | :--- | :--- |
| `tokenId` (PK) | `TEXT` | Unique token identifier (`PY-<epoch>-<rand>`) |
| `originCode` | `TEXT` | Origin station code (e.g. `PY23`) |
| `originName` | `TEXT` | Origin station name |
| `destinationCode` | `TEXT` | Destination station code (e.g. `PY41`) |
| `destinationName` | `TEXT` | Destination station name |
| `fareSen` | `INTEGER` | Single-journey fare in sen |
| `insertedSen` | `INTEGER` | Total simulated cash inserted in sen |
| `changeSen` | `INTEGER` | Change returned in sen |
| `issuedAtMillis` | `INTEGER` | Epoch timestamp when issued |

## Running Tests

Unit tests cover exact, over, and short payments (`PaymentCalculatorTest`), state machine transitions and refunds (`TicketMachineStateMachineTest`), and Room persistence via Robolectric (`ExampleRobolectricTest`).

```bash
./gradlew :app:testDebugUnitTest
```

## GitHub Actions & Release APK

- A ready-to-install debug APK is placed in `release/py-ticket-machine-debug.apk`.
- `.github/workflows/android-ci.yml` runs on pushes/PRs to `main`/`master`, version tags (`v*`), and manual dispatch:
  1. Prepares `debug.keystore` from `debug.keystore.base64` (or generates a temporary one with `keytool` if absent).
  2. Runs `./gradlew :app:testDebugUnitTest` and uploads the test report artifact.
  3. Builds `./gradlew :app:assembleDebug` and copies the output to `release/py-ticket-machine-debug.apk`.
  4. If the repository defines GitHub Secrets `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` (alias `upload`), also builds a signed `release/py-ticket-machine-release.apk`.
  5. Uploads `release/*.apk` as a workflow artifact, and automatically publishes a GitHub Release on `v*` tags.

