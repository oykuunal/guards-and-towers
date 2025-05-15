package main;

public class TimeUpException extends Exception {
    public TimeUpException() {
        super("Time limit exceeded.");
    }
}
