# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project: Zestio — Multi-Role Gym Management & Trainee App

Android-native SaaS platform with four distinct user roles: **Gym Owner, Trainer, Dietitian, Trainee**. India-first (UPI, GST, WhatsApp), scaling globally. Full spec in `gemini-code-1779648143905.md`.

---

## Build & Development Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run all unit tests
./gradlew test

# Run tests for a specific module
./gradlew :feature:feature-trainee:test

# Run a single test class
./gradlew :feature:feature-trainee:test --tests "com.zestio.trainee.SomeTest"

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Lint all modules
./gradlew lint

# Lint a specific module
./gradlew :feature:feature-owner:lint

# Check code formatting (Ktlint)
./gradlew ktlintCheck

# Auto-fix formatting
./gradlew ktlintFormat

# Sync dependencies / check for issues
./gradlew dependencies
```

---

## Module Architecture

Strict multi-module Clean Architecture. Each layer only depends inward (feature → domain → data → core).

```
app/                        # Shell: DI graph root, MainActivity, top-level NavHost
core/
  core-ui/                  # Design system: ZestioTheme, color tokens, typography, shared Composables
  core-data/                # Retrofit client, Room database, DataStore, base repositories
  core-domain/              # Base UseCase, domain models, repository interfaces
  core-auth/                # AuthRepository, JWT/token management, role resolution
feature/
  feature-auth/             # Login, onboarding, role-select screen
  feature-owner/            # KPI dashboard, staff mgmt, POS, scheduling
  feature-trainer/          # Client roster, program builder, chat, payroll view
  feature-dietitian/        # Intake forms, meal plan builder, clinical library
  feature-trainee/          # Home dashboard, workout player, meal logger, progress, Health Connect
build-logic/                # Gradle convention plugins (android-library, compose-feature, etc.)
```

**Dependency rule:** `app` → `feature-*` → `core-domain` → `core-data`/`core-auth`. Feature modules must **never** depend on each other; cross-feature navigation uses the shared `NavigationRoutes` object in `app`.

---

## Key Technical Directives

### UI
- **Jetpack Compose only** — no XML layouts.
- All screens are `@Composable` functions exposed via a single `XxxNavGraph(navController)` entry point per feature module.
- `core-ui` holds the single source of truth for `ZestioTheme` (dark-mode-first, electric purple/cyan/coral palette). Never hardcode colors or text styles inside feature modules.

### Architecture per feature
- `ViewModel` (Hilt-injected) ← `UseCase` ← `Repository interface` (domain) ← `RepositoryImpl` (data).
- UI state is a single sealed `UiState` (Loading / Success / Error) observed via `StateFlow`.
- Side effects (navigation, snackbars) emitted via `SharedFlow` / `Channel`.

### Data & Offline-First
- **Room** is the single source of truth; network data is written to Room first, UI reads from Room.
- All Room entities are **tenant-scoped** (`gymId` foreign key on every table) — never query without a tenant filter.
- Use `WorkManager` for background sync jobs.

### Security & Compliance
- Dietitian module data (lab values, conditions) must use **EncryptedSharedPreferences** / SQLCipher for local storage.
- No PII in logs; strip before release with ProGuard rules.
- Multi-tenant isolation: Hilt provides a `TenantScope` — all repositories must inject `TenantContext` and scope queries accordingly.

### Payments & Integrations
- UPI: integrate via **Razorpay SDK** (or PhonePe PG) with a payment abstraction interface so the provider can be swapped.
- WhatsApp: use **WhatsApp Business Cloud API** (webhook-based); keep API keys in `local.properties` / GitHub Secrets, never committed.
- **Google Health Connect** is mandatory for v1 in the Trainee module.

### DI
- **Hilt** throughout. Each module exposes a `@Module` / `@InstallIn` pair. The `app` module aggregates them.
- Avoid `@Singleton` for anything tenant-scoped — use a custom `@TenantScoped` scope.

---

## Navigation

Top-level `NavHost` lives in `MainActivity`. After auth, the role is resolved and the user is deep-linked into the appropriate role graph:

| Role | Start destination |
|------|-------------------|
| `OWNER` | `owner/dashboard` |
| `TRAINER` | `trainer/roster` |
| `DIETITIAN` | `dietitian/clients` |
| `TRAINEE` | `trainee/home` |

Each role graph has its own bottom navigation bar defined inside its feature module.

---

## Design System (`core-ui`)

| Token | Value |
|-------|-------|
| Background | `#0A0A0F` |
| Surface | `#14141F` |
| Card | `#1C1C2E` |
| Primary (purple) | `#6C63FF` |
| Secondary (cyan) | `#00E5FF` |
| Tertiary (coral) | `#FF6B6B` |
| Success | `#4CAF50` |
| Text primary | `#FFFFFF` |
| Text secondary | `#9999BB` |

Typography uses **Inter** (headings) and **DM Sans** (body). Both bundled as downloadable fonts via `font-family` resources.

Reusable composable names follow `Zestio<Component>` convention (e.g., `ZestioCard`, `ZestioButton`, `ZestioProgressRing`).

---

## Development Phases (Implementation Order)

1. **Phase 1** — Gradle scaffold, version catalog, convention plugins, `core-ui` design system, `core-auth`, auth screen.
2. **Phase 2** — `feature-trainee` (Home, Workout Player, Meal Logger, Progress). `feature-owner` dashboard.
3. **Phase 3** — `feature-trainer` (Roster, Program Builder). `feature-dietitian` (Intake, Meal Plan Builder).
4. **Phase 4** — Google Health Connect, UPI/Razorpay, charts/animations, WhatsApp hooks.
