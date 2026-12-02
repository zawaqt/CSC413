package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Fen;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Existing views and controller must accept special moves without any rule-specific edits. */
class SpecialMoveViewsTest {
    private static final String CASTLE = "4k3/8/8/8/8/8/8/4K2R w K - 0 1";
    private static final String EN_PASSANT = "7k/8/8/3pP3/8/8/8/7K w - d6 0 1";

    private void assertSpecialResult(Game game, String notation) {
        if (notation.equals("e1g1")) {
            assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("g1")).type());
            assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("f1")).type());
            assertTrue(game.board().isEmpty(Position.parse("h1")));
        } else {
            assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("d6")).type());
            assertTrue(game.board().isEmpty(Position.parse("d5")));
            assertTrue(game.board().isEmpty(Position.parse("e5")));
        }
        assertEquals(1, game.history().size());
    }

    @ParameterizedTest
    @CsvSource({"castle,e1g1", "ep,e5d6"})
    void unchangedConsolePlaysSpecialMove(String setup, String notation) {
        Game game = Fen.load(setup.equals("castle") ? CASTLE : EN_PASSANT);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new PrintStream(output),
                new Scanner(notation + "\nquit\n"), Color.WHITE);
        new GameController(game, view).start();
        assertSpecialResult(game, notation);
        assertFalse(output.toString().contains("Not a legal move"));
        assertTrue(output.toString().contains("Goodbye."));
    }

    private AbstractButton button(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (child instanceof AbstractButton button
                    && (name.equals(button.getText())
                    || name.equals(button.getAccessibleContext().getAccessibleName()))) return button;
            if (child instanceof Container container) {
                AbstractButton found = button(container, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void click(JFrame frame, String name) {
        AbstractButton target = button(frame, name);
        assertNotNull(target, name);
        target.doClick(0);
    }

    @ParameterizedTest
    @CsvSource({"castle,e1g1", "ep,e5d6"})
    void unchangedSwingPlaysAndUndoesSpecialMove(String setup, String notation) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            try {
                Game game = Fen.load(setup.equals("castle") ? CASTLE : EN_PASSANT);
                String before = game.board().toString();
                var state = game.positionState();
                new GameController(game, new SwingView()).start();
                JFrame frame = null;
                for (Frame candidate : Frame.getFrames()) {
                    if (candidate instanceof JFrame window && window.isDisplayable()) frame = window;
                }
                assertNotNull(frame);
                click(frame, notation.substring(0, 2));
                click(frame, notation.substring(2, 4));
                assertSpecialResult(game, notation);
                click(frame, "Undo");
                assertEquals(before, game.board().toString());
                assertSame(state, game.positionState());
                assertTrue(game.history().isEmpty());
                click(frame, "Quit");
                assertFalse(frame.isDisplayable());
            } finally {
                for (Frame frame : Frame.getFrames()) frame.dispose();
            }
        });
    }
}
