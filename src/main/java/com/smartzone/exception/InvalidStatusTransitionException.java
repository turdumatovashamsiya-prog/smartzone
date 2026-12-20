package com.smartzone.exception;

import com.smartzone.model.OrderStatus;

/** The order cannot go from its current status to the requested one (see OrderStatus.next()). */
public class InvalidStatusTransitionException extends OperationNotAllowedException {
    private final OrderStatus from;
    private final OrderStatus to;

    public InvalidStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("error.status.transition");
        this.from = from;
        this.to = to;
    }

    public OrderStatus getFrom() { return from; }
    public OrderStatus getTo() { return to; }

    @Override
    public String getMessage() { return "Order status cannot change from " + from + " to " + to; }
}
