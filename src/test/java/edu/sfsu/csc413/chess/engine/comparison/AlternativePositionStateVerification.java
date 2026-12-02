package edu.sfsu.csc413.chess.engine.comparison;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import java.util.ArrayDeque;
import java.util.Optional;

/** Standalone JDK verification; intentionally independent of unavailable Fen/Perft classes. */
public final class AlternativePositionStateVerification {
    private static int checks;

    public static void main(String[] args) {
        AlternativePositionState initial = AlternativePositionState.initial();
        check(initial.equals(new AlternativePositionState(true, true, true, true, Optional.empty())), "initial rights");
        for (Color color : Color.values()) {
            boolean white = color == Color.WHITE;
            String rank = white ? "1" : "8";
            AlternativePositionState king = move(initial, PieceType.KING, color, "e" + rank, "f" + rank);
            check(king.whiteKingSide() == !white && king.whiteQueenSide() == !white
                    && king.blackKingSide() == white && king.blackQueenSide() == white, "king clears own rights");
            for (String file : new String[]{"a", "h"}) {
                boolean kingSide = file.equals("h");
                String corner = file + rank;
                String destination = file + (white ? "2" : "7");
                AlternativePositionState rook = move(initial, PieceType.ROOK, color, corner, destination);
                AlternativePositionState expected = new AlternativePositionState(
                        !(white && kingSide), !(white && !kingSide),
                        !(!white && kingSide), !(!white && !kingSide), Optional.empty());
                check(rook.equals(expected), "rook departure " + corner);
                check(move(rook, PieceType.ROOK, color, destination, corner).equals(expected), "return cannot regain " + corner);
                AlternativePositionState captured = initial.afterMove(PieceType.BISHOP, color.opposite(),
                        Position.parse("d4"), Position.parse(corner), Optional.of(
                                new AlternativePositionState.Capture(PieceType.ROOK, color, Position.parse(corner))));
                check(captured.equals(expected), "captured rook " + corner);
                AlternativePositionState nonRookCapture = initial.afterMove(PieceType.BISHOP, color.opposite(),
                        Position.parse("d4"), Position.parse(corner), Optional.of(
                                new AlternativePositionState.Capture(PieceType.KNIGHT, color, Position.parse(corner))));
                check(nonRookCapture.equals(initial), "nonrook capture " + corner);
                check(move(initial, PieceType.ROOK, color.opposite(), corner, destination).equals(initial), "wrong-color corner " + corner);
            }
            check(move(initial, PieceType.ROOK, color, "d4", "d5").equals(initial), "noncorner rook");
        }
        AlternativePositionState whiteDouble = move(initial, PieceType.PAWN, Color.WHITE, "e2", "e4");
        check(whiteDouble.enPassantTarget().equals(Optional.of(Position.parse("e3"))), "white target");
        AlternativePositionState blackDouble = move(whiteDouble, PieceType.PAWN, Color.BLACK, "d7", "d5");
        check(blackDouble.enPassantTarget().equals(Optional.of(Position.parse("d6"))), "black replaces target");
        check(move(blackDouble, PieceType.KNIGHT, Color.WHITE, "g1", "f3").enPassantTarget().isEmpty(), "quiet move expires target");
        check(move(whiteDouble, PieceType.PAWN, Color.BLACK, "d7", "d6").enPassantTarget().isEmpty(), "single pawn expires target");
        check(move(whiteDouble, PieceType.PAWN, Color.BLACK, "d6", "d4").enPassantTarget().isEmpty(), "nonstarting double not target");
        check(move(whiteDouble, PieceType.PAWN, Color.BLACK, "d7", "e5").enPassantTarget().isEmpty(), "diagonal double not target");
        AlternativePositionState epCapture = blackDouble.afterMove(PieceType.PAWN, Color.WHITE,
                Position.parse("e5"), Position.parse("d6"), Optional.of(new AlternativePositionState.Capture(
                        PieceType.PAWN, Color.BLACK, Position.parse("d5"))));
        check(epCapture.equals(initial), "en passant capture expires target and preserves rights");
        AlternativePositionState both = initial.afterMove(PieceType.ROOK, Color.WHITE,
                Position.parse("a1"), Position.parse("a8"), Optional.of(new AlternativePositionState.Capture(
                        PieceType.ROOK, Color.BLACK, Position.parse("a8"))));
        check(both.equals(new AlternativePositionState(true, false, true, false, Optional.empty())), "moving and captured rook clear both queenside rights");
        ArrayDeque<AlternativePositionState> history = new ArrayDeque<>();
        history.push(initial);
        history.push(whiteDouble);
        history.push(blackDouble);
        check(history.pop() == blackDouble, "latest snapshot retains identity");
        check(history.pop().enPassantTarget().equals(Optional.of(Position.parse("e3"))), "undo restores previous target");
        check(history.pop().equals(initial), "undo restores initial rights");
        check(initial.equals(AlternativePositionState.initial()), "transitions never mutated initial snapshot");
        System.out.println("AlternativePositionStateVerification: " + checks + " checks passed");
    }

    private static AlternativePositionState move(AlternativePositionState state, PieceType type,
            Color color, String from, String to) {
        return state.afterMove(type, color, Position.parse(from), Position.parse(to), Optional.empty());
    }

    private static void check(boolean condition, String description) {
        checks++;
        if (!condition) throw new AssertionError(description);
    }
}
