package org.example;

import java.util.HashMap;
import java.util.Map;

public class SessionManager {
    private static final Map<String, String> sessions = new HashMap<>();

    public static void setSession(String sessionId, String username) {
        sessions.put(sessionId, username);
    }

    public static String getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public static void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
}
