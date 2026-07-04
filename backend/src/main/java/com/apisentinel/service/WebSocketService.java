package com.apisentinel.service;

import com.apisentinel.dto.websocket.MonitoringUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendMonitoringUpdate(MonitoringUpdate update) {
        messagingTemplate.convertAndSend("/topic/monitoring", update);
    }
}