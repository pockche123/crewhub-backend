package com.crewhub.api.service;

import com.crewhub.api.dto.AssignmentNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyWorker(UUID workerId, AssignmentNotification notification) {
        messagingTemplate.convertAndSend("/topic/worker/" + workerId + "/assignments", notification);
    }
}
