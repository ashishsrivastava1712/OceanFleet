package com.oceanfleet.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserInterface Console End-to-End Tests")
class UserInterfaceTest {

    private String runApplication(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        ByteArrayInputStream testInput =
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream testOutput = new ByteArrayOutputStream();

        try {
            System.setIn(testInput);
            System.setOut(new PrintStream(testOutput, true, StandardCharsets.UTF_8));

            UserInterface.main(new String[]{});

            return testOutput.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Should print all interactive prompts, found vessel details, and top performer")
    void testApplicationWithExistingVesselId() {
        String input = """
                2
                V001:Sea King:25.5:Cargo
                V002:Ocean Star:18.0:Tanker
                V001
                """;

        String output = runApplication(input);

        assertTrue(output.contains("Enter the number of vessels to be added"));
        assertTrue(output.contains("Enter vessel details"));
        assertTrue(output.contains("Enter the Vessel Id to check speed"));
        assertTrue(output.contains("V001 | Sea King | Cargo | 25.5 knots"));
        assertTrue(output.contains("High performance vessels are"));
        assertFalse(output.contains("not found."));
    }

    @Test
    @DisplayName("Should display not-found message for missing ID while still showing top performers")
    void testApplicationWithNonExistingVesselId() {
        String input = """
                2
                V001:Sea King:25.5:Cargo
                V002:Ocean Star:18.0:Tanker
                V003
                """;

        String output = runApplication(input);

        assertTrue(output.contains("Vessel Id V003 not found."));
        assertTrue(output.contains("High performance vessels are"));
        assertTrue(output.contains("V001 | Sea King | Cargo | 25.5 knots"));
    }

    @Test
    @DisplayName("Should enforce case-sensitive lookup in console workflow")
    void testApplicationLookupIsCaseSensitive() {
        String input = """
                2
                V001:Sea King:25.5:Cargo
                V002:Ocean Star:18.0:Tanker
                v001
                """;

        String output = runApplication(input);

        assertTrue(output.contains("Vessel Id v001 not found."));
        assertTrue(output.contains("V001 | Sea King | Cargo | 25.5 knots"));
    }

    @Test
    @DisplayName("Should display all tied high-performance vessels in insertion order and exclude slower ones")
    void testApplicationDisplaysTiedHighPerformanceVessels() {
        String input = """
                3
                V001:Sea King:25.5:Cargo
                V002:Ocean Star:18.0:Tanker
                V003:Wave Rider:25.5:Cruise
                V002
                """;

        String output = runApplication(input);

        String topSection = output.substring(output.indexOf("High performance vessels are"));
        int firstTopIdx = topSection.indexOf("V001 | Sea King | Cargo | 25.5 knots");
        int secondTopIdx = topSection.indexOf("V003 | Wave Rider | Cruise | 25.5 knots");

        assertTrue(output.contains("V002 | Ocean Star | Tanker | 18.0 knots"));
        assertTrue(firstTopIdx > 0);
        assertTrue(secondTopIdx > firstTopIdx);
        assertFalse(topSection.contains("V002 | Ocean Star"));
    }

    @Test
    @DisplayName("Should handle single-vessel fleet cleanly")
    void testApplicationWithSingleVesselFleet() {
        String input = """
                1
                V001:Sea King:30.0:Cargo
                V001
                """;

        String output = runApplication(input);

        int firstOccurrence = output.indexOf("V001 | Sea King | Cargo | 30.0 knots");
        int secondOccurrence = output.indexOf("V001 | Sea King | Cargo | 30.0 knots", firstOccurrence + 1);

        assertTrue(firstOccurrence >= 0);
        assertTrue(secondOccurrence > firstOccurrence);
    }

    @Test
    @DisplayName("Should handle empty fleet (0 vessels) without errors")
    void testApplicationWithZeroVessels() {
        String input = """
                0
                V001
                """;

        String output = runApplication(input);

        assertTrue(output.contains("Enter the number of vessels to be added"));
        assertFalse(output.contains("Enter vessel details"));
        assertTrue(output.contains("Vessel Id V001 not found."));
        assertTrue(output.contains("High performance vessels are"));

        String afterHeader = output.substring(
                output.indexOf("High performance vessels are") + "High performance vessels are".length()
        ).trim();
        assertTrue(afterHeader.isEmpty());
    }

    @Test
    @DisplayName("Should trim leading and trailing whitespace on vessel count and lookup ID")
    void testApplicationTrimsCountAndQueryIdWhitespace() {
        String input = "   2   \n"
                + "V001:Sea King:25.5:Cargo\n"
                + "V002:Ocean Star:28.75:Container Ship\n"
                + "   V002   \n";

        String output = runApplication(input);

        assertTrue(output.contains("V002 | Ocean Star | Container Ship | 28.75 knots"));
        assertFalse(output.contains("not found."));
    }

    @Test
    @DisplayName("Should accurately parse zero and high-precision decimal speeds with multi-word names")
    void testApplicationWithZeroAndDecimalSpeeds() {
        String input = """
                2
                V010:Docked Barge:0.0:Utility Barge
                V011:Pacific Express II:24.875:Container Ship
                V010
                """;

        String output = runApplication(input);

        assertTrue(output.contains("V010 | Docked Barge | Utility Barge | 0.0 knots"));
        assertTrue(output.contains("V011 | Pacific Express II | Container Ship | 24.875 knots"));
    }
}
