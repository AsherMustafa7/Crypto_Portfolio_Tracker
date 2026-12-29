package com.crypto.tracker.service.impl;

import com.crypto.tracker.config.RedisConfig;
import com.crypto.tracker.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Sends plain-text notifications using Spring Boot's configured SMTP sender. */
@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger LOG = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final JavaMailSender sender;
    private final RedisConfig config;
    private final String from;
    private final boolean configured;

    public EmailServiceImpl(JavaMailSender sender, RedisConfig config,
                            @Value("${spring.mail.username:}") String from,
                            @Value("${spring.mail.password:}") String password) {
        this.sender = sender;
        this.config = config;
        this.from = from;
        this.configured = !from.isBlank() && !password.isBlank();
    }

    @Override
    @Async
    public void sendOtpEmail(String toEmail, String otp) {
        send(toEmail, "Crypto Portfolio Tracker - Password reset",
                "Your password reset code is " + otp + ". It expires in "
                        + config.getOtpExpiration().toSeconds() + " seconds.\n"
                        + "Do not share this code. If you did not request it, ignore this email.");
    }

    @Override
    @Async
    public void sendPriceAlertEmail(String toEmail, String symbol, BigDecimal currentPrice,
                                    BigDecimal targetPrice, String conditionType) {
        send(toEmail, "Crypto Portfolio Tracker - Price alert",
                "%s is %s your target of USD %s. Current price: USD %s."
                        .formatted(symbol, conditionType, targetPrice.toPlainString(), currentPrice.toPlainString()));
    }

    private void send(String recipient, String subject, String body) {
        if (!configured) {
            LOG.warn("Email skipped because SMTP credentials are missing");
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        try {
            sender.send(message);
        } catch (MailException ex) {
            // SMTP errors can contain recipient details. Never log the message or OTP.
            LOG.error("Email delivery failed ({})", ex.getClass().getSimpleName());
        }
    }
}
