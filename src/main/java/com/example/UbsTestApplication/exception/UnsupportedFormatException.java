package com.example.ubstestapplication.exception;

public class UnsupportedFormatException extends RuntimeException {

    public UnsupportedFormatException(String format) {
        super("Unsupported input format: " + format);
    }
}
