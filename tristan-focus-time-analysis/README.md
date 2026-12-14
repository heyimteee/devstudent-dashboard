# Focus Time Analytics

| | |
|---|---|
| Owner | Tristan |
| Module | `:tristan-focus-time-analysis` |
| Entry point | `FocusTimeAnalysisMain()` in `FocusTimeAnalysisMain.kt` |
| Storage | Room, local only (`focus_time.db`) |

Tracks focus sessions with a live timer, then analyses the stored sessions to show when the user is most productive.

## The two tabs

### Track

- Enter what you are working on and start a session.
- The timer is derived from the stored start time, so it is accurate after leaving the app, rotating the device, or a process restart.
- Finish saves the session. Discard deletes it after a confirmation.
- Today's total, the last seven days, and a history grouped by day are shown underneath.

### Insights

- Switch between the last 7 days and this month. The last 7 days period is a rolling window ending today, so it always covers seven days.
- Most productive day, as a share of the period.
- Last 7 days and monthly totals, daily average, active days, session count.
- Current streak, longest session, busiest weekday, most productive time of day, top activity, pickups per hour.
- Daily chart for the last 7 days, weekly chart for the month.
- Latest 7-day moving average in the ledger, with a 7-day trend line below the chart.
- A fresh install shows an empty state that links back to Track.

## How it is built

```
model/
  Session.kt                  domain session, duration calculation
  SessionRepository.kt        start, finish, discard, observe
  FocusTimeDependencies.kt    process wide repository provider
  database/                   Room entity, DAO, database
  analysis/                   slicing, metrics, period and time of day types
  sensor/                     accelerometer Flow and the face-down detector
  format/                     clock, duration and date formatting

viewmodel/
  TrackUiState.kt             running session, totals, history
  TrackViewModel.kt           timer clock, start, finish, discard
  InsightsUiState.kt          period, today, report
  InsightsViewModel.kt        combines sessions with the period

view/
  FocusTimeAnalysisScreen.kt  tabs and the entry into both routes
  TrackScreen.kt              timer, input, history, seven day chart
  InsightsScreen.kt           hero metric, ledger, chart
  components/                 timer ring, bar chart
  theme/                      colour, type, easing
```

Data flow:

```
Room DAO ──Flow──▶ SessionRepository ──Flow──▶ ViewModel ──StateFlow──▶ Compose
                                                   ▲
                                          user intents (start, finish, discard)
```

The ViewModel owns no Android views. The timer lives in `TrackViewModel`: a single coroutine ticks once a second while a session is running, and elapsed time is always read back from the stored start instant instead of a counter. Both ViewModels also receive a tick at the next local midnight, computed from the injected `Clock` in its zone, so an idle app moves to the new day without user action. There is at most one wake up per day and no polling. Track state is built on `Dispatchers.Default` through `flowOn`, and Insights analysis runs on the same injected `computeDispatcher`, while UI state is still collected on main in `viewModelScope`.

## How the metrics are defined

| Metric | Definition |
|--------|------------|
| Last 7 days period | Rolling window of the last 7 days including today, not the calendar week from Monday |
| Session slice | A session split at local midnight, so an overnight session counts on both days |
| Daily average | Period total divided by the days elapsed so far in the period |
| 7-day moving average | For each day in the period, the mean daily focus time of that day and the six days before it, counting missing days as zero and including days before the period start |
| Active days | Days in the period with at least one second tracked |
| Most productive day | Day with the largest total in the period |
| Busiest weekday | Weekday with the highest average per occurrence in the period: total time for that weekday divided by every occurrence of that weekday in the period, with empty days counting as zero, ties going to the earlier weekday (Monday first), and null when there is no tracked time in the period |
| Most productive time | Session start hour bucketed into Morning, Afternoon, Evening, Night |
| Current streak | Consecutive days with tracked time, ending today or yesterday |
| Top activity | Sessions grouped by title, case and spacing insensitive |
| Pickups per hour | Pickups of the sessions that overlap the period divided by the full hours of those sessions, and 0 when there is no tracked time. A pickup is one lift of a face-down phone that was put back down |

Sessions still running count up to the current instant.

## Design

- Geist typeface for the whole feature, bundled from the Open Font License.
- Warm paper background, ink text, one vermilion accent. No gradients, no glow, no purple.
- The tab underline follows the label, not the row.
- The last seven days and insights charts normalise to at least a thirty minute scale, so a one minute day looks like one minute.
- Motion is short and physical: 220 ms transitions with a strong ease out, press scale on the two primary actions, a breathing dot while a session runs.

## Demo data

Debug builds show a "Load 3 months of demo data" action under the new session form. It replaces every saved session with about three months of generated sessions: quiet weekends, a few rest days, varied titles, and morning, afternoon and evening starts. Release builds never expose it.

The generator lives in `model/demo/DemoDataSeeder.kt`. Unit tests cover the quarter range, the absence of overlaps, and determinism. Use it before a demo, then start a real session if you want a live timer on screen.

## Testing

```bash
./gradlew :tristan-focus-time-analysis:testDebugUnitTest
./gradlew :tristan-focus-time-analysis:lintDebug
```

Unit tests cover day slicing, period boundaries, the midnight split, streaks, weekday averaging, running sessions, and time formatting.

## Rules

The same rules as the rest of the repository apply: only this folder changes, `FocusTimeAnalysisMain` is never deleted or renamed, and no secrets are committed.
