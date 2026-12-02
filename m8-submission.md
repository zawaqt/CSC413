# M8 submission — AI-assisted English draft

_This is an AI-assisted draft based on the code and recorded checks. It is not
a claim that the student wrote the code or completed the review without help.
The student confirmed review on December 2, 2026. No student-written revisions
have been recorded yet; the own-words requirement remains pending._

## 1. Group

Alone, based on the project information provided. No groupmates were named,
and no other student's code was used in the recorded work.

## 2. Tools

The coding tool was OpenAI Codex with GPT-6. Codex helped inspect the old
engine, generate the code and tests, compare two state designs, and run the
checks. Maven and JUnit ran the Java tests. The Python package `chess` version
1.11.2 was used as an independent source of legal moves when a count was wrong.
Computer Use was used to check the real Swing window. These implementation
and verification steps were carried out by the coding agent.

## 3. The gap

Before M8, the board remembered the current piece positions. `Game` also
kept the side to move and a list of earlier moves. However, there was no
current record of castling rights or an en passant target loaded from FEN.
`MoveGenerator.legalMoves` received only a board and a color, so it could not
answer questions about this missing history.

The first code check also found two assumptions in `Board.apply` and
`Board.undo`: one move changed one piece, and a captured piece was on the
destination square. Castling and en passant break these assumptions.

The changes affected `Game`, `MoveGenerator`, `Move`, and `Board`, as the
initial check suggested. New classes were `PositionState`, `Fen`, and `Perft`.
The existing views and `GameController` did not need changes. One detail that
also needed care was restoring the exact old rights and target after undo,
especially when a position had been loaded from FEN.

## 4. Requests

The request was to follow the M8 handout. The work was divided into smaller
steps, with tests after each step:

1. Add the eleven published perft tests and record the old engine's counts.
2. Add FEN loading, current history state, and the perft entry point.
3. Add castling, then en passant, while keeping the earlier tests unchanged.
4. Check special-move undo and both views, then compare another state design.

This list describes the actual work stages. It is a summary, not a claim that
four separate prompts with these words were sent. The original handout link
and the exact request for the comparison run are recorded in the appendix.

The results were working `Fen.load` and `Perft.count` methods, a state record,
special-move data in `Move`, and new tests. The separate comparison run
returned a state class with four boolean rights and an optional target square.

## 5. The first red

The first new test did not compile because `Fen` and `Perft` did not exist
yet. It was committed before any rule changes, in commit `a86c92f`.

A separate check of the old rules gave the correct start-position counts:
20, 400, 8,902, and 197,281. Kiwipete gave 46, 1,865, and 86,585, instead of
48, 2,039, and 97,862. Position 3 was correct at depths 1 and 2, but gave
2,810 and 43,087 at depths 3 and 4, instead of 2,812 and 43,238.

After the FEN and perft entry points were added, the same five count cases
failed in JUnit. The earlier 88 tests still passed. This showed that the new
tests could find the missing rules without breaking the old behavior.

## 6. A bug perft found

After castling was added, Kiwipete depth 1 was correct at 48. At depth 2,
the result was 2,038 instead of 2,039. Dividing the count by the first move
showed that `a2a4` had 43 replies, while the independent checker had 44.

The position after that move was:

```text
r3k2r/p1ppqpb1/bn2pnp1/3PN3/Pp2P3/2N2Q1p/1PPBBPPP/R3K2R b KQkq a3 0 1
```

The missing reply was `b4a3`. Black could capture en passant after White's
two-square pawn move. At this checkpoint, en passant had not been added yet,
so this was a missing feature in an unfinished version.

The fix added en passant candidates using the saved target square. The move
also records the captured pawn's real square. After the fix, Kiwipete depth 2
was 2,039, and the checker found no missing or extra replies. All eleven
published counts then passed. These results came from the agent's recorded
checks; no extra bug was invented for this report.

## 7. Review

The following is an AI-assisted review of the implementation. It is not a
record of a separate student-only review. Source paths are relative to
`src/main/java/edu/sfsu/csc413/chess/`.

| Place | What it does and how it was checked | Decision |
|---|---|---|
| `engine/PositionState.java:31` | Removes castling rights after a king or rook move, or a home-rook capture. It also updates the en passant target. Tests cover returning pieces, captured rooks, and target expiration. | Kept. The rules are in one place, and the old state does not change. |
| `engine/MoveGenerator.java:66` | Checks the right, rook, empty squares, and the king's safety before adding a castle. Tests cover starting in check, crossing an attack, and a blocked path. | Kept. A clear path alone is not enough for a legal castle. |
| `engine/MoveGenerator.java:103` | Builds an en passant move from the saved target. The normal king-safety filter checks the board after both pawns leave their old squares. | Kept. The rank-exposure test catches a capture that would leave the king attacked. |
| `engine/Game.java:148` | Restores the board and the saved state during undo. A test starts with earlier moves and an active target, then checks every field and piece object after perft. | Kept. Undo uses a saved value instead of trying to guess the old rights. |
| `engine/Perft.java:11` | Copies the legal moves and takes each move back in a `finally` block. All eleven counts are checked twice on the same game. | Kept. Counting must not change the game given by the caller. |

## 8. Comparison

The main version stores four castling rights in one integer mask. It stores
the en passant square as a `Position`, or `null` when there is none. The second
run, on `m8-state-comparison`, uses four named boolean fields and
`Optional<Position>`. Both versions use state values that do not change, so
an old value can be saved for undo.

The boolean version makes each right easy to read. The mask version is more
compact, but a reader must understand the flag constants and bit operations.
The main version keeps these operations inside `PositionState`, so other
classes can use methods such as `mayCastle`.

For this implementation, keeping the mask version avoids changing the working
integration with `Game`. The boolean version is a useful alternative for
readability, but its comparison run only tested state changes, not a complete
second engine. It passed 37 separate checks. No speed comparison between the
two designs was made. The student should confirm their own maintenance
preference after reading both versions.

---

# Agent-generated factual appendix

## Baseline and checkpoints

| Fact | Recorded value |
|---|---|
| Official handout | https://goleador.github.io/CSC413/guide.html?d=assignments/m8-special-moves/handout |
| Starting main | `235b26b` |
| Starting tests | 88 passed, including all 83 course tests and 5 M7 view tests |
| Upstream release | `git fetch upstream --tags` / `git ls-remote --tags upstream`: latest `m7`; no `m8` tag at work time |
| First red-test commit | `a86c92f` |
| Initial red | Compile failure: missing `Fen` and `Perft` entry points |
| First runnable checkpoint | `6adcfb8`; 99 tests, 5 failures, all 88 earlier tests passed |
| Castling checkpoint | `d81b0e9`; Kiwipete 48 / 2038 / 97766; Position 3 still 14 / 191 / 2810 / 43087 |
| En passant checkpoint | `21cd7e6`; 120 tests passed (88 earlier + 11 perft + 21 edge cases) |
| View-integration checkpoint | `60f8758`; 124 tests passed, no skips |
| Agent/model | Codex / GPT-6; coordinator plus fresh state-comparison subagent |
| Oracle | `chess` 1.11.2, independently installed under ignored `target/m8-oracle`; no project dependency or pom change |
| English draft | AI-assisted, approximately IELTS 5.5; student confirmed review on December 2, 2026; own-word revisions not yet recorded |
| M7 human-only step / submit-m7 | Still pending, unchanged by M8 |

### Unmodified M7 rules: baseline counts

Temporary JDK baseline traversal: `BoardFactory.fromFen`, `new Game(board,
Color.WHITE)`, existing legal moves, play, undo. FEN rights/target ignored by
the old engine. No rule changes at measurement time.

| Position | Depth | Actual before M8 | Published |
|---|---:|---:|---:|
| Start | 1 | 20 | 20 |
| Start | 2 | 400 | 400 |
| Start | 3 | 8902 | 8902 |
| Start | 4 | 197281 | 197281 |
| Kiwipete | 1 | 46 | 48 |
| Kiwipete | 2 | 1865 | 2039 |
| Kiwipete | 3 | 86585 | 97862 |
| Position 3 | 1 | 14 | 14 |
| Position 3 | 2 | 191 | 191 |
| Position 3 | 3 | 2810 | 2812 |
| Position 3 | 4 | 43087 | 43238 |

### Retained implementation: exact entry-point measurements

`Fen.load(String)` followed by `Perft.count(Game,int)`; JDK 25, standalone
process with 512 MB heap. Wall times are single measurements, not benchmarks.

| Position | Depth | Nodes | Milliseconds |
|---|---:|---:|---:|
| Start | 1 | 20 | 10 |
| Start | 2 | 400 | 6 |
| Start | 3 | 8902 | 24 |
| Start | 4 | 197281 | 171 |
| Kiwipete | 1 | 48 | 0 |
| Kiwipete | 2 | 2039 | 3 |
| Kiwipete | 3 | 97862 | 84 |
| Position 3 | 1 | 14 | 0 |
| Position 3 | 2 | 191 | 0 |
| Position 3 | 3 | 2812 | 1 |
| Position 3 | 4 | 43238 | 23 |

## Divide evidence from the intentionally incomplete castling checkpoint

| Measurement | Actual | Independent oracle |
|---|---:|---:|
| Kiwipete depth 2 total | 2038 | 2039 |
| First move `a2a4`, depth 1 replies | 43 | 44 |
| Missing reply | `b4a3` | Legal en passant |
| Extra replies | none | none |
| After en passant implementation: total | 2039 | 2039 |
| After implementation: missing / extra replies | none / none | none / none |

Divided position, loaded with Black on turn and target a3:

```text
r3k2r/p1ppqpb1/bn2pnp1/3PN3/Pp2P3/2N2Q1p/1PPBBPPP/R3K2R b KQkq a3 0 1
```

Relevant implementation: `MoveGenerator.addEnPassant` creates a capture with a
separate captured square; `Board.apply` removes that square before the normal
king-safety test. No intentionally introduced/reverted mutation was used;
perft did fail after the first implementation checkpoint.

## Request records

Original user-supplied assignment link:

> https://goleador.github.io/CSC413/guide.html?d=assignments/m8-special-moves/handout

The stages in section 4 are a summary of the recorded implementation work.
The following is the coordinator's exact request for the isolated comparison
run, rather than a prompt attributed to the student:

> Work ONLY in C:\Users\zawawa\Documents\ChatGPT\CSC413\target\m8-state-comparison on branch m8-state-comparison. Read AGENTS.md completely; its active M8 section explicitly authorizes this fresh comparison. Implement an isolated alternative history-state representation for M8, NOT a complete alternate engine: immutable AlternativePositionState using four named boolean castling-right fields and Optional<Position> for en passant, unlike coordinator's intended integer bitmask + nullable square. Offer transition operations from explicit move facts (piece type/color, source/destination, captured type/color and capture square) so you need not edit or depend on a new Move signature. King movement clears both rights; rook movement/capture at its own home corner clears relevant right; double pawn step yields skipped square; all other moves expire en passant. Preserve snapshots for undo by immutability. Add new tests or a scratch standalone verification covering all transitions and snapshot restoration, run those (baseline PerftTest references missing Fen/Perft and cannot compile at your branch; do NOT change/disable it or claim full suite passes). Do not read other worktrees or change model/controller/views/pom. Commit candidate source/tests, report commit, source line refs, real test outputs and comparison tradeoffs as facts, not student essay prose. Do not push; coordinator will. This is a comparison candidate only and will not be merged into main.

## Comparison candidate facts

| Item | Retained main | Second run |
|---|---|---|
| Branch / commit | Main, implementation checkpoints above | `m8-state-comparison` / `df113a1` |
| Class | `engine/PositionState.java:9` | `engine/comparison/AlternativePositionState.java:15` |
| Castling representation | Integer mask, four named flags | Four named boolean record components |
| En passant representation | Nullable Position | Optional of Position |
| Transition | `PositionState.after(Move):31` | `AlternativePositionState.afterMove(...):38` |
| Restore mechanism | `Game.PlayedMove` retains previous immutable snapshot | Candidate retains immutable snapshot; standalone stack verification |
| Tests | Complete engine perft and special move tests | 37 standalone checks passed |
| Full-engine integration in candidate | Not applicable | Not implemented; metadata-only comparison |
| Candidate Maven result | Not applicable | Compile failure on intentionally red PerftTest: Fen/Perft absent on comparison branch |
| Performance comparison | No comparative benchmark | No comparative benchmark |

## Source references for personal review

Paths relative to `src/main/java/edu/sfsu/csc413/chess/`:

| File and line | Agent-checked fact | Check |
|---|---|---|
| `engine/Fen.java:12` | Six fields; explicit side, rights and target; counters validated/ignored | `SpecialMovesTest:156`, `:165` |
| `engine/PositionState.java:31` | Next-state computation; rights removed for moved king/rook or captured corner rook; target reset | `SpecialMovesTest:63`, `:76`, `:110` |
| `engine/Game.java:28`, `:135`, `:148` | PlayedMove retains previous state; undo restores board, turn, history and snapshot | `SpecialMovesTest:130` |
| `engine/MoveGenerator.java:66` | Rights, matching rook, empty corridor, starting check, transit trial and final filter | `SpecialMovesTest:18`, `:49`, `:57` |
| `engine/MoveGenerator.java:103` | En passant metadata added before own-king filter | `SpecialMovesTest:91`, `:122` |
| `model/Board.java:32`, `:48` | Explicit capture square and rook movement restored from Move data | Special move identity tests |
| `engine/Perft.java:11` | Legal list copied; each trial undone in finally; package-private generated-move path | All eleven PerftTest cases, repeated counts, nonempty-history snapshot test |

Test method line references above are in
`src/test/java/edu/sfsu/csc413/chess/engine/SpecialMovesTest.java`.

## View verification facts

| Check | Evidence |
|---|---|
| Console special moves | `SpecialMoveViewsTest:38`, existing ConsoleView and GameController |
| Swing special moves and Undo | `SpecialMoveViewsTest:70`, actual Swing buttons on EDT |
| Native Swing castling | Computer Use: select e1, g1; king g1 and rook f1 visible; Undo restores e1/h1 |
| Native Swing en passant | Computer Use: select e5, d6; d5 becomes empty; Undo restores e5/d5 |
| View/controller edits for M8 | None |
| Native showcase stderr | Empty for both scenarios |
| Temporary launcher | Ignored `target/M8Showcase.java`; Fen.load + unchanged GameController/SwingView |

## Pending before final submission

- [x] AI-assisted drafts for DECISIONS.md and sections 1–8 above.
- [x] Student confirmed review on December 2, 2026.
- [ ] Student own-word revisions of both documents.
- [ ] Explicit confirmation of code and factual appendix review (not specified in the review message).
- [ ] Final tests and submit-m8 tag after the required writing is complete.
