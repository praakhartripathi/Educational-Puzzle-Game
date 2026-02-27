# Squid Math: Equation Swap - Product Requirements

## 1. Project Summary
Native Android educational puzzle game where players swap adjacent grid cells to create valid arithmetic equations.

- Platform: Native Android
- Preferred language: Kotlin (Java acceptable)
- Non-goals: Unity, Flutter, React Native, other hybrid frameworks

## 2. Core Concept
Players swap orthogonally adjacent cells containing numbers, operators, and `=` symbols.
When valid equations are formed, matched cells pop, coins are awarded, gravity refills the board, and shaded objective cells get cleared.

## 3. Core Gameplay Loop
1. Player swaps two adjacent cells.
2. System validates full grid for equations.
3. Valid equations pop with animation and rewards.
4. Cells are removed.
5. Gravity collapses columns.
6. New symbols spawn from top.
7. Grid re-validates until no equations remain.

- Multiple equations in one move must be supported (combo chain logic).
- Invalid swaps must auto-revert.

## 4. Grid System
- Default size: `8x8` (configurable).
- Cell contents:
  - Numbers (`1-9` depending on difficulty)
  - Operators (`+`, `-`, `*` depending on difficulty)
  - Equal sign (`=`)
- Only orthogonal swaps are allowed.

## 5. Equation Validation
- Horizontal and vertical linear equations only.
- No branching.
- Sequence length range: 3 to 7 cells.
- Dynamic evaluation of both sides of `=` required.

### MVP Patterns
- `1=1`
- `A+B=C`
- `C=A+B`
- `A+B=C+D`

### Future-Ready Pattern
- `A-B+C=D`

## 6. Difficulty Modes
Each level has Easy, Medium, Hard variants.

- Easy:
  - Numbers: `1-5`
  - Operators: `+`, `-`
  - Time: `2 minutes`
- Medium:
  - Numbers: `1-9`
  - Operators: `+`, `-`
  - Time: `3 minutes`
- Hard:
  - Numbers: `1-9`
  - Operators: `+`, `-`, `*`
  - Time: `4 minutes`

## 7. Levels and Progression
### Tutorial
Step-by-step guidance for:
- Swapping
- Equation formation
- Help button
- Timer mechanics
- Shaded objective cells

### Main Levels
- Levels contain Easy/Medium/Hard sublevels.
- Completing all three reveals full background image.
- Completing all three unlocks next level.

## 8. Win/Lose and Lives
- Player starts with `3 hearts`.
- Fail condition: timer expires before all shaded objective cells are cleared.
- On failure: lose `1 heart`.
- Game over after `3` failures.

## 9. Abilities
### Help
- Highlights one valid swap.

### Freeze Timer
- Base freeze: `10 seconds`.
- Upgrade path: `15`, `20`, `25` seconds.

### Future Abilities
- Shuffle board
- Remove symbol
- Double points
- Extra time

## 10. Economy and Scoring
- Coin rewards based on equation complexity:
  - `1=1` -> `1 coin`
  - `A+B=C` -> `2 coins`
  - `C=A+B` -> `2 coins`
  - Complex 7-cell equations -> `3 coins`
- Combo chain equations grant bonus coins.
- Coins can upgrade:
  - Freeze duration
  - Extra help uses
  - Extra hearts

## 11. UI/UX Requirements
### Main Menu
- Play
- Settings
- Shop
- Coin and heart display
- Dark geometric visual style

### In-Game UI
- Timer: top center
- Hearts: top left
- Coins: top right
- Help and Freeze buttons
- Cell highlight animations
- Pop animations
- Shaded objective indicators

## 12. Technical Architecture
Code must be clean, modular, and maintainable with clear separation of concerns.

Recommended components:
- GridManager / BoardManager
- EquationValidator
- GameStateController / GameStateManager
- AbilityManager
- UIController

State machine target:
- `Idle -> Swap -> Validate -> Pop -> Drop -> Re-Validate -> Idle`

## 13. Board Generation & Stability
- Board must always generate at least one valid move.
- Gravity and refill behavior must be deterministic and stable.

## 14. Data Model
### Cell Object
- `value`
- `row`
- `col`
- `backgroundType`
- `isHighlighted`

### Game State
- `timer`
- `score`
- `hearts`
- `coins`
- `level`
- `difficulty`

## 15. Monetization
- Rewarded ads:
  - Extra heart
  - Extra help
  - Freeze recharge
- Interstitial ads:
  - After tutorial completion
  - After level completion

## 16. Delivery Expectations
- Fully working native Android game
- Well-structured Kotlin or Java code
- Playable APK or AAB
- Logic documented and expandable

## 17. Production Phases
1. Core mechanics
2. Tutorial and UI
3. Levels and economy
4. Abilities and monetization
5. Polish and optimization
