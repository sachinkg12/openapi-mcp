package com.sg.oamcp.errors;

/** Minimal projection of the backend response that error handlers inspect. */
public record HttpResponse(int status, String body) {

    public boolean isSuccess() {
        return status >= 200 && status < 300;
    }
}
