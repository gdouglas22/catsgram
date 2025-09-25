package ru.yandex.practicum.catsgram.exception;

public class ConditionsNotMetException extends RuntimeException {

    public ConditionsNotMetException() {
        super();
    }

    public ConditionsNotMetException(String message) {
        super(message);
    }

    public ConditionsNotMetException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConditionsNotMetException(Throwable cause) {
        super(cause);
    }
}

