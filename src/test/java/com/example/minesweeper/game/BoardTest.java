package com.example.minesweeper.game;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    @Test
    void placesExactNumberOfMines() {
        Board b = new Board(6, 7);
        b.placeMines(new Random(42));
        int mines = 0;
        for (int r = 0; r < b.getSize(); r++)
            for (int c = 0; c < b.getSize(); c++)
                if (b.cell(r, c).isMine()) mines++;
        assertEquals(7, mines);
    }

    @Test
    void floodFillRevealsZeros() {
        Board b = new Board(5, 5);
        b.placeMines(new Random(123));
        // Find a non-mine cell and reveal
        int rr = -1, cc = -1;
        outer: for (int r = 0; r < b.getSize(); r++)
            for (int c = 0; c < b.getSize(); c++)
                if (!b.cell(r,c).isMine()) { rr=r; cc=c; break outer; }
        assertTrue(b.reveal(rr, cc));
        assertTrue(b.cell(rr, cc).isRevealed());
    }

    @Test
    void winConditionWorks() {
        Board b = new Board(3, 1);
        b.placeMines(new Random(7));
        // Reveal all non-mine cells
        for (int r = 0; r < b.getSize(); r++)
            for (int c = 0; c < b.getSize(); c++)
                if (!b.cell(r,c).isMine()) b.reveal(r,c);
        assertTrue(b.allNonMinesRevealed());
    }
}
