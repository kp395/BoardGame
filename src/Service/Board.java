package Service;

public final class Board {
    public static final int ROWS = 6, COLUMNS = 7;
    private static final int[][] AXES = {{0,1}, {1,0}, {1,1}, {1,-1}};
    private final Disc[][] cells = new Disc[ROWS][COLUMNS];

    public int getRow() { return ROWS; }
    public int getColumn() { return COLUMNS; }

    public Disc getCell(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLUMNS) return null;
        return cells[row][col];
    }

    public boolean canPlace(int col) {
        return col >= 0 && col < COLUMNS && cells[0][col] == null;
    }

    public int placeDisc(int col, Disc disc) {
        if (disc == null || !canPlace(col)) return -1;
        int row = ROWS - 1;
        while (cells[row][col] != null) row--;
        cells[row][col] = disc;
        return row;
    }

    public boolean isFull() {
        for (int col = 0; col < COLUMNS; col++) {
            if (canPlace(col)) return false;
        }
        return true;
    }

    // Checking each occupied cell also lets the view highlight intersecting wins.
    public boolean checkWin(int row, int col, Disc disc) {
        if (disc == null || getCell(row, col) != disc) return false;
        for (int[] axis : AXES) {
            int length = 1 + count(row, col, axis[0], axis[1], disc)
                           + count(row, col, -axis[0], -axis[1], disc);
            if (length >= 4) return true;
        }
        return false;
    }

    private int count(int row, int col, int dr, int dc, Disc disc) {
        int n = 0;
        while (getCell(row += dr, col += dc) == disc) n++;
        return n;
    }
}
