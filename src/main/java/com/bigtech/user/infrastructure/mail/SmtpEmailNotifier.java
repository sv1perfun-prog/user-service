package com.bigtech.user.infrastructure.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bigtech.user.application.port.EmailNotifier;

/**
 * Sends the emails over SMTP. A failed send is logged and not thrown: registration must still
 * succeed, and the user can ask for a new link.
 */
@Component
class SmtpEmailNotifier implements EmailNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(SmtpEmailNotifier.class);

    private static final String FROM_PROPERTY = "${app.mail.from}";
    private static final String FRONTEND_URL_PROPERTY = "${app.frontend.base-url}";
    private static final String VERIFY_EMAIL_PAGE = "/verify-email?token=";
    private static final String RESET_PASSWORD_PAGE = "/reset-password?token=";
    private static final String VERIFICATION_SUBJECT = "Confirm your email";
    private static final String VERIFICATION_TEXT = """
            Hello, %s!

            Confirm your email address by opening this link:
            %s

            If you did not create an account, ignore this email.
            """;
    private static final String RESET_SUBJECT = "Reset your password";
    private static final String RESET_TEXT = """
            Hello, %s!

            To choose a new password, open this link:
            %s

            If you did not ask for it, ignore this email. Your password stays the same.
            """;
    private static final String TRAILING_SLASHES = "/+$";
    private static final String NOTHING = "";
    private static final String SEND_FAILED = "Could not send email to user";

    private final JavaMailSender mailSender;
    private final String from;
    private final String frontendBaseUrl;

    SmtpEmailNotifier(final JavaMailSender mailSender,
                      @Value(FROM_PROPERTY) final String from,
                      @Value(FRONTEND_URL_PROPERTY) final String frontendBaseUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.frontendBaseUrl = frontendBaseUrl.replaceAll(TRAILING_SLASHES, NOTHING);
    }

    @Override
    public void sendEmailVerification(final String email, final String fullName, final String token) {
        send(email, VERIFICATION_SUBJECT,
                VERIFICATION_TEXT.formatted(fullName, frontendBaseUrl + VERIFY_EMAIL_PAGE + token));
    }

    @Override
    public void sendPasswordReset(final String email, final String fullName, final String token) {
        send(email, RESET_SUBJECT,
                RESET_TEXT.formatted(fullName, frontendBaseUrl + RESET_PASSWORD_PAGE + token));
    }

    private void send(final String to, final String subject, final String text) {
        final SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
        } catch (final MailException e) {
            LOG.error(SEND_FAILED, e);
        }
    }
}
