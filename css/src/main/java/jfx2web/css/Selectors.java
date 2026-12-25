package jfx2web.css;

import java.util.*;

/** JavaFX selectors as web selectors: what differs is the pseudo-classes. */
final class Selectors {
    private Selectors() {}

    static List<String> split(String selectors) {
        var all = new ArrayList<String>();
        var depth = 0;
        var from = 0;
        for (var i = 0; i < selectors.length(); i++) {
            var c = selectors.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') depth--;
            else if (c == ',' && depth == 0) { all.add(selectors.substring(from, i).trim()); from = i + 1; }
        }
        all.add(selectors.substring(from).trim());
        return all;
    }

    /** Without the pseudo-classes: what the element is before any state. */
    static String stateless(String s) {
        var b = new StringBuilder();
        var state = false;
        for (var i = 0; i < s.length(); i++) {
            var c = s.charAt(i);
            if (c == ':') state = true;
            else if (!Character.isLetter(c) && c != '-') state = false;
            if (!state) b.append(c);
        }
        return b.toString();
    }

    static String web(String s) {
        s = regions(s);
        var b = new StringBuilder();
        for (var i = 0; i < s.length(); ) {
            var c = s.charAt(i);
            if (c != ':') { b.append(c); i++; continue; }
            var end = i + 1;
            while (end < s.length() && (Character.isLetter(s.charAt(end)) || s.charAt(end) == '-')) end++;
            b.append(pseudo(s.substring(i + 1, end)));
            i = end;
        }
        return b.toString();
    }

    /** What a rule for JavaFX's scroll bars says to the browser's own bars; null when it is about something else. */
    static String scrollBars(String selector) {
        var b = new StringBuilder();
        for (var s : split(selector)) {
            var at = s.indexOf(".scroll-bar");
            if (at < 0) continue;
            var rest = s.substring(at + 11).replace(" ", "");
            var part = "";
            for (var each : new String[] {"thumb", "track", "increment-button", "decrement-button"}) {
                var named = rest.indexOf(">." + each);
                if (named < 0) continue;
                part = each.endsWith("button") ? "-button" : "-" + each;
                rest = rest.substring(0, named) + rest.substring(named + each.length() + 2) + (each.endsWith("button") ? ":" + each.substring(0, 9) : "");
            }
            if (rest.contains(".") || rest.contains(">")) continue;
            var around = web(s.substring(0, at)).strip();
            if (around.endsWith(">")) around = around.substring(0, around.length() - 1).strip();
            if (around.endsWith("> .virtual-flow")) around = ":is(" + around + ", " + around.substring(0, around.length() - 15).strip() + ")";
            b.append(b.isEmpty() ? "" : ", ").append(around).append("::-webkit-scrollbar").append(part).append(rest.replace(":pressed", ":active").replace(":focused", ":active"));
        }
        return b.isEmpty() ? null : b.toString();
    }

    private static final String SHEET = "> .virtual-flow > .clipped-container > .sheet >";

    /** Regions of JavaFX's skins that the web's elements do not have, or have under another name. */
    private static String regions(String s) {
        // the web's text area is one element: what JavaFX gives the region with the text belongs to it
        s = s.replace(".text-area .content", "textarea.text-area").replace(".text-area:focused .content", "textarea.text-area:focused")
            .replace(".menu-item > .label", ".menu-item > .text").replace(".menu-item > .graphic-container", ".menu-item > .graphic");
        // a tree table's arrow stands in the first cell on the web, not beside it
        if (s.contains(".tree-table-row-cell")) s = s.replace(".tree-table-row-cell > .tree-disclosure-node", ".tree-table-row-cell > .tree-table-cell > .tree-disclosure-node")
            .replace(".tree-table-row-cell:expanded > .tree-disclosure-node", ".tree-table-row-cell:expanded > .tree-table-cell > .tree-disclosure-node");
        // the cells of a view: the regions left out count as further classes of the cell, so that the rule keeps its weight
        for (var at = s.indexOf(SHEET); at >= 0; at = s.indexOf(SHEET, at)) {
            var from = at + SHEET.length();
            while (from < s.length() && s.charAt(from) == ' ') from++;
            var to = from + 1;
            while (to < s.length() && (Character.isLetterOrDigit(s.charAt(to)) || s.charAt(to) == '-')) to++;
            var cell = s.substring(from, to);
            s = s.substring(0, at) + (cell.startsWith(".") ? cell + cell + cell : "") + s.substring(from);
        }
        return s;
    }

    /** The browser knows hover, focus and the pressed mouse; every other JavaFX state is a word in the element's data-fx. */
    private static String pseudo(String state) {
        return switch (state) {
            case "hover" -> ":hover";
            case "focused" -> ":focus-within";
            case "armed", "pressed" -> ":active";
            default -> "[data-fx~=\"" + state + "\"]";
        };
    }
}
