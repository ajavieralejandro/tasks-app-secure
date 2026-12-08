package com.tasks.business.exceptions;

// Added: custom exception for ownership/authorization failures (HTTP 403)
public class PermissionException extends Exception {

    public PermissionException(String message) {
        super(message);
    }

}