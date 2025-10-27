package com.medistore.medistore.service.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailSenderService {

    private final JavaMailSender mailSender;

    @Value("${medistore.email.enabled:true}") private boolean enabled;
    @Value("${medistore.mail.to:owner@example.com}") private String to;
    @Value("${medistore.mail.from:no-reply@medistore.local}") private String from;

    public EmailSenderService(JavaMailSender mailSender) { this.mailSender = mailSender; }

    public boolean isEnabled() { return enabled; }

    public void sendHtml(String subject, String html) {
        if (!enabled) return;
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, "UTF-8");
            h.setFrom(from);
            h.setTo(to);
            h.setSubject(subject);
            h.setText(html, true);
            mailSender.send(msg);
        } catch (Exception ignored) {}
    }

    public static String buildTableEmail(String title, String subtitle, java.util.List<String> rows) {
        StringBuilder b = new StringBuilder();
        b.append("<h2>").append(title).append("</h2>");
        b.append("<p>").append(subtitle).append("</p>");
        b.append("<table border='1' cellpadding='6' cellspacing='0'>")
                .append("<tr><th>Code</th><th>Name</th><th>Category</th><th>Stock</th><th>Min</th><th>Expiry</th><th>Status</th></tr>");
        rows.forEach(b::append);
        b.append("</table>");
        return b.toString();
    }

    public static String tr(String code, String name, String cat, int stock, int min, String expiry, String status) {
        return "<tr><td>"+code+"</td><td>"+name+"</td><td>"+cat+"</td><td>"+stock+
                "</td><td>"+min+"</td><td>"+expiry+"</td><td>"+status+"</td></tr>";
    }
}
