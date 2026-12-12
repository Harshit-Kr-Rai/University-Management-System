package com.university.util;

import java.util.Collection;

/** Generates sequential ids such as S0001, F0003 based on ids already in use. */
public final class IdGenerator {
    private IdGenerator() { }

    public static String next(String prefix, int width, Collection<String> existingIds) {
        int max = 0;
        for (String id : existingIds) {
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) { /* not one of ours */ }
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
