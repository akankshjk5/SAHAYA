# Roadmap

Phases 1 and 2 are complete. This records what each later phase adds, where it
attaches, and what Phase 2 deliberately put in place so that it can.

## Phase 3 — Detection

The point of the project. Everything before it exists so that these four can be
built without restructuring anything.

### Fall detection

- **New module:** `:feature:monitoring`, plus a `FallDetector` in a new
  `:sensor` module wrapping `SensorManager`.
- **Approach:** free-fall (magnitude below ~0.5g) → impact (above ~2.5g) →
  orientation change → a confirmation window before the alert fires.
- **Why the confirmation window matters:** threshold-only detectors are what
  give existing products their false-alarm rate, and an alert that cries wolf
  gets muted — after which the system is worse than nothing.
- **Writes to:** `patients/{uid}/events/{eventId}` — collection name already
  fixed in `FirestoreCollections`, security rules already written and closed.

### GPS geofencing

- Adds a safe-zone (centre + radius) to `PatientProfile`; that document and its
  caregiver-read rule already exist.
- Uses the Geofencing API rather than continuous polling, for battery.
- Boundary crossings become events in the same collection.

### Inactivity detection

- Activity Recognition API plus a no-movement timer.
- Threshold defaults keyed off `DementiaStage`, which Phase 2 captures for
  exactly this reason.

### Medication reminders

- New `reminders` sub-collection under the patient.
- `AlarmManager` for exact prompts, `WorkManager` for the missed-dose report
  back to the caregiver.

### Alert delivery

- A Cloud Function watching `patients/{uid}/events`, resolving active pairings,
  and sending to `users/{uid}.fcmTokens`.
- Nothing about this needs Phase 2 to change: tokens are registered at sign-up
  rather than on first alert, so every account already has a live token before
  the first fall.
- Escalation walks `EmergencyContact.priority` in order, and skips caregivers
  with `isAvailableForAlerts = false`.

## Phase 4 — Intelligence

- On-device classifier (TensorFlow Lite) trained on public fall datasets, run
  alongside the threshold detector to cut false alarms further.
- Caregiver analytics: mobility, sleep and adherence trends over the event
  history Phase 3 accumulates.
- Multi-caregiver escalation with acknowledgement — if nobody responds within
  N minutes, move to the next contact.

## Phase 5 — Sahaaya 360

- **Clinician access.** A new `Role` entry. Every role-dependent decision in the
  app is an exhaustive `when` over `Role`, so adding a case produces compile
  errors at precisely the places that need a decision rather than silently
  defaulting.
- Hospital integration, smartwatch companion, voice assistant.
- Predictive risk scoring over accumulated event history.

## What Phase 2 deliberately left in place

| Thing | Looks unused today | Exists because |
|---|---|---|
| `fcmTokens` as an array | Only registered, never sent to | A caregiver with a phone and a tablet must get alerts on both |
| `patients/{uid}/events` rules | No events written yet | The collection is closed before the first write, not after |
| `DementiaStage` | Only displayed | Phase 3 keys inactivity thresholds off it |
| `EmergencyContact.priority` | Only ordering a list | Phase 3 walks it as an escalation chain |
| `isAvailableForAlerts` | Only a switch | Phase 3 uses it to route alerts during handover |
| `primaryCaregiverId` | Unset | Phase 3 alert ordering |
| Emergency notification channel | No emergency notifications yet | Channels cannot be created retroactively for a notification already sent |

## Not planned

- **Camera or audio monitoring.** Rejected on privacy grounds. It is the single
  most common reason families abandon monitoring products, and Sahaaya's whole
  argument is that a phone's motion sensors are enough.
- **Raw sensor streams leaving the device.** Detection runs on-device; only
  events are uploaded. This is the answer to the privacy question, and it also
  keeps Firestore costs flat.
