package com.mcpServer;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class EmailService {

    private final List<Email> emails = new ArrayList<>();

    @PostConstruct
    void init() {

        // Inbox
        emails.add(new Email("1", "team@bankalerts.com", "you@outlook.com", "Transaction Alert",
                "Dear Customer,\n\nA transaction of Rs. 2,450 has been made on your debit card.\n\nRegards,\nBank Alerts Team",
                "Inbox", LocalDateTime.now().minusDays(1), true, List.of("bank", "transaction", "alert")));

        emails.add(new Email("2", "news@techdaily.com", "you@outlook.com", "Today's Tech Headlines",
                "Hello,\n\nHere are today’s top tech stories you should not miss.\n\nThanks,\nTech Daily",
                "Inbox", LocalDateTime.now().minusHours(5), true, List.of("news", "tech")));

        emails.add(new Email("3", "offers@shopkart.com", "you@outlook.com", "Mega Sale – Up to 70% Off!",
                "Hi,\n\nOur biggest sale of the year starts today. Grab your favourites now!\n\nTeam ShopKart",
                "Inbox", LocalDateTime.now().minusDays(2), false, List.of("sale", "shopping", "offers")));


       // Sent Items
        emails.add(new Email("4", "you@outlook.com", "hr@company.com", "Job Application - Java Developer",
                "Hello,\n\nKindly find my resume attached for the Java Developer position.\n\nRegards,\nKrishna",
                "Sent Items", LocalDateTime.now().minusDays(3), true, List.of("job", "application", "resume")));

        emails.add(new Email("5", "you@outlook.com", "billing@servicehub.com", "Invoice Request",
                "Hi Team,\n\nPlease share the invoice for my last month’s subscription.\n\nThank you.",
                "Sent Items", LocalDateTime.now().minusDays(1), false, List.of("invoice", "billing")));

        // EXACT FORMAT REQUESTED EXAMPLE
        emails.add(new Email("6", "you@outlook.com", "support@saas.com", "Login Issue",
                "Hi Support,\n\nI’m unable to log into my SaaS account since yesterday.\n\nRegards,\nUser",
                "Sent Items", LocalDateTime.now().minusDays(4), false, List.of("support", "login", "issue")));


        // Spam
        emails.add(new Email("7", "promo@randomdeals.com", "you@outlook.com", "Win a FREE iPhone!",
                "Congratulations!\n\nYou have been selected to win a FREE iPhone. Claim now!",
                "Spam", LocalDateTime.now().minusDays(5), false, List.of("spam", "offer")));

        emails.add(new Email("8", "unknown@lottery.com", "you@outlook.com", "Lottery Winnings",
                "Dear Winner,\n\nYour number has won $1,000,000. Reply to claim your prize.",
                "Spam", LocalDateTime.now().minusDays(10), false, List.of("lottery", "scam")));


        // Drafts
        emails.add(new Email("9", "you@outlook.com", "manager@company.com", "Leave Request",
                "Hello Sir,\n\nI would like to apply for leave for 2 days due to personal reasons.",
                "Drafts", LocalDateTime.now().minusHours(12), false, List.of("leave", "draft")));

        emails.add(new Email("10", "you@outlook.com", "friend@gmail.com", "Weekend Plans",
                "Hey,\n\nAre we still meeting this weekend? Let me know.",
                "Drafts", LocalDateTime.now().minusHours(3), false, List.of("plans", "weekend")));


    }

    public List<String> listFolders() {
        return emails.stream().map(Email::getFolder).distinct().sorted().toList();
    }

    public List<Email> search(String query, String folder, Boolean unread, Integer max) {
        if (query == null) {
            query = "";
        }

        // Normalize and tokenize sentence into keywords
        List<String> tokens = List.of(query.toLowerCase().split("\\s+"));

        boolean onlyUnread = unread != null && unread;

        return emails.stream()
                // folder filter
                .filter(e -> folder == null || folder.isBlank() || e.getFolder().equalsIgnoreCase(folder))

                // unread filter
                .filter(e -> !onlyUnread || e.isUnread())

                // keyword matching filter
                .filter(e -> {
                    if (tokens.isEmpty())
                        return true;

                    String subject = e.getSubject().toLowerCase();
                    String body = e.getBody().toLowerCase();
                    String from = e.getFrom().toLowerCase();

                    // ANY token matches (change to allMatch(...) if you want stricter)
                    return tokens.stream()
                            .anyMatch(token -> subject.contains(token) || body.contains(token) || from.contains(token)
                                    || e.getTags().stream().anyMatch(t -> t.toLowerCase().contains(token)));
                })
                .sorted(Comparator.comparing(Email::getSentAt).reversed())
                .limit(max == null ? 10 : max)

                .toList();
    }
    public Email get(String id) {
        return emails.stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null);
    }

    public long unread() {
        return emails.stream().filter(Email::isUnread).count();
    }
}
