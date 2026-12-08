package com.antasena.solution.util;

import java.util.Locale;

public final class Util {
    private Util() {
    }

    public static String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        StringBuilder normalized = new StringBuilder();
        for (int index = 0; index < phone.length(); index++) {
            char character = phone.charAt(index);
            if (Character.isDigit(character)) {
                normalized.append(character);
            }
        }
        return normalized.isEmpty() ? null : normalized.toString();
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String normalized = email.strip().toLowerCase(Locale.ROOT);
        return normalized.isEmpty() ? null : normalized;
    }

    public static String normalizeName(String name) {
        if (name == null) {
            return null;
        }
        String normalized = collapseWhitespace(name.strip().toLowerCase(Locale.ROOT));
        return normalized.isEmpty() ? null : normalized;
    }

    private static String collapseWhitespace(String value) {
        StringBuilder normalized = new StringBuilder();
        boolean pendingWhitespace = false;
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (Character.isWhitespace(character)) {
                pendingWhitespace = !normalized.isEmpty();
            } else {
                if (pendingWhitespace) {
                    normalized.append(' ');
                    pendingWhitespace = false;
                }
                normalized.append(character);
            }
        }
        return normalized.toString();
    }
}
