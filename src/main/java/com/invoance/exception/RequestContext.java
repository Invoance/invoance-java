package com.invoance.exception;

/** The HTTP method + path an error was raised for. */
public final class RequestContext {
    private final String method;
    private final String path;

    public RequestContext(String method, String path) {
        this.method = method;
        this.path = path;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    @Override
    public String toString() {
        return method + " " + path;
    }
}
