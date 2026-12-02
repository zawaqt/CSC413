package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private record PlayedMove(Move move, PositionState previousState) { }

    private final List<PlayedMove> history = new ArrayList<>();

    private PositionState positionState;

    private Color sideToMove;

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, new PositionState(PositionState.ALL_RIGHTS, null));
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, PositionState.NONE);
    }

    /** FEN loader supplies rights explicitly; arbitrary board fixtures default to none. */
    Game(Board board, Color sideToMove, PositionState positionState) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.positionState = positionState;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return history.stream().map(PlayedMove::move).toList();
    }

    /** Immutable snapshot of the current castling rights and en passant target. */
    public PositionState positionState() {
        return positionState;
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(board, sideToMove, positionState);
    }

    /** Return this game's status for the current side to move. */
    public GameStatus status() {
        return MoveGenerator.status(board, sideToMove, positionState);
    }

    /** True when the current status is checkmate or stalemate. */
    public boolean isGameOver() {
        return status().isGameOver();
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        playGenerated(move);
    }

    /** Engine-internal path for a move already obtained from this position's legal list. */
    void playGenerated(Move move) {
        board.apply(move);
        history.add(new PlayedMove(move, positionState));
        positionState = positionState.after(move);
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        PlayedMove played = history.remove(history.size() - 1);
        Move move = played.move();
        board.undo(move);
        positionState = played.previousState();
        sideToMove = sideToMove.opposite();
        return Optional.of(move);
    }
}
