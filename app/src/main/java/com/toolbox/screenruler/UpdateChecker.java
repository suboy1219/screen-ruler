package com.toolbox.screenruler;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class UpdateChecker {
    static final String PROJECT_URL = "https://github.com/suboy1219/screen-ruler";
    private static final String API_URL = "https://api.github.com/repos/suboy1219/screen-ruler/releases/latest";
    private static final Pattern VERSION = Pattern.compile(
            "^[vV]?(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:\\.(0|[1-9]\\d*))?(?:\\+[\\da-zA-Z.-]+)?$");

    static final class Result {
        final String tag;
        final boolean newer;
        final String releaseUrl;

        Result(String tag, boolean newer) {
            this.tag = tag;
            this.newer = newer;
            // Stable numeric tags cannot contain path or query characters.
            this.releaseUrl = PROJECT_URL + "/releases/tag/" + tag;
        }
    }

    static Result check(String currentVersion) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(API_URL).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("User-Agent", "ScreenRuler/" + currentVersion);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int status = connection.getResponseCode();
            if (status == 404) return null;
            if (status != 200) throw new IOException("GitHub HTTP " + status);
            StringBuilder body = new StringBuilder();
            long deadline = System.nanoTime() + 10000000000L;
            try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                char[] buffer = new char[4096];
                int count;
                while ((count = reader.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted() || System.nanoTime() > deadline) {
                        throw new IOException("Update check cancelled or timed out");
                    }
                    if (body.length() + count > 1024 * 1024) throw new IOException("Release response too large");
                    body.append(buffer, 0, count);
                }
            }
            return parseRelease(body.toString(), currentVersion);
        } finally {
            connection.disconnect();
        }
    }

    static Result parseRelease(String body, String currentVersion) throws Exception {
        JSONObject release = new JSONObject(body);
        if (release.optBoolean("draft") || release.optBoolean("prerelease")) return null;
        String tag = release.getString("tag_name").trim();
        int[] latest = parseVersion(tag);
        int[] current = parseVersion(currentVersion);
        boolean newer = false;
        for (int i = 0; i < latest.length; i++) {
            if (latest[i] != current[i]) {
                newer = latest[i] > current[i];
                break;
            }
        }
        return new Result(tag, newer);
    }

    private static int[] parseVersion(String value) throws IOException {
        Matcher match = VERSION.matcher(value);
        if (!match.matches()) throw new IOException("Invalid stable version");
        int[] parts = new int[4];
        try {
            for (int i = 0; i < parts.length; i++) {
                parts[i] = match.group(i + 1) == null ? 0 : Integer.parseInt(match.group(i + 1));
            }
        } catch (NumberFormatException error) {
            throw new IOException("Invalid version number", error);
        }
        return parts;
    }
}
