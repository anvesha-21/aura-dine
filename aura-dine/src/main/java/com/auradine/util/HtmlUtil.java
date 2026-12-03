package com.auradine.util;

/** Output helpers used by JSPs. escape() prevents XSS. */
public final class HtmlUtil {

    private HtmlUtil() { }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String money(double amount) {
        return String.format("\u20B9%.0f", amount);
    }
}
