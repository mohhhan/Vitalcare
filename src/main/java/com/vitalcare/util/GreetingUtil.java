package com.vitalcare.util;

import java.time.LocalTime;

/**
 * Utility class providing time-based greetings for the patient dashboard.
 */
public final class GreetingUtil {

    private GreetingUtil() {
    }

    public static String getTimeGreeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good Morning";
        } else if (hour < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }
}
