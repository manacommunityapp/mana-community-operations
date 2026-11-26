package com.manacommunity.operations.websocket;

import org.springframework.stereotype.Component;

@Component
public class WebSocketSessionTracker {

    public boolean hasActiveSessions() {
        return true;
    }
}
