# M8 submission — student writing pending

_Response fields below require the student's own words under the M8 handout.
The factual appendix is agent-generated verification data, not answers written
on the student's behalf. No final submit-m8 tag while these fields remain empty._

## 1. Group

_Student response: actual names/usernames, or alone._

## 2. Tools

_Student response: tools/model used, with accurate attribution._

## 3. The gap

_Student response: what was missing before the changes; predicted and actual
classes affected; anything missed. Baseline facts: DECISIONS.md appendix._

## 4. Requests

_Student response: quote the actual requests and describe what came back.
Known literal requests and the comparison dispatch appear below._

## 5. The first red

_Student response using the recorded first-run measurements below._

## 6. A bug perft found

_Student response: depth, differing first move, expected/actual, divided
position, cause, and fix. Distinguish an intentionally incomplete checkpoint
from an unexpected bug; do not invent a failure or a personal observation._

## 7. Review

_Student response: at least three file/line references, meaning, checks, and
kept/changed/rejected decisions after reading the actual diff._

## 8. Comparison

_Student response: compare the retained snapshot/mask representation with the
isolated second candidate, then give your own maintenance preference and why._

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
| Student-authored responses | Pending |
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

## Literal request evidence

User request 1:

> https://goleador.github.io/CSC413/guide.html?d=assignments/m8-special-moves/handout

User follow-up authorizing the new milestone's scope:

> 按照給你的連結裡的規則處理就好

Coordinator-to-comparison-agent dispatch, word for word:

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

- [ ] Student-authored three decision entries in DECISIONS.md.
- [ ] Student-authored responses to sections 1–8 above.
- [ ] Student review of code and factual appendix.
- [ ] Final tests and submit-m8 tag after the required writing is complete.
