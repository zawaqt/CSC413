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
