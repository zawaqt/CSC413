# M8 decisions — AI-assisted English draft

This draft describes the current code and its tests. It was written with AI
assistance. The student confirmed review on December 2, 2026. No student-written
revisions have been recorded yet.

## 1. Castling rights

**Context.** The board shows where the pieces are now, but it does not show
whether a king or rook moved earlier. A king can move away and return to the
same square, but it still loses the right to castle.

**Options.** One option is to use four boolean values, one for each castling
right. Another option is to store the four rights in one integer, using a
different bit for each right. The separate comparison version uses booleans,
which are easier to read, but need more fields.

**Decision.** The main version uses an integer mask in
`engine/PositionState.java`. `Game` keeps this state. When a king moves, both
rights for its color are removed. When a rook moves from its home corner, or
is captured there, only that rook's right is removed. Returning a piece to its
old square does not give the right back.

**How we'd know it's wrong.** `SpecialMovesTest` checks all four castles,
pieces returning home, captured rooks, and undo. Kiwipete should have 48 legal
moves at depth 1, 2,039 at depth 2, and 97,862 at depth 3. Wrong rights can
change these counts.

## 2. En passant availability

**Context.** En passant depends on the previous move. The board alone cannot
tell whether the pawn beside another pawn has just moved two squares. The
capture is available only on the next turn.

**Options.** One option is to check the last move in the history each time.
Another option is to keep the skipped square in the current state. Keeping
the square also works when loading a FEN position, because a loaded game has
no list of earlier moves.

**Decision.** `PositionState.enPassantTarget` stores the skipped square, or
`null` when there is no chance to capture en passant. A two-square pawn move
sets this target. Other moves clear it. `MoveGenerator.addEnPassant` uses the
target to create a possible capture, and the normal king-safety check decides
whether it is legal.

**How we'd know it's wrong.** `SpecialMovesTest` checks that the chance expires
and that undo restores it. It also checks a capture that would expose the
king along a rank. Position 3 must give 2,812 nodes at depth 3 and 43,238 at
depth 4. Before en passant was added, those counts were 2,810 and 43,087.

## 3. Special move representation and undo

**Context.** The old move code moved only one piece and removed a captured
piece from the destination square. Castling moves two pieces. En passant
captures a pawn on a different square, so both assumptions needed to change.

**Options.** One option is to let the board guess the special move from the
piece type and its source and destination. Another option is to put the extra
information in `Move`. For undo, the engine could try to rebuild the old
rights, or save the old state before each move.

**Decision.** `model/Move.java` stores the captured square in `capturedAt`.
For castling, it also stores the rook and its two squares. `Board.apply` and
`Board.undo` use this information to move and restore the pieces. In
`engine/Game.java`, each `PlayedMove` saves the previous `PositionState`.
Undo restores that saved state instead of guessing what the rights were.

**How we'd know it's wrong.** The tests check that undo restores the same
piece objects, board, turn, history, castling rights, and en passant target.
`PerftTest` runs all eleven published counts and repeats them on the same
game. Another test starts with a nonempty history and an active en passant
target, then checks that perft leaves everything unchanged.

## Agent-inspected baseline facts (not student-authored answers)

| Location before M8 | Stored/received data | Missing data/assumption |
|---|---|---|
| `Game` fields | Board, side to move, List of Move | Loaded castling rights and en passant opportunity |
| `Move` record | from, to, moved, captured, promotesTo | Off-destination capture square and second piece movement |
| `Board` fields | Piece grid | Game history |
| `Board.apply` / `undo` | Move only | One mover, capture at destination |
| `MoveGenerator.legalMoves` | Board and Color | No history parameter |

_The draft above is AI-assisted. The tables provide supporting facts, not
evidence that the student personally performed a review._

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
