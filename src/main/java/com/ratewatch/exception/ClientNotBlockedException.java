package com.ratewatch.exception;
public class ClientNotBlockedException extends RuntimeException {
    public ClientNotBlockedException(String key) { super("Client not currently blocked: " + key); }
}
