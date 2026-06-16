//when you try to enter the duplicate data ,this file is used to avoid creating that data in database
package com.hrms.hrms_backend.exception;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}