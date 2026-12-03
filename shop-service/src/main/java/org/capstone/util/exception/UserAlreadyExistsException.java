package org.capstone.util.exception;

import jakarta.persistence.PersistenceException;

public class UserAlreadyExistsException extends PersistenceException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
