package com.example.minesweeper;

import com.example.minesweeper.game.Game;
import com.example.minesweeper.io.InputParser;
import com.example.minesweeper.io.Renderer;

import java.util.Random;

public class MinesweeperApp {
    public static void main(String[] args) {

        Game game = new Game(new Renderer(System.out), new InputParser(System.in), new Random());
        game.run();
    }
}
