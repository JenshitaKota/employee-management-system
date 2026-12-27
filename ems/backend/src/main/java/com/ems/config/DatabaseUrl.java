package com.ems.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Hosting services give one address like postgresql://user:pass@host/db?sslmode=require,
 * while Java's database driver wants the address, user and password separately.
 */
public final class DatabaseUrl {

    private DatabaseUrl() {
    }

    public static Map<String, String> toSpringProperties(String url) {
        URI uri = URI.create(url);
        String[] login = uri.getRawUserInfo() == null ? new String[0] : uri.getRawUserInfo().split(":", 2);
        if (login.length != 2 || uri.getHost() == null) {
            // The address holds a password, so it must not end up in the error or the logs.
            throw new IllegalArgumentException("DATABASE_URL must look like postgresql://user:password@host/database");
        }
        String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
        String ssl = uri.getRawQuery() != null && uri.getRawQuery().contains("sslmode=require") ? "?sslmode=require" : "";
        return Map.of(
                "spring.datasource.url", "jdbc:postgresql://" + uri.getHost() + port + uri.getPath() + ssl,
                "spring.datasource.username", decode(login[0]),
                "spring.datasource.password", decode(login[1]));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
