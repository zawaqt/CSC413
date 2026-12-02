package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Published M8 oracles, through the exact entry points used by the grader. */
class PerftTest {
    @ParameterizedTest(name = "{0}, depth {2}: {3}")
    @CsvSource(delimiter = '|', textBlock = """
            Start | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1 | 1 | 20
            Start | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1 | 2 | 400
            Start | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1 | 3 | 8902
            Start | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1 | 4 | 197281
            Kiwipete | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 1 | 48
            Kiwipete | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 2 | 2039
            Kiwipete | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 3 | 97862
            Position3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1 | 1 | 14
            Position3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1 | 2 | 191
            Position3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1 | 3 | 2812
            Position3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1 | 4 | 43238
            """)
    void publishedCountAndUnchangedGame(String name, String fen, int depth, long expected) {
        Game game = Fen.load(fen);
        String before = game.board().toString();
        var side = game.sideToMove();
        var history = game.history();

        assertEquals(expected, Perft.count(game, depth), name);
        assertEquals(before, game.board().toString(), "board restored");
        assertEquals(side, game.sideToMove(), "turn restored");
        assertEquals(history, game.history(), "history restored");
        assertEquals(expected, Perft.count(game, depth), "repeat count must be identical");
    }
}
