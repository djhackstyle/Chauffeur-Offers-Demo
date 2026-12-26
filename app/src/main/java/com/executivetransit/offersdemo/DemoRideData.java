package com.executivetransit.offersdemo;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Shared formatting and legacy-data recovery for the offline demo editor. */
final class DemoRideData {
    private static final Pattern HOURS = Pattern.compile("^([0-9]{1,2})(?:\\s*(?:h|hrs?|hours?))?$",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern KM = Pattern.compile("^([0-9]+(?:[.,][0-9]+)?)(?:\\s*km)?$",
        Pattern.CASE_INSENSITIVE);

    private DemoRideData() {}

    static int parseHours(String value, int fallback) {
        Matcher matcher = HOURS.matcher(value.trim());
        if (!matcher.matches()) return fallback;
        int hours = Integer.parseInt(matcher.group(1));
        return hours >= 1 && hours <= 24 ? hours : fallback;
    }

    static String hoursLabel(int hours) {
        return hours + (hours == 1 ? " hour" : " hours");
    }

    static String distanceKm(String value) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) return "";
        Matcher matcher = KM.matcher(trimmed);
        if (!matcher.matches()) return null;
        BigDecimal distance = new BigDecimal(matcher.group(1).replace(',', '.'));
        return distance.stripTrailingZeros().toPlainString();
    }

    static String addressTitle(String address) {
        String trimmed = address.trim();
        int comma = trimmed.indexOf(',');
        return comma > 0 ? trimmed.substring(0, comma).trim() : trimmed;
    }

    static String airportCode(String name) {
        String normalized = name.toUpperCase(Locale.US);
        if (normalized.matches(".*\\bJFK\\b.*") || normalized.contains("KENNEDY")) return "JFK";
        if (normalized.matches(".*\\bEWR\\b.*") || normalized.contains("NEWARK LIBERTY")) return "EWR";
        if (normalized.matches(".*\\bLGA\\b.*") || normalized.contains("LAGUARDIA")) return "LGA";
        return "NYC";
    }

    static String recoveredDestination(String savedAddress, String legacyDuration, String defaultAddress) {
        String trimmed = legacyDuration.trim();
        // Older versions sometimes stored a transfer destination in the duration field.
        if ((savedAddress.trim().isEmpty() || savedAddress.equals(defaultAddress))
                && !trimmed.isEmpty() && parseHours(trimmed, -1) < 0
                && !trimmed.toLowerCase(Locale.US).matches(".*\\b(hours?|hrs?|minutes?|mins?)\\b.*")) {
            return trimmed;
        }
        return savedAddress;
    }
}
