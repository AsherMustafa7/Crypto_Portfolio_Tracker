package com.crypto.tracker.service;

import java.math.BigDecimal;

/** Shared by password recovery (B3) and price alerts (B11). */
public interface EmailService {
    void sendOtpEmail(String toEmail, String otp);
    void sendPriceAlertEmail(String toEmail, String symbol, BigDecimal currentPrice,
                             BigDecimal targetPrice, String conditionType);
}
