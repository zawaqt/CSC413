package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SpecialMovesTest {
    private void play(Game game, String... notations) {
        for (String notation : notations) game.play(game.findLegalMove(notation).orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"w,e1g1,h1,f1", "w,e1c1,a1,d1", "b,e8g8,h8,f8", "b,e8c8,a8,d8"})
    void allFourCastlesMoveAndRestoreBothIdentities(String side, String notation, String rookFrom, String rookTo) {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R " + side + " KQkq - 0 1");
        Move move = game.findLegalMove(notation).orElseThrow();
        Piece king = move.moved();
        Piece rook = game.board().pieceAt(Position.parse(rookFrom));
        PositionState before = game.positionState();
        String placement = game.board().toString();
        assertTrue(move.isCastle());
        game.play(move);
        assertSame(king, game.board().pieceAt(move.to()));
        assertSame(rook, game.board().pieceAt(Position.parse(rookTo)));
        assertTrue(game.board().isEmpty(Position.parse(rookFrom)));
        assertFalse(game.positionState().mayCastle(king.color(), true));
        assertFalse(game.positionState().mayCastle(king.color(), false));
        assertEquals(move, game.undoLastMove().orElseThrow());
        assertEquals(placement, game.board().toString());
        assertSame(rook, game.board().pieceAt(Position.parse(rookFrom)));
        assertSame(king, game.board().pieceAt(move.from()));
        assertSame(before, game.positionState());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            4r2k/8/8/8/8/8/8/4K2R w K - 0 1 | e1g1
            5r1k/8/8/8/8/8/8/4K2R w K - 0 1 | e1g1
            6rk/8/8/8/8/8/8/4K2R w K - 0 1 | e1g1
            7k/8/8/8/8/8/8/RN2K3 w Q - 0 1 | e1c1
            7k/8/8/8/8/8/8/4K2R w - - 0 1 | e1g1
            7k/8/8/8/8/8/8/4K3 w K - 0 1 | e1g1
            7k/8/8/8/8/8/8/4K2r w K - 0 1 | e1g1
            """)
    void rejectsUnsafeBlockedOrUnavailableCastle(String fen, String move) {
        Game game = Fen.load(fen);
        String before = game.board().toString();
        assertTrue(game.findLegalMove(move).isEmpty());
        assertEquals(before, game.board().toString());
    }

    @Test
    void queenSideRookMayCrossAnAttackedBFile() {
        Game game = Fen.load("1r5k/8/8/8/8/8/8/R3K3 w Q - 0 1");
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    void kingAndRookCannotRegainRightsByReturningHome() {
        Game king = Fen.load("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        play(king, "e1f1", "e8e7", "f1e1", "e7e8");
        assertEquals(0, king.positionState().castlingRights());
        assertTrue(king.findLegalMove("e1g1").isEmpty());
        Game rook = Fen.load("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        play(rook, "a1a2", "e8e7", "a2a1", "e7e8");
        assertFalse(rook.positionState().mayCastle(Color.WHITE, false));
        assertTrue(rook.positionState().mayCastle(Color.WHITE, true));
        assertTrue(rook.findLegalMove("e1c1").isEmpty());
    }

    @Test
    void capturingHomeRookRemovesOnlyThatRightAndUndoRestoresIt() {
        Game game = Fen.load("r6k/1B6/8/8/8/8/8/4K3 w kq - 0 1");
        PositionState before = game.positionState();
        play(game, "b7a8");
        assertFalse(game.positionState().mayCastle(Color.BLACK, false));
        assertTrue(game.positionState().mayCastle(Color.BLACK, true));
        game.undoLastMove();
        assertSame(before, game.positionState());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            7k/8/8/3pP3/8/8/8/7K w - d6 0 1 | e5d6 | d5
            7k/8/8/8/3Pp3/8/8/7K b - d3 0 1 | e4d3 | d4
            """)
    void enPassantRemovesAndRestoresTheOffDestinationPawn(String fen, String notation, String capturedSquare) {
        Game game = Fen.load(fen);
        Move move = game.findLegalMove(notation).orElseThrow();
        Piece victim = game.board().pieceAt(Position.parse(capturedSquare));
        PositionState before = game.positionState();
        assertTrue(move.isEnPassant());
        assertTrue(move.isCapture());
        game.play(move);
        assertTrue(game.board().isEmpty(Position.parse(capturedSquare)));
        assertSame(move.moved(), game.board().pieceAt(move.to()));
        assertNull(game.positionState().enPassantTarget());
        game.undoLastMove();
        assertSame(victim, game.board().pieceAt(Position.parse(capturedSquare)));
        assertSame(move.moved(), game.board().pieceAt(move.from()));
        assertTrue(game.board().isEmpty(move.to()));
        assertSame(before, game.positionState());
    }

    @Test
    void enPassantExpiresAfterAnyOtherMoveAndUndoRestoresOpportunity() {
        Game game = Fen.load("7k/8/8/3pP3/8/8/8/7K w - d6 0 1");
        assertTrue(game.findLegalMove("e5d6").isPresent());
        play(game, "h1h2", "h8h7");
        assertNull(game.positionState().enPassantTarget());
        assertTrue(game.findLegalMove("e5d6").isEmpty());
        game.undoLastMove();
        game.undoLastMove();
        assertTrue(game.findLegalMove("e5d6").isPresent());
    }

    @Test
    void enPassantCannotExposeKingAlongTheRank() {
        Game game = Fen.load("7k/8/8/KPp4r/8/8/8/8 w - c6 0 1");
        String before = game.board().toString();
        assertTrue(game.findLegalMove("b5c6").isEmpty());
        assertEquals(before, game.board().toString());
    }

    @Test
    void perftRestoresAllStateWithExistingHistoryAndEnPassant() {
        Game game = new Game();
        play(game, "e2e4", "c7c5", "f2f3", "c5c4", "d2d4");
        assertEquals(Position.parse("d3"), game.positionState().enPassantTarget());
        assertTrue(game.findLegalMove("c4d3").isPresent());
        PositionState state = game.positionState();
        List<Move> history = game.history();
        Color side = game.sideToMove();
        String board = game.board().toString();
        Piece[][] identities = new Piece[8][8];
        for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) {
            identities[f][r] = game.board().pieceAt(new Position(f, r));
        }
        long nodes = Perft.count(game, 3);
        assertTrue(nodes > 0);
        assertSame(state, game.positionState());
        assertEquals(history, game.history());
        assertEquals(side, game.sideToMove());
        assertEquals(board, game.board().toString());
        for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) {
            assertSame(identities[f][r], game.board().pieceAt(new Position(f, r)));
        }
        assertEquals(nodes, Perft.count(game, 3));
    }

    @Test
    void fenLoadsSideRightsAndTargetWithoutPretendingHistoryWasPlayed() {
        Game game = Fen.load("7k/8/8/8/3Pp3/8/8/R3K2R b KQ d3 4 20");
        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(3, game.positionState().castlingRights());
        assertEquals(Position.parse("d3"), game.positionState().enPassantTarget());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void malformedFenAndNegativeDepthAreRejected() {
        for (String fen : new String[] {"", "8/8/8/8/8/8/8/8 w - -",
                "8/8/8/8/8/8/8/9 w - - 0 1", "8/8/8/8/8/8/8/8 x - - 0 1",
                "8/8/8/8/8/8/8/8 w KK - 0 1", "8/8/8/8/8/8/8/8 w - e3 0 1"}) {
            assertThrows(IllegalArgumentException.class, () -> Fen.load(fen));
        }
        assertThrows(IllegalArgumentException.class, () -> Perft.count(new Game(), -1));
        assertEquals(1, Perft.count(Fen.load(BoardFactory.START_FEN), 0));
    }
}
