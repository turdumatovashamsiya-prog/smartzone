package com.smartzone.exception;

/**
 * A business rule forbids the action, for example deleting a category that still has products,
 * reviewing a product that was never bought or moving an order from DELIVERED back to PENDING.
 * messageKey is a key from messages_*.properties, so the controller can show it in the user's language.
 */
public class OperationNotAllowedException extends RuntimeException {
    private final String messageKey;

    public OperationNotAllowedException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }

    public String getMessageKey() { return messageKey; }
}
