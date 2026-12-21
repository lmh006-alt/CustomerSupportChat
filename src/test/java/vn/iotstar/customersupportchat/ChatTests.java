package vn.iotstar.customersupportchat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import vn.iotstar.customersupportchat.controller.ChatController;
import vn.iotstar.customersupportchat.model.ChatMessage;
import static org.assertj.core.api.Assertions.assertThat;

class ChatTests {
    private final List<Message<?>> sent = new ArrayList<>();
    private final ChatController controller = new ChatController(
            new SimpMessagingTemplate((message, timeout) -> sent.add(message)));
    private final UUID room = UUID.randomUUID();

    @Test
    void routesBothDirections() {
        controller.receive(new ChatMessage.Request(room, "An", "Xin chào"));
        controller.reply(new ChatMessage.Request(room, "An", "Chào bạn"));
        String customerTopic = "/topic/customer/" + room;
        assertThat(sent).extracting(m -> SimpMessageHeaderAccessor.getDestination(m.getHeaders()))
                .containsExactly("/topic/support", customerTopic, "/topic/support", customerTopic);
        assertThat(sent).extracting(m -> ((ChatMessage) m.getPayload()).staff())
                .containsExactly(false, false, true, true);
    }

    @Test
    void rejectsInvalidMessages() {
        controller.receive(new ChatMessage.Request(room, " ", "Xin chào"));
        controller.reply(new ChatMessage.Request(room, "An", " "));
        controller.receive(new ChatMessage.Request(room, "An", "a".repeat(1001)));
        assertThat(sent).isEmpty();
    }
}
