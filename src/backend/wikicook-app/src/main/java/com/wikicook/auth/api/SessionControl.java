package com.wikicook.auth.api;

/**
 * Ending sessions for another module (011 FR-028: a password change keeps the current session and ends the others). Both
 * methods take part in the transaction of the caller, so a rollback keeps the sessions.
 */
public interface SessionControl {

    void revokeAllExcept(long userId, long keepSessionId);

    void revokeAll(long userId);
}
