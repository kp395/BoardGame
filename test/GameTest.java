import Service.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.io.File;

public class GameTest {
    static final Player red = new Player("Red", Disc.RED), yellow = new Player("Yellow", Disc.YELLOW);
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    static Game run(String sequence, GameState expected) {
        Game game = new Game(new Board(), red, yellow);
        for (char c : sequence.toCharArray()) check(game.makeMove(game.getCurrentPlayer(), c-'1'));
        check(game.getBoardState() == expected);
        if (expected == GameState.WON) check(game.getWinner() == (sequence.length()%2 == 1 ? red : yellow));
        else check(game.getWinner() == null);
        if (expected != GameState.IN_PROGRESS) check(!game.makeMove(game.getCurrentPlayer(), 0));
        return game;
    }

    public static void main(String[] args) throws Exception {
        Game game = run("", GameState.IN_PROGRESS);
        check(!game.makeMove(yellow, 1));
        check(!game.makeMove(red, -1) && !game.makeMove(red, 7));
        check(game.makeMove(red, 6) && game.getBoard().getCell(5,6) == Disc.RED);
        game = run("777777", GameState.IN_PROGRESS);
        check(!game.makeMove(red,6) && game.getCurrentPlayer() == red);
        run("1212121", GameState.WON);
        run("17172737", GameState.WON);
        run("1727473", GameState.WON);
        run("12234334544", GameState.WON);
        run("76654554344", GameState.WON);
        // Alternate RRYYRRY and YYRRYYR rows.
        run("1" + "333333" + "11111" + "2" + "444444" + "22222" + "5" + "777777" + "55555" + "666666", GameState.DRAW);
        SwingUtilities.invokeAndWait(() -> ui(args));
        System.out.println("All game and UI checks passed");
    }

    static void ui(String[] args) {
        GamePanel panel = new GamePanel();
        panel.setSize(560,680);
        panel.doLayout();
        for (char c : "172747".toCharArray()) {
            Object key = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(""+c));
            panel.getActionMap().get(key).actionPerformed(null);
        }
        panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, 0, 0, 210, 260, 1, false, MouseEvent.BUTTON1));
        check(panel.getAccessibleContext().getAccessibleName().equals("Player 1 wins!"));
        if (args.length > 0) {
            BufferedImage img = new BufferedImage(560,680,BufferedImage.TYPE_INT_RGB);
            panel.paint(img.createGraphics());
            try { ImageIO.write(img, "png", new File(args[0])); }
            catch (Exception e) { throw new RuntimeException(e); }
        }
        ((JButton)panel.getComponent(1)).doClick();
        check(panel.getAccessibleContext().getAccessibleName().equals("Player 1's turn"));
        ((JButton)panel.getComponent(0)).doClick();
        check(!panel.getComponent(1).isEnabled());
    }
}
