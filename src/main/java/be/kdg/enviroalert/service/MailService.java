package be.kdg.enviroalert.service;

import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;


/**
 * Service for sending email notifications using JavaMailSender.
 */
@Service
public class MailService {
    private static final Logger logger = LoggerFactory.getLogger(MailService.class);

    // JavaMailSender instance for handling email sending
    private final JavaMailSender mailSender;
    /**
     * Constructor to initialize the MailService with a JavaMailSender instance.
     *
     * @param mailSender the JavaMailSender implementation
     */

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an email with HTML content to the specified recipient.
     *
     * @param to      the recipient's email address
     * @param subject the subject of the email
     * @param text    the HTML content of the email
     */
    public void sendEmail(String to, String subject, String text) {
        try {

            // Create a MimeMessage for HTML content
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            // Set email details
            helper.setFrom("lesley.tiangamientchop@student.kdg.be");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, true); // Set `true` for HTML content

            // Send the email
            mailSender.send(message);
            logger.info("Email sent successfully to {}", to);
        } catch (MailException | MessagingException e) {
            logger.error("Failed to send email to {}: {}", to, e.getMessage());
        }

    }

    /**
     * Sends a plain text email to the specified recipient.
     * Useful for testing or sending simple notifications.
     *
     * @param to      the recipient's email address
     * @param subject the subject of the email
     * @param body    the plain text content of the email
     */

    public void sendTest(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("lesley.tiangamientchop@student.kdg.be");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);}
}

