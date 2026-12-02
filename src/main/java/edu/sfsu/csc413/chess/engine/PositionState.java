package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

/** Immutable history-dependent facts which cannot be recovered from the grid. */
public record PositionState(int castlingRights, Position enPassantTarget) {
    public static final int WHITE_KINGSIDE = 1;
    public static final int WHITE_QUEENSIDE = 2;
    public static final int BLACK_KINGSIDE = 4;
    public static final int BLACK_QUEENSIDE = 8;
    public static final int ALL_RIGHTS = 15;
    public static final PositionState NONE = new PositionState(0, null);

    public PositionState {
        if ((castlingRights & ~ALL_RIGHTS) != 0) {
            throw new IllegalArgumentException("Unknown castling rights: " + castlingRights);
        }
    }

    public boolean mayCastle(Color color, boolean kingSide) {
        int flag = color == Color.WHITE
                ? (kingSide ? WHITE_KINGSIDE : WHITE_QUEENSIDE)
                : (kingSide ? BLACK_KINGSIDE : BLACK_QUEENSIDE);
        return (castlingRights & flag) != 0;
    }

    /** Compute the next snapshot; the previous record remains available for undo. */
    public PositionState after(Move move) {
        int rights = castlingRights;
        Color mover = move.moved().color();
        if (move.moved().type() == PieceType.KING) {
            rights &= mover == Color.WHITE
                    ? ~(WHITE_KINGSIDE | WHITE_QUEENSIDE)
                    : ~(BLACK_KINGSIDE | BLACK_QUEENSIDE);
        } else if (move.moved().type() == PieceType.ROOK) {
            rights = withoutRookRight(rights, mover, move.from());
        }
        if (move.captured() != null && move.captured().type() == PieceType.ROOK) {
            rights = withoutRookRight(rights, move.captured().color(), move.capturedAt());
        }
        Position target = move.moved().type() == PieceType.PAWN
                && Math.abs(move.to().rank() - move.from().rank()) == 2
                ? new Position(move.from().file(), (move.from().rank() + move.to().rank()) / 2)
                : null;
        return new PositionState(rights, target);
    }

    private static int withoutRookRight(int rights, Color color, Position square) {
        int rank = color == Color.WHITE ? 0 : 7;
        if (square.rank() != rank) return rights;
        if (square.file() == 0) {
            return rights & ~(color == Color.WHITE ? WHITE_QUEENSIDE : BLACK_QUEENSIDE);
        }
        if (square.file() == 7) {
            return rights & ~(color == Color.WHITE ? WHITE_KINGSIDE : BLACK_KINGSIDE);
        }
        return rights;
    }
}
