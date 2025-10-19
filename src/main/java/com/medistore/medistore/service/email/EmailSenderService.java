package com.medistore.medistore.service.email;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Service
public class EmailSenderService {

    private final JavaMailSender mailSender;

    @Value("${medistore.alert.enabled:true}")
    private boolean alertsEnabled;

    @Value("${medistore.alert.to}")
    private String toList;

    @Value("${spring.mail.from}")
    private String from;

    @Value("${spring.mail.fromName:MediStore Alerts}")
    private String fromName;

    public EmailSenderService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean isEnabled() { return alertsEnabled; }

    private InternetAddress[] recipientAddresses() throws Exception {
        if (toList == null || toList.isBlank()) return new InternetAddress[0];
        return Arrays.stream(toList.split("\\s*,\\s*"))
                .filter(s -> !s.isBlank())
                .map(s -> {
                    try {
                        if (s.contains("<") && s.contains(">")) {
                            String name = s.substring(0, s.indexOf('<')).trim();
                            String email = s.substring(s.indexOf('<') + 1, s.indexOf('>')).trim();
                            return new InternetAddress(email, name, StandardCharsets.UTF_8.name());
                        }
                        return new InternetAddress(s.trim());
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(a -> a != null)
                .toArray(InternetAddress[]::new);
    }

    public void sendHtml(@NonNull String subject, @NonNull String htmlBody) {
        if (!alertsEnabled) return;
        try {
            InternetAddress[] tos = recipientAddresses();
            if (tos.length == 0) return;

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_NO,
                    StandardCharsets.UTF_8.name());
            helper.setTo(tos);
            helper.setFrom(new InternetAddress(from, fromName).toString());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception ignored) { }
    }

    // helpers to format HTML safely
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String tr(String code, String name, String category, int stock, int min, String expiry, String status) {
        return """
        <tr>
          <td>%s</td><td>%s</td><td>%s</td>
          <td align="right">%d</td><td align="right">%d</td>
          <td>%s</td><td>%s</td>
        </tr>
        """.formatted(escape(code), escape(name), escape(category), stock, min, escape(expiry), escape(status));
    }

    public static String buildTableEmail(String heading, String intro, java.util.List<String> rowsHtml) {
        String rows = String.join("\n", rowsHtml);
        return """
      <div>
        <h3>%s</h3>
        <p>%s</p>
        <table border="1" cellpadding="6" cellspacing="0">
          <thead>
            <tr>
              <th>Code</th><th>Name</th><th>Category</th>
              <th>Stock</th><th>Min</th><th>Expiry</th><th>Status</th>
            </tr>
          </thead>
          <tbody>
            %s
          </tbody>
        </table>
      </div>
      """.formatted(escape(heading), escape(intro), rows);
    }
}

