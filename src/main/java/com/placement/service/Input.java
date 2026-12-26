package com.placement.service;

import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

// Validate input and return useful HTTP errors.
public final class Input {
    private Input() {}

    public static ResponseStatusException error(HttpStatus s, String m) {
        return new ResponseStatusException(s, m);
    }

    public static String str(Map<String, Object> b, String k) {
        Object val = b.get(k);
        return val == null ? "" : val.toString().trim();
    }

    public static String required(Map<String, Object> b, String k, int max) {
        String v = str(b, k);
        if (v.isBlank() || v.length() > max) throw error(HttpStatus.BAD_REQUEST, "Invalid " + k);
        return v;
    }

    public static double number(Map<String, Object> b, String k, double min, double max) {
        try {
            double v = Double.parseDouble(str(b, k));
            if (!Double.isFinite(v) || v < min || v > max) throw new IllegalArgumentException();
            return v;
        } catch (Exception e) {
            throw error(HttpStatus.BAD_REQUEST, "Invalid " + k);
        }
    }
}
