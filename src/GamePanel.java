import Service.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

final class GamePanel extends JPanel {
    private static final int WIDTH = 560, HEIGHT = 680, STEP = 70;
    private static final int LEFT = 35, TOP = 180;
    private static final Color PAPER = new Color(0xFFF9EC), INK = new Color(0x172548);
    private static final Color RED = new Color(0xFF514F), GOLD = new Color(0xFFCA32);
    private static final Color BLUE = new Color(0x3062EB), DEEP = new Color(0x183DA6);
    private final Player red = new Player("Player 1", Disc.RED);
    private final Player yellow = new Player("Player 2", Disc.YELLOW);
    private final List<Integer> moves = new ArrayList<>();
    private final JButton restart = button("Restart", this::reset);
    private final JButton undo = button("Undo", this::undoMove);
    private Game game;
    private int hover = -1;

    GamePanel() {
        setLayout(null);
        setBackground(PAPER);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        reset();
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) { select(columnAt(e)); }
            public void mouseExited(MouseEvent e) { select(-1); }
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) play(columnAt(e));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        for (int i = 0; i < Board.COLUMNS; i++) {
            int col = i;
            String key = Integer.toString(i + 1);
            bind(key, () -> play(col));
            bind("NUMPAD" + key, () -> play(col));
        }
        bind("U", this::undoMove);
        bind("R", this::reset);
    }

    private void bind(String key, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private JButton button(String label, Runnable action) {
        JButton b = new JButton(label);
        b.setForeground(INK);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createLineBorder(INK, 2, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        add(b);
        return b;
    }

    private double scale() { return Math.min(getWidth() / 560.0, getHeight() / 680.0); }
    private int offsetX() { return (int) ((getWidth() - WIDTH * scale()) / 2); }
    private int offsetY() { return (int) ((getHeight() - HEIGHT * scale()) / 2); }

    @Override public void doLayout() {
        double s = scale();
        for (JButton b : new JButton[]{restart, undo}) {
            b.setBounds(offsetX() + (int)(433*s), offsetY() + (int)((b == restart ? 21 : 628)*s),
                        (int)(104*s), (int)(36*s));
            b.setFont(new Font("SansSerif", Font.BOLD, (int)(15*s)));
        }
    }

    private int columnAt(MouseEvent e) {
        double x = (e.getX() - offsetX()) / scale() - LEFT;
        double y = (e.getY() - offsetY()) / scale();
        if (x < 0 || x >= STEP * Board.COLUMNS || y < 140 || y >= TOP + STEP * Board.ROWS) return -1;
        return (int)(x / STEP);
    }

    private void select(int col) {
        hover = game.getBoardState() == GameState.IN_PROGRESS && game.getBoard().canPlace(col) ? col : -1;
        setCursor(Cursor.getPredefinedCursor(hover < 0 ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }

    private void play(int col) {
        if (game.makeMove(game.getCurrentPlayer(), col)) {
            moves.add(col);
            refresh();
        }
    }

    private void reset() {
        moves.clear();
        game = new Game(new Board(), red, yellow);
        refresh();
    }

    private void undoMove() {
        if (moves.isEmpty()) return;
        moves.remove(moves.size() - 1);
        // Replay at most 41 moves so turns and end states use the same rules.
        game = new Game(new Board(), red, yellow);
        for (int col : moves) game.makeMove(game.getCurrentPlayer(), col);
        refresh();
    }

    private String status() {
        if (game.getWinner() != null) return game.getWinner().getName() + " wins!";
        if (game.getBoardState() == GameState.DRAW) return "It's a draw!";
        return game.getCurrentPlayer().getName() + "'s turn";
    }

    private void refresh() {
        undo.setEnabled(!moves.isEmpty());
        restart.setText(game.getBoardState() == GameState.IN_PROGRESS ? "Restart" : "Play again");
        getAccessibleContext().setAccessibleName(status());
        select(hover);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(offsetX(), offsetY());
        g.scale(scale(), scale());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < 4; i++) {
            g.setColor(i == 0 || i == 3 ? RED : GOLD);
            g.fillOval(26 + i%2*18, 22 + i/2*18, 16, 16);
        }
        g.setColor(INK);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString("Connect Four", 73, 50);
        g.fillRoundRect(23, 77, 514, 58, 26, 26);
        if (game.getBoardState() != GameState.DRAW) {
            disc(g, 54, 106, 17, game.getCurrentPlayer().getColor());
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString(status(), 84, 113);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("MOVES   " + moves.size() + " / 42", 387, 111);
        paintBoard(g);
        g.setColor(INK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString(game.getBoardState() == GameState.IN_PROGRESS
                ? "Click a column or press 1–7 to drop a disc."
                : "Play again (R) or undo the last move (U).", 26, 651);
        g.dispose();
    }

    private void paintBoard(Graphics2D g) {
        Board board = game.getBoard();
        g.setColor(DEEP);
        g.fillRoundRect(23, 175, 514, 444, 46, 46);
        g.setColor(BLUE);
        g.fillRoundRect(23, 168, 514, 444, 46, 46);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        for (int col = 0; col < Board.COLUMNS; col++) {
            int x = LEFT + col*STEP + STEP/2;
            if (col == hover) {
                g.setColor(new Color(255,255,255,48));
                g.fillRoundRect(x-34, 171, 68, 437, 36, 36);
                disc(g, x, 152, 12, game.getCurrentPlayer().getColor());
            } else {
                g.setColor(board.canPlace(col) ? INK : Color.GRAY);
                g.drawString(String.valueOf(col + 1), x-5, 157);
            }
            for (int row = 0; row < Board.ROWS; row++) {
                int y = TOP + row*STEP + STEP/2;
                Disc cell = board.getCell(row, col);
                g.setColor(DEEP);
                g.fillOval(x-29, y-30, 58, 58);
                if (cell == null) {
                    g.setColor(PAPER);
                    g.fillOval(x-28, y-25, 56, 54);
                } else {
                    disc(g, x, y, 28, cell);
                    if (board.checkWin(row, col, cell)) {
                        g.setColor(INK);
                        g.setStroke(new BasicStroke(5));
                        g.drawOval(x-18, y-18, 36, 36);
                    }
                }
            }
        }
    }

    private void disc(Graphics2D g, int x, int y, int r, Disc cell) {
        Color color = cell == Disc.RED ? RED : GOLD;
        g.setColor(color.darker());
        g.fillOval(x-r, y-r, r*2, r*2);
        g.setColor(color);
        g.fillOval(x-r, y-r, r*2, r*2-3);
        g.setColor(new Color(255,255,255,110));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(x-r+6, y-r+5, 2*r-12, 2*r-12, 95, 55);
    }
}
