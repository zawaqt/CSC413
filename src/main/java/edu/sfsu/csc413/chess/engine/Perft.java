package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.List;
import java.util.Objects;

/** Counts legal move sequences, restoring every game field on return. */
public final class Perft {
    private Perft() { }

    public static long count(Game game, int depth) {
        Objects.requireNonNull(game, "game");
        if (depth < 0) throw new IllegalArgumentException("Negative perft depth: " + depth);
        if (depth == 0) return 1;
        List<Move> moves = List.copyOf(game.legalMoves());
        if (depth == 1) return moves.size();
        long nodes = 0;
        for (Move move : moves) {
            game.playGenerated(move);
            try {
                nodes += count(game, depth - 1);
            } finally {
                game.undoLastMove().orElseThrow();
            }
        }
        return nodes;
    }
}
