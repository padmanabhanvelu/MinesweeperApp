package com.example.minesweeper.game;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Board {
    private final int size; // square size NxN
    private final int mineCount;
    private final Cell[][] grid;
    private record Pos(int r, int c) {}

    public Board(int size, int mineCount) {

        this.size = size;
        this.mineCount = mineCount;
        this.grid = new Cell[size][size];
        IntStream.range(0, size).forEach(r ->
                IntStream.range(0, size).forEach(c -> grid[r][c] = new Cell())
        );
    }
    public int getSize()
    {
        return size;
    }
    public Cell cell(int r, int c) { return grid[r][c]; }

    /**
     * Place the miles randomly
     * @param random - Random object to get the random numbers
     */
    public void placeMines(Random random) {
        Objects.requireNonNull(random, "random");

        // Use streams to shuffle coordinates
        List<int[]> coords = new ArrayList<>(IntStream.range(0, size)
                .boxed()
                .flatMap(r -> IntStream.range(0, size).mapToObj(c -> new int[]{r, c}))
                .toList());

        Collections.shuffle(coords, random);
        coords.stream()
                .limit(mineCount)
                .forEach(rc -> grid[rc[0]][rc[1]].setMine(true));

        computeAdjacency();
    }

    private void computeAdjacency() {
        IntStream.range(0, size).forEach(r ->
                IntStream.range(0, size).forEach(c -> {
                    Cell cell = grid[r][c];
                    if (cell.isMine()) {
                        cell.setAdjacentMines(-1);
                    } else {
                        long count = neighbours(r, c)
                                .filter(pos -> grid[pos.r()][pos.c()].isMine())
                                .count();
                        cell.setAdjacentMines((int) count);
                    }
                })
        );
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && c >= 0 && r < size && c < size;
    }

    private Stream<Board.Pos> neighbours(int r, int c) {
        return IntStream.rangeClosed(-1, 1)
                .boxed()
                .flatMap(dr -> IntStream.rangeClosed(-1, 1)
                        .mapToObj(dc -> new Board.Pos(r + dr, c + dc)))
                .filter(p -> !(p.r == r && p.c == c))
                .filter(p -> inBounds(p.r, p.c));
    }

    /**
     * Reveals a cell. Returns false if a mine was detonated; true otherwise.
     * Performs BFS flood fill from zero-adjacent cells.
     */
    public boolean reveal(int r, int c) {
        if (!inBounds(r, c)) throw new IllegalArgumentException("Out of bounds");

        Cell start = grid[r][c];
        if (start.isRevealed()) return true;
        if (start.isMine()) {
            start.reveal();
            return false;
        }

        Queue<Board.Pos> queue = new ArrayDeque<>();
        queue.add(new Board.Pos(r, c));

        while (!queue.isEmpty()) {
            Board.Pos pos = queue.poll();
            Cell curCell = grid[pos.r()][pos.c()];
            if (curCell.isRevealed()) continue;
            curCell.reveal();

            if (curCell.getAdjacentMines() == 0) {
                neighbours(pos.r(), pos.c())
                        .map(p -> grid[p.r()][p.c()])
                        .filter(cel -> !cel.isRevealed() && !cel.isMine())
                        .forEach(nei -> queue.add(findCellPosition(nei).orElseThrow()));
            }
        }
        return true;
    }

    private Optional<Board.Pos> findCellPosition(Cell cell) {
        return IntStream.range(0, size)
                .boxed()
                .flatMap(r -> IntStream.range(0, size)
                        .mapToObj(c -> new Board.Pos(r, c)))
                .filter(p -> grid[p.r()][p.c()] == cell)
                .findFirst();
    }

    public boolean allNonMinesRevealed() {
        long revealedCount = Arrays.stream(grid)
                .flatMap(Arrays::stream)
                .filter(c -> c.isRevealed() && !c.isMine())
                .count();
        return revealedCount == size * size - mineCount;
    }


}
