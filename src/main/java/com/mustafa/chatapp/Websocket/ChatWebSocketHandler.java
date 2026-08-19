package com.mustafa.chatapp.Websocket;
import tools.jackson.databind.ObjectMapper;
import com.mustafa.chatapp.DTO.RequestDto.MessageRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.MessageResponseDto;
import com.mustafa.chatapp.Service.MessageService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final MessageService messageService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, Set<WebSocketSession>> roomSessions = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(MessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        IncomingMessage incoming = objectMapper.readValue(message.getPayload(), IncomingMessage.class);

        String roomId = incoming.getRoomId();
        String type = incoming.getType();

        roomSessions.putIfAbsent(roomId, ConcurrentHashMap.newKeySet());
        roomSessions.get(roomId).add(session);

        if ("JOIN".equalsIgnoreCase(type)) {
            String joinNotice = incoming.getSender() + " joined the room";
            broadcastToRoom(roomId, joinNotice);
            return;
        }

        MessageRequestDto requestDto = new MessageRequestDto();
        requestDto.setUserId(incoming.getUserId());
        requestDto.setSender(incoming.getSender());
        requestDto.setContent(incoming.getContent());

        MessageResponseDto savedMessage = messageService.sendMessage(roomId, requestDto);

        if (savedMessage == null) {
            session.sendMessage(new TextMessage("Error: Room not found"));
            return;
        }

        String outgoingJson = objectMapper.writeValueAsString(savedMessage);

        broadcastToRoom(roomId, outgoingJson);
    }

    private void broadcastToRoom(String roomId, String jsonMessage) throws Exception {
        Set<WebSocketSession> sessions = roomSessions.get(roomId);

        if (sessions == null) return;

        for (WebSocketSession webSocketSession : sessions) {
            if (webSocketSession.isOpen()) {
                webSocketSession.sendMessage(new TextMessage(jsonMessage));
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        for (Set<WebSocketSession> sessions : roomSessions.values()) {
            sessions.remove(session);
        }
    }
    @Override
    public void afterConnectionEstablished(
            WebSocketSession session
    ) {

        System.out.println("CONNECTED : "
                + session.getId());

    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception
    ) {

        System.out.println("SOCKET ERROR");

        exception.printStackTrace();

    }

    private static class IncomingMessage {
        private long userId;
        private String roomId;
        private String sender;
        private String content;
        private String type;


        public Long getUserId() {
            return userId;
        }
        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getRoomId() { return roomId; }
        public void setRoomId(String roomId) { this.roomId = roomId; }

        public String getSender() { return sender; }
        public void setSender(String sender) { this.sender = sender; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}