package com.flowin.wms.exception;

public class ThereAreSkusInPlaceException extends RuntimeException {
    private final String exceptionMessage;
    private final String whereAreSkusFound;
    private final String exceptionLocation;

    public ThereAreSkusInPlaceException(String message, String place, String location) {
        super(message);
        exceptionMessage = message;
        whereAreSkusFound = place;
        exceptionLocation = location;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public String getWhereAreSkusFound() {
        return whereAreSkusFound;
    }

    public String getExceptionLocation() {
        return exceptionLocation;
    }
}
