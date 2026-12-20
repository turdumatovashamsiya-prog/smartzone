package com.smartzone.controller;

import java.net.URI;

/** Helper for "go back to the page where the button was pressed". Only our own paths are used, never a foreign host. */
final class Redirects {
    private Redirects() { }

    static String backTo(String referer, String fallback) {
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                String path = uri.getRawPath();
                if (path != null && path.startsWith("/") && !path.startsWith("//")) {
                    return "redirect:" + path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
                }
            } catch (IllegalArgumentException ignored) {
                // malformed header: use the fallback
            }
        }
        return "redirect:" + fallback;
    }
}
