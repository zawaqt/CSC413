# M8 decisions — student responses pending

## 1. Castling rights

**Context.** _Student response._

**Options.** _Student response: at least two representations._

**Decision.** _Student response with file/class references._

**How we'd know it's wrong.** _Student response with a test/count._

## 2. En passant availability

**Context.** _Student response._

**Options.** _Student response: at least two ways to retain the previous move._

**Decision.** _Student response with file/class references._

**How we'd know it's wrong.** _Student response with a test/count._

## 3. Special move representation and undo

**Context.** _Student response._

**Options.** _Student response: at least two move/undo representations._

**Decision.** _Student response with file/class references._

**How we'd know it's wrong.** _Student response with a test/count._

## Agent-inspected baseline facts (not student-authored answers)

| Location before M8 | Stored/received data | Missing data/assumption |
|---|---|---|
| `Game` fields | Board, side to move, List of Move | Loaded castling rights and en passant opportunity |
| `Move` record | from, to, moved, captured, promotesTo | Off-destination capture square and second piece movement |
| `Board` fields | Piece grid | Game history |
| `Board.apply` / `undo` | Move only | One mover, capture at destination |
| `MoveGenerator.legalMoves` | Board and Color | No history parameter |

_Fill the three response sections personally after reviewing implementation
and tests. Agent facts must not be submitted as the student's own prose._

## Agent-verified implementation references

| Subject | Retained implementation | Alternative for comparison | Verification |
|---|---|---|---|
| Rights | `engine/PositionState.java:9`, immutable integer mask; transition `:31`, corner handling `:51` | `m8-state-comparison`, `engine/comparison/AlternativePositionState.java:15`, four booleans | `SpecialMovesTest:18`, `:63`, `:76` |
| En passant | Nullable `Position` in `PositionState`; new skipped-square target on double step, null after other moves | `Optional<Position>` in comparison record | `SpecialMovesTest:91`, `:110`, `:122` |
| Move data | `model/Move.java:36` castle factory; `:42` en passant factory; capturedAt and rook metadata | Inferring special cases during apply versus explicit move data (not implemented as a second engine) | `SpecialMovesTest:18`, `:91` |
| Undo | `engine/Game.java:28` PlayedMove contains previous immutable state; `:148` restores it | Immutable state snapshot also possible with boolean representation | `SpecialMovesTest:130` |
| Board mutation | `model/Board.java:32` apply; `:48` undo | Off-destination capture and two-piece movement represented explicitly | `SpecialMovesTest:18`, `:91` |
| Legality | `engine/MoveGenerator.java:66` castling transit trial; `:103` en passant candidates; normal own-king filter after full board mutation | Existing board-only API retains no-history behavior | `SpecialMovesTest:49`, `:57`, `:122` |

Reference paths in this table are relative to
`src/main/java/edu/sfsu/csc413/chess/`, or to
`src/test/java/edu/sfsu/csc413/chess/engine/` for test methods.
