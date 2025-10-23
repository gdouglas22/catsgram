package ru.yandex.practicum.catsgram.exception;

public class DuplicatedDataException extends RuntimeException {

    public DuplicatedDataException() {
        super();
    }

    public DuplicatedDataException(String message) {
        super(message);
    }

    public DuplicatedDataException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicatedDataException(Throwable cause) {
        super(cause);
    }
}