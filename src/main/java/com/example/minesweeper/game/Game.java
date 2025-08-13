package com.example.minesweeper.game;

import com.example.minesweeper.io.InputParser;
import com.example.minesweeper.io.Renderer;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;

public class Game {
    private final Renderer renderer;
    private final InputParser input;
    private final Random random;

    public Game(Renderer renderer, InputParser input, Random random) {
        this.renderer = Objects.requireNonNull(renderer);
        this.input = Objects.requireNonNull(input);
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Start of the game
     */
    public void run() {
        renderer.println("Welcome to Minesweeper!\n");

        int size = askSize();
        int mines = askMines(size);

        Board board = new Board(size, mines);
        board.placeMines(random);

        renderer.println("\nHere is your minefield:");
        renderer.printBoard(board, false);

        // Stream-based game loop
        Stream.iterate(true, keepGoing -> keepGoing)
                .map(keepGoing -> askSquareToReveal(size))
                .map(rc -> {
                    boolean safe = board.reveal(rc[0], rc[1]);
                    if (!safe) {
                        renderer.println("Oh no, you detonated a mine! Game over.");
                        renderer.printBoard(board, true);
                        return Optional.<Boolean>empty(); // end game
                    } else {
                        int adj = board.cell(rc[0], rc[1]).getAdjacentMines();
                        renderer.println("This square contains " + adj + " adjacent mines.\n");
                        renderer.println("Here is your updated minefield:");
                        renderer.printBoard(board, false);
                        if (board.allNonMinesRevealed()) {
                            renderer.println("Congratulations, you have won the game!");
                            return Optional.<Boolean>empty(); // end game
                        }
                    }
                    return Optional.of(true); // continue game
                })
                .filter(Optional::isEmpty) // game ends when empty Optional is returned
                .findFirst();

        renderer.println("Press Enter to exit...");
        input.readLine();
    }

    private int askSize() {
        return askUntilValid(
                "Enter the size of the grid (e.g. 4 for a 4x4 grid): \n",
                s -> {
                    try {
                        int val = Integer.parseInt(s);
                        return (val >= 2 && val <= 26) ? Optional.of(val) : Optional.empty();
                    } catch (NumberFormatException e) {
                        renderer.println("Invalid size. Please enter an integer between 2 and 26.");
                        return Optional.empty();
                    }
                },
                "Invalid size. Please enter an integer between 2 and 26."
        );
    }

    private int askMines(int size) {
        int maxMines = (int) Math.floor(size * size * 0.35);
        return askUntilValid(
                "Enter the number of mines to place on the grid (maximum is " + maxMines + "): \n",
                s -> {
                    try {
                        int val = Integer.parseInt(s);
                        return (val >= 1 && val <= maxMines) ? Optional.of(val) : Optional.empty();
                    } catch (NumberFormatException e) {
                        renderer.println("Invalid number of mines. Please enter an integer between 1 and " + maxMines + ".");
                        return Optional.empty();
                    }
                },
                "Invalid number of mines. Please enter an integer between 1 and " + maxMines + "."
        );
    }

    private int[] askSquareToReveal(int size) {
        return askUntilValid(
                "\nSelect a square to reveal (e.g. A1): ",
                s -> {
                    if (!s.matches("[A-Z][0-9]+")) {
                        renderer.println("Invalid Input. Please re-enter (e.g. A1)");
                        return Optional.empty();
                    }
                    int row = s.charAt(0) - 'A';
                    int col = Integer.parseInt(s.substring(1)) - 1; // 1-based to 0-based
                    if (row < 0 || row >= size || col < 0 || col >= size) {
                        renderer.println("Coordinate out of bounds: " + s);
                        return Optional.empty();
                    }
                    return Optional.of(new int[]{row, col});
                },
                "Invalid Input. Please re-enter (e.g. A1)"
        );
    }

    private <T> T askUntilValid(String prompt, Function<String, Optional<T>> parser, String errorMsg) {
        return Stream.generate(() -> input.prompt(prompt))
                .map(s -> parser.apply(Optional.ofNullable(s).map(String::trim).orElse("")))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No valid input provided"));
    }
}
