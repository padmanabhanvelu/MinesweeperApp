package com.example.minesweeper.io;

import com.example.minesweeper.game.Board;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class RendererTest {

    private ByteArrayOutputStream outputStream;
    private Renderer renderer;
    private Board board;

    @BeforeEach
    void setUp() {
        // Capture output
        outputStream = new ByteArrayOutputStream();
        renderer = new Renderer(new PrintStream(outputStream));

        // Create a simple 2x2 board for testing
        board = new Board(2, 0); // No mines
        // Manually configure board for predictable results
        board.cell(0, 0).setRevealed(true);
        board.cell(0, 0).setAdjacentMines(1);
        board.cell(0, 1).setRevealed(true);
        board.cell(0, 1).setAdjacentMines(0);
        board.cell(1, 0).setMine(true); // mine but unrevealed
        board.cell(1, 1).setAdjacentMines(0); // unrevealed
    }

    @Test
    void testPrintln() {
        renderer.println("Hello World");
        assertEquals("Hello World" + System.lineSeparator(), outputStream.toString());
    }

    @Test
    void testPrintBoardWithoutRevealingMines() {
        renderer.printBoard(board, false);

        String output = outputStream.toString();
        // Check header
        assertTrue(output.contains("  1 2"));
        // Row A
        assertTrue(output.contains("A 1 0"));
        // Row B: unrevealed cells
        assertTrue(output.contains("B _ _"));
    }

    @Test
    void testPrintBoardWithRevealingMines() {
        renderer.printBoard(board, true);

        String output = outputStream.toString();
        // Check header
        assertTrue(output.contains("  1 2"));
        // Row A still same
        assertTrue(output.contains("A 1 0"));
        // Row B: mine revealed
        assertTrue(output.contains("B M _"));
    }
}