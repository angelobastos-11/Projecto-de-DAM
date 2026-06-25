package com.anunciosloc.common.exceptions;

public class AnunciosLocException extends Exception {
    public AnunciosLocException(String message) {
        super(message);
    }

    public AnunciosLocException(String message, Throwable cause) {
        super(message, cause);
    }
}