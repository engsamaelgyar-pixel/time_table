package com.school.timetable.model;

/**
 * Enumeration representing supported virtual meeting platforms for online lessons.
 */
public enum PlatformType {
    ZOOM("Zoom", "https://zoom.us/j/"),
    TEAMS("Microsoft Teams", "https://teams.microsoft.com/l/meetup-join/"),
    GOOGLE_MEET("Google Meet", "https://meet.google.com/"),
    WEBEX("Cisco Webex", "https://webex.com/meet/");

    private final String displayName;
    private final String baseUrl;

    PlatformType(String displayName, String baseUrl) {
        this.displayName = displayName;
        this.baseUrl = baseUrl;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
