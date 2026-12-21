package vn.iotstar.customersupportchat.model;

import java.time.Instant;
import java.util.UUID;

public record ChatMessage(UUID room, String customer, String content, boolean staff, Instant sentAt) {
    public record Request(UUID room, String customer, String content) {}
}
