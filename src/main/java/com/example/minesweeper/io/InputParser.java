package com.example.minesweeper.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Objects;

public class InputParser {
    private final BufferedReader reader;

    public InputParser(InputStream in) {
        this.reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(in)));
    }

    public String prompt(String message) {
        System.out.print(message);
        return readLine();
    }

    public String readLine() {
        try {
            String line = reader.readLine();
            return line == null ? "" : line;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read input", e);
        }
    }
}
