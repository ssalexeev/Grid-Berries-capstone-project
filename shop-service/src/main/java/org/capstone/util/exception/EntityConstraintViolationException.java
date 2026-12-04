package org.capstone.util.exception;

import jakarta.persistence.PersistenceException;

public class EntityConstraintViolationException extends PersistenceException {
    public EntityConstraintViolationException(String message) {
        super(message);
    }
}
