package com.mcpServer;

import java.time.format.DateTimeFormatter;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class McpTools {

    private final EmailService svc;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public McpTools(EmailService svc) {
        this.svc = svc;
    }
    // ---------------------------
    // SUMMARY
    // ---------------------------
    @Tool(name = "mail_summary", description = "High-level mailbox summary.")
    public String summary() {
        long unreadCount = svc.unread();

        return """
                Mailbox Summary

                - Total unread emails: %d

                Use:
                • email_list_folders → to view folders
                • search_emails → to search mailbox
                • get_email → to open specific messages
                """.formatted(unreadCount);
    }

    // ---------------------------
    // LIST FOLDERS
    // ---------------------------
    @Tool(name = "listof_folders", description = "Return available  folders are......")
    public String list() {
        StringBuilder sb = new StringBuilder(" Outlook Folders:\n\n");
        svc.listFolders().forEach(f -> sb.append("- ").append(f).append("\n"));
        return sb.toString();
    }

    // ---------------------------
    // GET FULL EMAIL
    // ---------------------------
    @Tool(name = "get_email", description = "Fetch a single email by ID.")
    public String getEmail(String id) {
        var e = svc.get(id);
        if (e == null)
            return "Email not found.";

        StringBuilder sb = new StringBuilder();
        sb.append(" Email Details\n");
        sb.append("ID: ").append(e.getId()).append("\n");
        sb.append("From: ").append(e.getFrom()).append("\n");
        sb.append("To: ").append(e.getTo()).append("\n");
        sb.append("Folder: ").append(e.getFolder()).append("\n");
        sb.append("Sent: ").append(fmt.format(e.getSentAt())).append("\n");
        sb.append("Subject: ").append(e.getSubject()).append("\n");
        sb.append("Unread: ").append(e.isUnread() ? "Yes" : "No").append("\n");
        sb.append("Tags: ").append(String.join(", ", e.getTags())).append("\n\n");

        sb.append(" Body:\n");
        sb.append(e.getBody());

        return sb.toString();
    }


    // ---------------------------
    // SEARCH EMAILS (query required, unread optional)
    // ---------------------------
    @Tool(
            name = "search_emails",
            description = "Search emails using a natural language query. Optionally filter unread messages."
    )
    public String search(String query, Boolean unread) {

        // Default behavior
        boolean unreadOnly = unread != null && unread;

        // We call EmailService with:
        // folder = null
        // max = null (will default to 10)
        var emails = svc.search(query, null, unreadOnly, null);

        if (emails.isEmpty()) {
            return "No matching emails found.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(" Search Results").append("\n");
        sb.append("Query: ").append(query).append("\n");
        sb.append("Unread Only: ").append(unreadOnly ? "Yes" : "No").append("\n");
        sb.append("Results: ").append(emails.size()).append("\n\n");

        for (var e : emails) {
            sb.append("--------------------------------------------------\n");
            sb.append(" Email\n");
            sb.append("ID: ").append(e.getId()).append("\n");
            sb.append("From: ").append(e.getFrom()).append("\n");
            sb.append("To: ").append(e.getTo()).append("\n");
            sb.append("Folder: ").append(e.getFolder()).append("\n");
            sb.append("Sent: ").append(fmt.format(e.getSentAt())).append("\n");
            sb.append("Subject: ").append(e.getSubject()).append("\n");
            sb.append("Unread: ").append(e.isUnread() ? "Yes" : "No").append("\n");
            sb.append("Tags: ").append(String.join(", ", e.getTags())).append("\n");
            sb.append("--------------------------------------------------\n\n");
        }
        return sb.toString();
    }

}