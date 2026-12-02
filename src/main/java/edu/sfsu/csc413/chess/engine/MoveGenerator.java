package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>Try each pseudo-legal move and retain it only if this side's king is
     * safe afterward. Every trial restores the caller's board before continuing.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        return legalMoves(board, color, PositionState.NONE);
    }

    /** Includes history-dependent moves while preserving the legacy board-only API. */
    public static List<Move> legalMoves(Board board, Color color, PositionState state) {
        List<Move> legal = new ArrayList<>();
        List<Move> candidates = pseudoLegalMoves(board, color);
        addCastles(board, color, state, candidates);
        addEnPassant(board, color, state, candidates);
        for (Move move : candidates) {
            board.apply(move);
            try {
                if (!isInCheck(board, color)) {
                    legal.add(move);
                }
            } finally {
                board.undo(move);
            }
        }
        return legal;
    }

    private static void addCastles(Board board, Color color, PositionState state, List<Move> moves) {
        int rank = color == Color.WHITE ? 0 : 7;
        Position from = new Position(4, rank);
        Piece king = board.pieceAt(from);
        if (king == null || king.type() != PieceType.KING || king.color() != color
                || isInCheck(board, color)) return;
        for (boolean kingSide : new boolean[] {true, false}) {
            if (!state.mayCastle(color, kingSide)) continue;
            Position rookFrom = new Position(kingSide ? 7 : 0, rank);
            Piece rook = board.pieceAt(rookFrom);
            if (rook == null || rook.type() != PieceType.ROOK || rook.color() != color) continue;
            boolean clear = true;
            int step = kingSide ? 1 : -1;
            for (int file = 4 + step; file != rookFrom.file(); file += step) {
                if (!board.isEmpty(new Position(file, rank))) {
                    clear = false;
                    break;
                }
            }
            if (!clear) continue;
            Position crossing = new Position(4 + step, rank);
            Move transit = Move.quiet(from, crossing, king);
            boolean safe;
            board.apply(transit);
            try {
                safe = !isInCheck(board, color);
            } finally {
                board.undo(transit);
            }
            if (safe) {
                // The normal filter checks the destination after moving both pieces.
                moves.add(Move.castle(from, new Position(4 + 2 * step, rank), king,
                        rookFrom, crossing, rook));
            }
        }
    }

    private static void addEnPassant(Board board, Color color, PositionState state, List<Move> moves) {
        Position target = state.enPassantTarget();
        if (target == null || target.rank() != (color == Color.WHITE ? 5 : 2)
                || !board.isEmpty(target)) return;
        Position capturedAt = target.offsetOrNull(0, -color.pawnDirection());
        Piece captured = board.pieceAt(capturedAt);
        if (captured == null || captured.type() != PieceType.PAWN || captured.color() == color) return;
        for (int fileDelta : new int[] {-1, 1}) {
            Position from = capturedAt.offsetOrNull(fileDelta, 0);
            if (from == null) continue;
            Piece pawn = board.pieceAt(from);
            if (pawn != null && pawn.type() == PieceType.PAWN && pawn.color() == color) {
                moves.add(Move.enPassant(from, target, pawn, captured, capturedAt));
            }
        }
    }

    /** Describe check and whether the side to move has any legal reply. */
    public static GameStatus status(Board board, Color sideToMove) {
        return status(board, sideToMove, PositionState.NONE);
    }

    public static GameStatus status(Board board, Color sideToMove, PositionState state) {
        boolean inCheck = isInCheck(board, sideToMove);
        if (legalMoves(board, sideToMove, state).isEmpty()) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }

    /** True if this side's king is attacked; a side without a king is not in check. */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);
        return king != null && isAttacked(board, king, color.opposite());
    }

    /** True if any piece of the attacking color attacks the target square. */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        for (Position from : board.positionsOf(attacker)) {
            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }
}
