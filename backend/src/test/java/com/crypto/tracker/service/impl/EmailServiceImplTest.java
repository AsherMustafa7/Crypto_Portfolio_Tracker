package com.crypto.tracker.service.impl;

import com.crypto.tracker.config.RedisConfig;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Capture outgoing messages without connecting to Gmail. */
class EmailServiceImplTest {
    private final JavaMailSender sender = mock(JavaMailSender.class);
    private final RedisConfig config = new RedisConfig(false, 300);
    private final String from = "sender@example.com";
    private final String to = "recipient@example.com";
    private final EmailServiceImpl service = new EmailServiceImpl(sender, config, from, "test");

    private SimpleMailMessage sent() {
        var capture = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(capture.capture());
        return capture.getValue();
    }

    @Test
    void addressesRegisteredUser() {
        service.sendOtpEmail(to, "123456");
        var mail = sent();
        assertEquals(from, mail.getFrom());
        assertArrayEquals(new String[]{to}, mail.getTo());
    }

    @Test
    void includesCodeAndValidityInBodyOnly() {
        service.sendOtpEmail(to, "123456");
        var mail = sent();
        assertTrue(mail.getText().contains("123456"));
        assertTrue(mail.getText().contains("300 seconds"));
        assertFalse(mail.getSubject().contains("123456"));
    }

    @Test
    void priceAlertPreservesPrecision() {
        service.sendPriceAlertEmail(to, "BTC", new BigDecimal("1.23456789"), BigDecimal.ONE, "ABOVE");
        assertEquals("BTC is ABOVE your target of USD 1. Current price: USD 1.23456789.", sent().getText());
    }

    @Test
    void skipsMissingPassword() {
        new EmailServiceImpl(sender, config, from, " ").sendOtpEmail(to, "123456");
        verifyNoInteractions(sender);
    }

    @Test
    void skipsMissingSender() {
        new EmailServiceImpl(sender, config, "", "test").sendOtpEmail(to, "123456");
        verifyNoInteractions(sender);
    }

    @Test
    void handlesSmtpFailure() {
        doThrow(new MailSendException("offline")).when(sender).send(any(SimpleMailMessage.class));
        assertDoesNotThrow(() -> service.sendOtpEmail(to, "123456"));
        verify(sender).send(any(SimpleMailMessage.class));
    }
}
