//When request is logically wrong:
/*
Prevents invalid operations
Protects business logic
Stops wrong updates/deletes
 */
package com.hrms.hrms_backend.exception;

public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}