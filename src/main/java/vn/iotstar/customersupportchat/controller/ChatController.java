package vn.iotstar.customersupportchat.controller;

import java.time.Instant;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import vn.iotstar.customersupportchat.model.ChatMessage;
import vn.iotstar.customersupportchat.model.ChatMessage.Request;

@Controller
public class ChatController {
    private final SimpMessagingTemplate broker;

    public ChatController(SimpMessagingTemplate broker) {
        this.broker = broker;
    }

    @MessageMapping("/customer")
    public void receive(Request request) {
        publish(request, false);
    }

    @MessageMapping("/support")
    public void reply(Request request) {
        publish(request, true);
    }

    private void publish(Request request, boolean staff) {
        if (request.room() == null || !valid(request.customer(), 50) || !valid(request.content(), 1000)) {
            return;
        }
        var message = new ChatMessage(request.room(), request.customer().strip(),
                request.content().strip(), staff, Instant.now());
        broker.convertAndSend("/topic/support", message);
        broker.convertAndSend("/topic/customer/" + message.room(), message);
    }

    private boolean valid(String value, int limit) {
        return value != null && !value.isBlank() && value.length() <= limit;
    }
}
