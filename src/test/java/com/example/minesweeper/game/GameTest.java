package com.example.minesweeper.game;

import com.example.minesweeper.io.InputParser;
import com.example.minesweeper.io.Renderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Random;

import static org.mockito.Mockito.*;

public class GameTest {

    private Renderer renderer;
    private InputParser input;
    private Random random;
    private Game game;

    @BeforeEach
    void setUp() {
        renderer = mock(Renderer.class);
        input = mock(InputParser.class);
        random = mock(Random.class);
        game = new Game(renderer, input, random);
    }

    @Test
    void testGameOverWhenMineHit() {
        // Arrange: simulate inputs
        when(input.prompt(anyString()))
                .thenReturn("BB")      // grid size invalid
                .thenReturn("2")      // grid size
                .thenReturn("A")      // mine count invalid
                .thenReturn("1")      // mine count
                .thenReturn("A1")     // first move
                .thenReturn("2")      // second move invalid
                .thenReturn("A5")     // second move invalid
                .thenReturn("A2")     // second move
                .thenReturn("");      // exit prompt
        when(input.readLine()).thenReturn("");

        // Place mine at (0,0)
        when(random.nextInt(1))
                .thenReturn(0) // mine row
                .thenReturn(0); // mine col

        // Act
        game.run();

        // Assert: verify flow of messages
        InOrder inOrder = inOrder(renderer);
        inOrder.verify(renderer).println("Welcome to Minesweeper!\n");
        inOrder.verify(renderer).println("\nHere is your minefield:");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(false));
        inOrder.verify(renderer).println("Oh no, you detonated a mine! Game over.");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(true));
        inOrder.verify(renderer).println("Press Enter to exit...");
    }

    @Test
    void testMineWithStraightValuesWin() {
        // Arrange: simulate inputs
        when(input.prompt(anyString()))
                .thenReturn("2")      // grid size
                .thenReturn("1")      // mine count
                .thenReturn("A1")     // safe
                .thenReturn("B1")     // safe
                .thenReturn("B2")    // safe
                .thenReturn("");      // exit prompt
        when(input.readLine()).thenReturn("");

        // Place mine at (0,0)
        when(random.nextInt(1))
                .thenReturn(0) // mine row
                .thenReturn(0); // mine col

        // Act
        game.run();

        // Assert: check for win message
        InOrder inOrder = inOrder(renderer);
        inOrder.verify(renderer).println("Welcome to Minesweeper!\n");
        inOrder.verify(renderer).println("\nHere is your minefield:");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(false));
        inOrder.verify(renderer).println("This square contains 1 adjacent mines.\n");
        inOrder.verify(renderer).println("Here is your updated minefield:");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(false));
        inOrder.verify(renderer).println("This square contains 1 adjacent mines.\n");
        inOrder.verify(renderer).println("Here is your updated minefield:");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(false));
        inOrder.verify(renderer).println("This square contains 1 adjacent mines.\n");
        inOrder.verify(renderer).println("Here is your updated minefield:");
        inOrder.verify(renderer).printBoard(any(Board.class), eq(false));
        inOrder.verify(renderer).println("Congratulations, you have won the game!");
        inOrder.verify(renderer).println("Press Enter to exit...");









    }
}
