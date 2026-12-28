package com.gio.secureops.realtime;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

@Component
public class OrderWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger log =
        LoggerFactory.getLogger(OrderWebSocketHandler.class);

    private ObjectMapper objectMapper;

    private static final Set<WebSocketSession> sessions =
        ConcurrentHashMap.newKeySet();

    public OrderWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);

        log.info("WebSocket client connected: sessionId={}, connectedClient={}",
            session.getId(),
            sessions.size()
        );
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);

        log.info("Websocket client disconnected: sessionId={}, status={}, connectedClient={}",
            session.getId(), status, sessions.size()
        );
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) 
    throws Exception {
        sessions.remove(session);

        log.warn("Websocket transport error: sessionId={}",
            session.getId(),
            exception
        );

        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    public void broadcast(OrderRealtimeMessage message) {
        String payload = toJson(message);

        for (WebSocketSession session: sessions) {
            sendToSession(session, payload);
        }

        log.info("WebSocket order notification broadcast completed: orderId={}, connectedClients={}",
            message.orderId(),
            sessions.size()
        );
    }

    private String toJson(OrderRealtimeMessage message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JacksonException ex) {
            throw new IllegalStateException("Could not serialize WebSocket message", ex);
        }
    }

    private void sendToSession(WebSocketSession session, String payload) {
        if (!session.isOpen()) {
            sessions.remove(session);
            return;
        }
        try {
            session.sendMessage(new TextMessage(payload));
        } catch (IOException ex) {
            sessions.remove(session);
            
            log.warn("Failed to send WebSocket message: sessionId={}",
                session.getId(),
                ex
            );
        }
    }
}
