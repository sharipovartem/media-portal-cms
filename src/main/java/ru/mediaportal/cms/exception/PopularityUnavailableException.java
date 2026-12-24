package ru.mediaportal.cms.exception;

public class PopularityUnavailableException extends RuntimeException {

    public PopularityUnavailableException(Throwable cause) {
        super("Статистика временно недоступна", cause);
    }
}
