package com.example.minesweeper.io;

import com.example.minesweeper.game.Board;
import com.example.minesweeper.game.Cell;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Renderer {
    private final PrintStream out;
    public Renderer(PrintStream out) { this.out = Objects.requireNonNull(out); }

    public void println(String s) { out.println(s); }

    public void printBoard(Board board, boolean revealMines) {
        int n = board.getSize();

        // Column header
        out.println("  " + IntStream.rangeClosed(1, n)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(" ")));

        // Rows
        IntStream.range(0, n).forEach(r -> {
            char rowLabel = (char) ('A' + r);
            String rowContent = IntStream.range(0, n)
                    .mapToObj(c -> {
                        Cell cell = board.cell(r, c);
                        return cell.isRevealed()
                                ? Optional.of(cell.getAdjacentMines())
                                .map(adj -> adj < 0 ? "M" : String.valueOf(adj))
                                .get()
                                : (revealMines && cell.isMine() ? "M" : "_");
                    })
                    .collect(Collectors.joining(" "));
            out.println(rowLabel + " " + rowContent);
        });

        out.println();
    }
}
