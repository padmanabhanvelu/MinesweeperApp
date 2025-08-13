package com.example.minesweeper.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class InputParserTest {

    @Test
    void testPromptReadsLine() {
        String simulatedInput = "Hello World\n";
        InputStream in = new ByteArrayInputStream(simulatedInput.getBytes());
        InputParser parser = new InputParser(in);

        String result = parser.prompt("Enter something: ");

        assertEquals("Hello World", result);
    }

    @Test
    void testReadLineReturnsEmptyStringWhenStreamEnds() {
        String simulatedInput = ""; // EOF immediately
        InputStream in = new ByteArrayInputStream(simulatedInput.getBytes());
        InputParser parser = new InputParser(in);

        String result = parser.readLine();

        assertEquals("", result);
    }

    @Test
    void testReadLineThrowsRuntimeExceptionOnIOException() {
        InputStream faultyStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated failure");
            }
        };

        InputParser parser = new InputParser(faultyStream);

        RuntimeException ex = assertThrows(RuntimeException.class, parser::readLine);
        assertTrue(ex.getMessage().contains("Failed to read input"));
    }
}