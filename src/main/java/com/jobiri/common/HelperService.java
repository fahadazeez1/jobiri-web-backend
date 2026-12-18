package com.jobiri.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HelperService {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("EEE, d MMM 'at' h:mm a", Locale.ENGLISH);

    public String toSlug(String value) {
        return value.toLowerCase(Locale.ENGLISH).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    public String normaliseEmail(String email) {
        return email.trim().toLowerCase(Locale.ENGLISH);
    }

    /** Such as: +919876543210. Only Indian mobiles, so nobody can make us pay for calls to other countries. */
    public String toIndianMobile(String phone) {
        String digits = phone.replaceAll("[\\s()-]", "").replaceFirst("^(\\+91|91(?=\\d{10}$)|0)", "");
        if (!digits.matches("[6-9]\\d{9}")) {
            throw badRequest("Enter an Indian mobile number with 10 digits");
        }
        return "+91" + digits;
    }

    /** Such as: Thu, 17 Dec at 9:00 AM */
    public String formatWhen(Instant value) {
        return WHEN.format(value.atZone(ZoneId.systemDefault()));
    }

    public double round(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    public ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    public ResponseStatusException unavailable(String message) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message);
    }

    public ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
