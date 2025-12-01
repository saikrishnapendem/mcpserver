package com.mcpServer;


import java.time.LocalDateTime;
import java.util.List;

public class Email {
    private String id, from, to, subject, body, folder;
    private LocalDateTime sentAt;
    private boolean unread;
    private List<String> tags;

    public Email(String id, String from, String to, String subject, String body, String folder, LocalDateTime sentAt,
                 boolean unread, List<String> tags) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.folder = folder;
        this.sentAt = sentAt;
        this.unread = unread;
        this.tags = tags;
    }

    public String getId() {
        return id;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public String getFolder() {
        return folder;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public boolean isUnread() {
        return unread;
    }

    public List<String> getTags() {
        return tags;
    }
}
