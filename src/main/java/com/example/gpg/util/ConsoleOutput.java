package com.example.gpg.util;

/**
 * Utility class for formatted console output in the GPG demo application
 */
public final class ConsoleOutput {

    private ConsoleOutput() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static void printHeader(String message) {
        System.out.println("==================================================");
        System.out.println("  " + message.toUpperCase());
        System.out.println("==================================================");
    }

    public static void printStep(int step, String message) {
        System.out.println("Step " + step + ": " + message);
    }

    public static void printSuccess(String message) {
        System.out.println("✓ " + message);
    }

    public static void printError(String message) {
        System.err.println("✗ " + message);
    }

    public static void printInfo(String message) {
        System.out.println("ℹ " + message);
    }
    
    public static void printLine() {
        System.out.println("-------------------------------------------------");
    }

    public static void printEmptyLine() {
        System.out.println();
    }
}
