package com.solidsudogear.ccsp.Exceptions;

public class FileContentException extends RuntimeException {
    public FileContentException(String message) {
        super(message);
    }

    public FileContentException(String message, Throwable cause) {
        super(message, cause);
    }
}
