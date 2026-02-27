# Squid Math: Equation Swap (Native Android)

This repository contains a native Android (Kotlin + Jetpack Compose) implementation scaffold for the educational puzzle game specification.

## Requirements Source

Full product and technical requirements are documented in `requirement.md`.

## Implemented in this scaffold

- Native Android app module (`app`) with Kotlin.
- Modular architecture with clear separation:
  - `GridManager`
  - `EquationValidator`
  - `GameStateController`
  - `AbilityManager`
  - Compose UI (`GameScreen`) + `GameViewModel`
- Grid-based swap logic:
  - Orthogonal swap validation
  - Invalid swap revert
  - Equation scan on full board (horizontal + vertical)
  - Pop -> gravity -> refill -> re-scan cascades
- Supported equation patterns through dynamic expression evaluation:
  - `1=1`
  - `A+B=C`
  - `C=A+B`
  - `A+B=C+D`
- Difficulty presets:
  - Easy: numbers 1-5, operators +,-, 120s
  - Medium: numbers 1-9, operators +,-, 180s
  - Hard: numbers 1-9, operators +,-,*, 240s
- Abilities:
  - Help: highlights a valid swap suggestion
  - Freeze: pauses timer progression for a duration
- Economy logic:
  - Coin rewards by equation length
  - Combo chain bonus applied during cascades
- Unit tests for validator and swap/cascade behavior.

## Project structure

- `app/src/main/java/com/squidmath/equationswap/game`: validator/evaluator/grid logic
- `app/src/main/java/com/squidmath/equationswap/state`: game loop and state machine control
- `app/src/main/java/com/squidmath/equationswap/abilities`: abilities and cooldown state
- `app/src/main/java/com/squidmath/equationswap/ui`: Compose screen and view model
- `app/src/test/java/com/squidmath/equationswap/game`: JVM tests for core gameplay logic

## Build

Open in Android Studio and sync Gradle. Then run app on device/emulator.

## Next production steps

1. Replace placeholder art with full dark geometric visual assets and animations.
2. Implement tutorial flow overlays and scripted user guidance.
3. Integrate persistence (`DataStore`/Room) for coins, hearts, and upgrades.
4. Add level pack data format (JSON/Room) with shaded-cell layouts and unlock progression.
5. Add ad mediation hooks (rewarded/interstitial) per monetization rules.
6. Expand equation grammar for future patterns (e.g. `A-B+C=D`) via parser extension.
