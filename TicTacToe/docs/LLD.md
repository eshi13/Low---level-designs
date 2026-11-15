# Tic-Tac-Toe — Low-Level Design (LLD)

## Scope (V1)

- Domain + game engine for **2 human players**, fixed **3×3**, alternate turns, win/draw detection, reset API.
- **Out of V1:** Console `GameView` / UI package. Presentation is a future consumer of the `Game` API.
- **Extensibility:** AI via `PlayerStrategy`; `GameConfig` for `boardSize` / `winLength`.

---

## 1. Functional Requirements (FR)

| ID | Requirement |
|----|-------------|
| FR-01 | Start a new game with two players (names + symbols X/O). |
| FR-02 | Expose current board state after every successful move (callers may render later). |
| FR-03 | Accept a move as row/col via API (**0-based** `Cell`). |
| FR-04 | Reject invalid moves (occupied cell, out of bounds, move when game over); turn does not advance; return reason in `MoveResult`. |
| FR-05 | Alternate turns starting with player assigned X. |
| FR-06 | Detect win: 3-in-a-row on any row, column, or diagonal. |
| FR-07 | Detect draw when board is full and no winner. |
| FR-08 | Set terminal status (winner or draw) and refuse further moves. |
| FR-09 | Support `reset()` / new game without recreating the process. |
| FR-10 | *(Extensibility)* Support plugging a non-human `PlayerStrategy` (AI) without changing `Game` core. |
| FR-11 | *(Extensibility)* `GameConfig` carries `boardSize` and `winLength` (V1 values: 3, 3). |

---

## 2. Non-Functional Requirements (NFR)

| ID | Requirement |
|----|-------------|
| NFR-01 | **Correctness:** Win/draw logic unit-testable with no UI dependency. |
| NFR-02 | **Modularity:** Domain (board/rules/game) has no console/UI types. |
| NFR-03 | **Extensibility:** New player types (AI) via Strategy; no `if (ai)` in `Game`. |
| NFR-04 | **Readability:** Clear package boundaries; SOLID-friendly naming. |
| NFR-05 | **Performance:** Negligible for 3×3; move validation and win check O(n) / O(n²) acceptable for small n. |
| NFR-06 | **API clarity:** `MoveResult` carries success/failure, status, and optional message for any future UI. |
| NFR-07 | **Testability:** Pure services for `Board`, `WinChecker`, `MoveValidator`. |

---

## 3. Package & class model

```text
src/
  Main.java
  com.tictactoe/
    model/
      Cell.java
      Symbol.java
      Player.java
      Board.java
      GameStatus.java
      Move.java
      MoveResult.java
      GameConfig.java
    strategy/
      PlayerStrategy.java
      HumanPlayerStrategy.java
      AiPlayerStrategy.java
    service/
      MoveValidator.java
      WinChecker.java
      Game.java
```

### Responsibilities

| Class | Role |
|-------|------|
| `Board` | n×n grid; place/get/full/empty/copy |
| `Player` | name, symbol, `PlayerStrategy` |
| `Game` | Orchestrator: `playMove`, `playTurn`, status, reset |
| `WinChecker` | Find winning symbol for configured win length |
| `MoveValidator` | Bounds, emptiness, game-in-progress |
| `HumanPlayerStrategy` | Placeholder; humans use `playMove(Cell)` from caller |
| `AiPlayerStrategy` | Stub for future AI (1B) |

### Class diagram

```mermaid
classDiagram
  direction TB
  class Game {
    -Board board
    -Player playerX
    -Player playerO
    -Player current
    -GameStatus status
    +start()
    +playMove(Cell) MoveResult
    +playTurn() MoveResult
    +reset()
  }
  class Board {
    -Symbol[][] grid
    +place(Symbol, Cell)
    +get(Cell) Symbol
    +isFull() boolean
  }
  class Player {
    -String name
    -Symbol symbol
    -PlayerStrategy strategy
  }
  class PlayerStrategy {
    <<interface>>
    +chooseMove(Board, Symbol) Cell
  }
  HumanPlayerStrategy ..|> PlayerStrategy
  AiPlayerStrategy ..|> PlayerStrategy
  Game --> Board
  Game --> Player
  Player --> PlayerStrategy
  Game --> WinChecker
  Game --> MoveValidator
```

---

## 4. Design patterns

| Pattern | Where | Why |
|---------|--------|-----|
| **Strategy** | `PlayerStrategy` / `HumanPlayerStrategy` / `AiPlayerStrategy` | Swap human vs AI without changing `Game`. |
| **State (lightweight)** | `GameStatus` + guards in `playMove` | Moves only when `IN_PROGRESS`. |
| **Facade / Orchestrator** | `Game` | validate → place → check win/draw → switch turn. |
| **Value Object** | `Cell`, `Move`, `MoveResult` | Immutable coordinates and outcome. |

UI Dependency Inversion is deferred until a real view exists.

---

## 5. Key APIs

```java
// Board
void place(Symbol symbol, Cell cell);
Symbol get(Cell cell);
boolean isCellEmpty(Cell cell);
boolean isFull();
int size();
Board copy();

// MoveValidator
boolean isValid(Board board, Cell cell, GameStatus status);
String reasonIfInvalid(Board board, Cell cell, GameStatus status);

// WinChecker
Optional<Symbol> findWinner(Board board, int winLength);

// PlayerStrategy
Cell chooseMove(Board board, Symbol symbol);

// Game
void start(Player p1, Player p2, GameConfig config);
MoveResult playMove(Cell cell);
MoveResult playTurn();
GameStatus getStatus();
Board getBoard();
Player getCurrentPlayer();
void reset();
```

**Human path (V1):** caller → `game.playMove(cell)`.  
**AI path (future):** `game.playTurn()` → `strategy.chooseMove(...)`.

---

## 6. Sequence: one turn

```mermaid
sequenceDiagram
  participant Caller as Main_or_FutureUI
  participant Game
  participant Validator as MoveValidator
  participant Board
  participant Win as WinChecker

  Caller->>Game: playMove(cell)
  Game->>Validator: isValid(board, cell, status)
  alt invalid
    Game-->>Caller: MoveResult rejected
  else valid
    Game->>Board: place(symbol, cell)
    Game->>Win: findWinner(board)
    alt win or draw
      Game->>Game: setStatus
    else continue
      Game->>Game: switch current player
    end
    Game-->>Caller: MoveResult accepted plus status
  end
```

---

## 7. Extension points

### AI opponent (1B)

1. Implement `AiPlayerStrategy.chooseMove` (e.g. random, then minimax).
2. Construct one `Player` with that strategy.
3. Use `Game.playTurn()` when it is the AI's turn (or always when strategy can choose).
4. No changes required inside win/validation core.

### Future UI

- Read `game.getBoard()`, `getStatus()`, `getCurrentPlayer()`.
- Call `playMove(cell)` / `playTurn()` and interpret `MoveResult`.
- No domain changes required for a console or GUI layer.

### Larger boards

- Pass `GameConfig(boardSize, winLength)` other than `(3, 3)`.
- `WinChecker` already scans for configurable win length.

---

## 8. Testing notes (NFR-01 / NFR-07)

Prefer unit tests on `WinChecker` and `MoveValidator` without any UI. JUnit is not wired in this IntelliJ starter yet; add a test source set when needed. Smoke path: `Main` exercises `playMove` through a short scripted game.
