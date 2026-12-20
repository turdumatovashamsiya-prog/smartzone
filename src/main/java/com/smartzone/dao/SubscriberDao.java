package com.smartzone.dao;

public interface SubscriberDao {
    /** Returns true if the e-mail was new. */
    boolean saveIfAbsent(String email);
}
