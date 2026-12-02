package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/** Loads a board together with the history-dependent fields of a FEN position. */
public final class Fen {
    private Fen() { }

    /** Load all six FEN fields; move counters are validated but not retained. */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) throw new IllegalArgumentException("FEN is empty");
        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) throw new IllegalArgumentException("FEN needs six fields: " + fen);
        validatePlacement(fields[0]);
        Color side = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Invalid FEN side: " + fields[1]);
        };
        int rights = 0;
        if (!fields[2].equals("-")) {
            for (char letter : fields[2].toCharArray()) {
                int flag = switch (letter) {
                    case 'K' -> PositionState.WHITE_KINGSIDE;
                    case 'Q' -> PositionState.WHITE_QUEENSIDE;
                    case 'k' -> PositionState.BLACK_KINGSIDE;
                    case 'q' -> PositionState.BLACK_QUEENSIDE;
                    default -> throw new IllegalArgumentException("Invalid FEN castling rights: " + fields[2]);
                };
                if ((rights & flag) != 0) throw new IllegalArgumentException("Duplicate FEN right: " + letter);
                rights |= flag;
            }
        }
        Position target = null;
        if (!fields[3].equals("-")) {
            if (!fields[3].matches("[a-h][36]")) {
                throw new IllegalArgumentException("Invalid FEN en passant square: " + fields[3]);
            }
            target = Position.parse(fields[3]);
            if (target.rank() != (side == Color.WHITE ? 5 : 2)) {
                throw new IllegalArgumentException("En passant square disagrees with FEN side: " + fields[3]);
            }
        }
        if (!fields[4].matches("[0-9]+") || !fields[5].matches("[0-9]+")
                || Long.parseLong(fields[5]) < 1) {
            throw new IllegalArgumentException("Invalid FEN counters");
        }
        Long.parseLong(fields[4]);
        var board = BoardFactory.fromFen(fields[0]);
        if (target != null && !board.isEmpty(target)) {
            throw new IllegalArgumentException("FEN en passant target is occupied: " + target);
        }
        return new Game(board, side, new PositionState(rights, target));
    }

    private static void validatePlacement(String placement) {
        String[] ranks = placement.split("/", -1);
        if (ranks.length != 8) throw new IllegalArgumentException("FEN needs eight ranks");
        for (String rank : ranks) {
            int files = 0;
            for (char symbol : rank.toCharArray()) {
                if (symbol >= '1' && symbol <= '8') files += symbol - '0';
                else if ("PNBRQKpnbrqk".indexOf(symbol) >= 0) files++;
                else throw new IllegalArgumentException("Invalid FEN piece or run: " + symbol);
            }
            if (files != 8) throw new IllegalArgumentException("FEN rank must fill eight files: " + rank);
        }
    }
}
