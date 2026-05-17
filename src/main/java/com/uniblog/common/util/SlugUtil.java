package com.uniblog.common.util;

public class SlugUtil {

    private static final String EMPTY_STRING = "";
    private static final String HYPHEN = "-";
    private static final String REGEX_NON_ALPHANUMERIC = "[^a-zA-Z0-9\\s-]";
    private static final String REGEX_MULTIPLE_SPACES = "\\s+";
    private static final String REGEX_MULTIPLE_HYPHENS = "-+";

    /**
     * Convert a string to a URL-friendly slug.
     * Converts to lowercase, replaces non-alphanumeric characters with hyphens,
     * collapses multiple hyphens, and trims leading/trailing hyphens.
     *
     * @param input the input string to convert
     * @return the slugified string
     */
    public static String toSlug(String input) {
        if (input == null || input.isEmpty()) {
            return EMPTY_STRING;
        }

        // Convert to lowercase
        String slug = input.toLowerCase();

        // Replace non-alphanumeric characters (except spaces and hyphens) with empty string
        slug = slug.replaceAll(REGEX_NON_ALPHANUMERIC, EMPTY_STRING);

        // Replace spaces and multiple spaces with a single hyphen
        slug = slug.replaceAll(REGEX_MULTIPLE_SPACES, HYPHEN);

        // Collapse multiple hyphens into a single hyphen
        slug = slug.replaceAll(REGEX_MULTIPLE_HYPHENS, HYPHEN);

        // Trim leading and trailing hyphens
        slug = slug.trim();
        if (slug.startsWith(HYPHEN)) {
            slug = slug.substring(1);
        }
        if (slug.endsWith(HYPHEN)) {
            slug = slug.substring(0, slug.length() - 1);
        }

        return slug;
    }
}
