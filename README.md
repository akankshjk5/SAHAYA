# Sahaaya

**An Intelligent Co-Care System for Dementia Monitoring**

Sahaaya (*sahāya* — support) is an Android app that turns the phone a family
already owns into a passive monitoring system for someone living with dementia.
It does not replace the caregiver. It stands beside them.

> Major Project — NMAM Institute of Technology, Nitte
> Department of Information Science & Engineering · 7th Semester · Team 36
> Ibbani H G (NNM23IS077) · Chirag Rai (NNM23IS037)
> Guide: Dr. Karuna Pandit

---

## The problem

Existing dementia-monitoring products each solve one risk — a fall, or a
wander, or a missed dose — usually on hardware most Indian families do not own,
and almost always stopping short of the person who has to act. The caregiver
finds out late, or not at all.

Sahaaya puts fall detection, safe-zone monitoring, inactivity detection and
medication reminders in one app, on an ordinary Android phone, with the
caregiver connected to all of it.

## Status

| Phase | Scope | State |
|---|---|---|
| **Phase 1** | Multi-module architecture, Firebase, Hilt, Material 3 design system | ✅ Complete |
| **Phase 2** | Authentication, roles, dashboards, profiles, emergency contacts, patient↔caregiver pairing | ✅ Complete |
| Phase 3 | Fall detection, GPS geofencing, inactivity detection, medication reminders | Planned |
| Phase 4+ | AI prediction, smartwatch, analytics, clinician portal | Planned |

Phases 1 and 2 build the substrate every later phase needs: an identity, a
consented caregiver link, a live push token and a device that can write events.
Nothing in Phase 3 requires the architecture to change — see
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#extension-points-for-sahaaya-360).

## What works today

**Both roles**
- Email/password registration and sign-in, with a permanent role chosen at sign-up
- Password reset
- Live profile editing, synchronised across devices through Firestore
- Dark mode, and a type ramp and touch targets sized for older users

**Patient**
- Dashboard leading with who is watching over them, in plain words
- Profile with clinical detail: stage, diagnosis date, allergies, notes, address
- Up to five emergency contacts in a defined calling order
- Generate a 15-minute pairing code to read out to a caregiver
- See every linked caregiver, and remove any of them

**Caregiver**
- Dashboard listing linked patients
- Link a patient by entering their code
- Read-only view of a linked patient's profile and emergency contacts
- Unlink, with confirmation
- "Available for alerts" switch for handover between caregivers

## Screens

| | Patient | Caregiver |
|---|---|---|
| **Auth** | Role selection → Register → Sign in → Forgot password | same |
| **Home** | Care circle, profile prompt, quick actions | Linked patients, add patient |
| **Profile** | Editable, incl. clinical detail | Editable, incl. availability |
| **Pairing** | Show code + linked caregivers | Enter code |
| **Contacts** | Add / edit / delete, priority order | Read-only view |

## Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin 2.2.21 |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture · MVVM · Repository pattern |
| DI | Hilt 2.57.2 (KSP) |
| Async | Coroutines + Flow / StateFlow |
| Navigation | Navigation Compose |
| Backend | Firebase Auth · Cloud Firestore · Cloud Messaging |
| Build | AGP 8.13.2 · Gradle 8.14.3 · version catalog |
| SDK | min 26 (Android 8.0) · target/compile 36 |

Everything in the stack is free at our scale and needs no hardware beyond the
phone — which is what makes the system deployable in a real household.

## Getting started

**Requirements:** Android Studio (Ladybug or newer), JDK 17+, a Firebase project.

```bash
git clone https://github.com/hgibbani/majorprojectSahaaya.git
cd majorprojectSahaaya
```

Then add your Firebase config — the app will not build without it:

1. Create a Firebase project and add an Android app with package name
   `com.sahaaya.app`
2. Download `google-services.json` into `app/`
3. Enable **Email/Password** auth and **Firestore**
4. Deploy the rules: `firebase deploy --only firestore:rules`

Full walkthrough: **[docs/FIREBASE.md](docs/FIREBASE.md)**

```bash
./gradlew assembleDebug     # build
./gradlew test              # unit tests
./gradlew installDebug      # install on a connected device
```

To try pairing you need two accounts — register a patient and a caregiver, then
use the code from the patient's "Link a caregiver" screen. Two devices, or one
device and an emulator, work equally well.

## Project structure

```
:app                  Application, MainActivity, root NavHost, session routing
:core                 Outcome/AppError, dispatchers, validators   (pure Kotlin)
:domain               Models, repository contracts, use cases     (pure Kotlin)
:data                 Repository implementations, DTO mapping, DI bindings
:firebase             Auth/Firestore/FCM sources, error mapping, security rules
:common               Material 3 design system, accessible components
:feature:auth         Role selection, register, sign in, reset
:feature:dashboard    Patient and caregiver home screens
:feature:profile      Both profiles, emergency contacts
:feature:pairing      Code generation and redemption
docs/                 Architecture, Firebase model, navigation, roadmap
```

Dependencies point inward. `:domain` knows nothing about Android or Firebase,
and `:firebase` is the only module that imports `com.google.firebase`.

## Design decisions worth knowing

Fuller reasoning lives in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md); the
short version:

- **Failures are values, not exceptions.** Every repository returns
  `Outcome<T>` carrying an `AppError`. In an app where a swallowed exception
  means a missed alert, the compiler should force the question.
- **Pairing is the consent record.** A caregiver reaches a patient's data only
  while an `active` pairing exists. Revoking it revokes access server-side,
  immediately, without the caregiver's app cooperating.
- **Identity is separate from clinical data.** `users/{uid}` holds a name and a
  role; `patients/{uid}` holds the diagnosis. Being able to see one should not
  imply being able to see the other.
- **Codes exclude I, O, 0 and 1.** They are read aloud, over a phone, sometimes
  by someone who is already confused.
- **The type ramp is one step larger than Material 3's default** and nothing is
  below 14sp; touch targets are 56dp rather than 48dp. The patient side is used
  by people with reduced near vision and, often, tremor.
- **No dynamic colour.** Red means emergency here. Letting the wallpaper
  repaint it would break the one visual rule the app relies on.

## Documentation

| Document | Contents |
|---|---|
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | Layers, module graph, patterns, extension points |
| [FIREBASE.md](docs/FIREBASE.md) | Setup, every collection and field, security model, pairing sequence |
| [NAVIGATION.md](docs/NAVIGATION.md) | Session states, auth flow, route map, back-stack rules |
| [ROADMAP.md](docs/ROADMAP.md) | What each phase adds and where it plugs in |

## Licence

Academic project. Not licensed for clinical use.
