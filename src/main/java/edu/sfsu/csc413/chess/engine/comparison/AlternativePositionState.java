package edu.sfsu.csc413.chess.engine.comparison;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import java.util.Objects;
import java.util.Optional;

/**
 * Isolated M8 comparison candidate: four explicit rights and an optional target.
 * This is history metadata only; callers validate moves and retain board/turn
 * snapshots separately. Saving this immutable value before a move permits exact
 * restoration of these rights and the target without reverse inference.
 */
public record AlternativePositionState(
        boolean whiteKingSide, boolean whiteQueenSide,
        boolean blackKingSide, boolean blackQueenSide,
        Optional<Position> enPassantTarget) {

    public AlternativePositionState {
        Objects.requireNonNull(enPassantTarget, "enPassantTarget");
    }

    public static AlternativePositionState initial() {
        return new AlternativePositionState(true, true, true, true, Optional.empty());
    }

    /** Explicit capture facts allow an en passant victim to differ from destination. */
    public record Capture(PieceType type, Color color, Position square) {
        public Capture {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(color, "color");
            Objects.requireNonNull(square, "square");
        }
    }

    /** Apply facts about an already validated move, without requiring a Move API change. */
    public AlternativePositionState afterMove(PieceType type, Color color,
            Position from, Position to, Optional<Capture> capture) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(capture, "capture");

        AlternativePositionState next = this;
        if (type == PieceType.KING) {
            next = color == Color.WHITE
                    ? new AlternativePositionState(false, false, blackKingSide, blackQueenSide, enPassantTarget)
                    : new AlternativePositionState(whiteKingSide, whiteQueenSide, false, false, enPassantTarget);
        } else if (type == PieceType.ROOK) {
            next = next.withoutRookRight(color, from);
        }
        if (capture.isPresent() && capture.get().type() == PieceType.ROOK) {
            Capture victim = capture.get();
            next = next.withoutRookRight(victim.color(), victim.square());
        }

        Optional<Position> target = Optional.empty();
        if (type == PieceType.PAWN && from.file() == to.file()
                && from.rank() == color.pawnStartRank()
                && to.rank() - from.rank() == 2 * color.pawnDirection()) {
            target = Optional.of(new Position(from.file(), from.rank() + color.pawnDirection()));
        }
        return new AlternativePositionState(next.whiteKingSide, next.whiteQueenSide,
                next.blackKingSide, next.blackQueenSide, target);
    }

    private AlternativePositionState withoutRookRight(Color color, Position square) {
        int homeRank = color == Color.WHITE ? 0 : 7;
        if (square.rank() != homeRank || (square.file() != 0 && square.file() != 7)) {
            return this;
        }
        boolean kingSide = square.file() == 7;
        return new AlternativePositionState(
                whiteKingSide && !(color == Color.WHITE && kingSide),
                whiteQueenSide && !(color == Color.WHITE && !kingSide),
                blackKingSide && !(color == Color.BLACK && kingSide),
                blackQueenSide && !(color == Color.BLACK && !kingSide), enPassantTarget);
    }
}
