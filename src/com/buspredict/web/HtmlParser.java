package com.buspredict.web;

import java.util.*;

/**
 * Reads an HTML file and turns it into a tree of nodes (text and elements),
 * so that TemplateEngine can change parts of it and print it again.
 */
public class HtmlParser {

    // ---------- the node classes ----------
    public static abstract class Node {
    }

    public static class TextNode extends Node {
        public final String text;

        public TextNode(String text) {
            this.text = text;
        }
    }

    public static class Attr {
        public String name;
        public String value;   // null for attributes without a value, like "required"
        public char quote;

        public Attr(String name, String value, char quote) {
            this.name = name;
            this.value = value;
            this.quote = quote;
        }
    }

    public static class ElementNode extends Node {
        public final String name;
        public final List<Attr> attrs = new ArrayList<Attr>();
        public final List<Node> children = new ArrayList<Node>();
        public boolean selfClosed;

        public ElementNode(String name) {
            this.name = name;
        }

        public Attr getAttr(String attrName) {
            for (Attr a : attrs) {
                if (a.name.equals(attrName)) return a;
            }
            return null;
        }

        public String attrValue(String attrName) {
            Attr a = getAttr(attrName);
            return a == null ? null : a.value;
        }
    }

    private static final Set<String> VOID_TAGS = new HashSet<String>(Arrays.asList(
            "area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "param", "source", "track", "wbr"));

    public static boolean isVoid(String tagName) {
        return VOID_TAGS.contains(tagName.toLowerCase());
    }

    // ---------- the parser ----------
    private final String html;
    private int pos = 0;

    private HtmlParser(String html) {
        this.html = html;
    }

    public static ElementNode parse(String html) {
        return new HtmlParser(html).parseAll();
    }

    private ElementNode parseAll() {
        ElementNode root = new ElementNode("#root");
        Deque<ElementNode> stack = new ArrayDeque<ElementNode>();
        stack.push(root);

        while (pos < html.length()) {
            if (html.startsWith("<!--", pos)) {
                int end = html.indexOf("-->", pos);
                end = (end < 0) ? html.length() : end + 3;
                stack.peek().children.add(new TextNode(html.substring(pos, end)));
                pos = end;
            } else if (html.startsWith("<!", pos) || html.startsWith("<?", pos)) {
                int end = html.indexOf('>', pos);
                end = (end < 0) ? html.length() : end + 1;
                stack.peek().children.add(new TextNode(html.substring(pos, end)));
                pos = end;
            } else if (html.startsWith("</", pos)) {
                int end = html.indexOf('>', pos);
                end = (end < 0) ? html.length() : end;
                String tag = html.substring(pos + 2, end).trim().toLowerCase();
                pos = end + 1;
                closeTag(stack, tag);
            } else if (html.charAt(pos) == '<' && pos + 1 < html.length() && Character.isLetter(html.charAt(pos + 1))) {
                parseStartTag(stack);
            } else {
                int next = html.indexOf('<', pos + 1);
                if (next < 0) next = html.length();
                stack.peek().children.add(new TextNode(html.substring(pos, next)));
                pos = next;
            }
        }
        return root;
    }

    private void closeTag(Deque<ElementNode> stack, String tag) {
        // find the matching open element; ignore stray closing tags
        boolean found = false;
        for (ElementNode e : stack) {
            if (e.name.toLowerCase().equals(tag)) {
                found = true;
                break;
            }
        }
        if (!found) return;
        while (stack.size() > 1) {
            ElementNode top = stack.pop();
            if (top.name.toLowerCase().equals(tag)) break;
        }
    }

    private void parseStartTag(Deque<ElementNode> stack) {
        pos++; // skip '<'
        int nameStart = pos;
        while (pos < html.length() && !Character.isWhitespace(html.charAt(pos))
                && html.charAt(pos) != '>' && html.charAt(pos) != '/') {
            pos++;
        }
        ElementNode element = new ElementNode(html.substring(nameStart, pos));

        // read the attributes
        while (pos < html.length()) {
            skipWhitespace();
            if (pos >= html.length()) break;
            char c = html.charAt(pos);
            if (c == '>') {
                pos++;
                break;
            }
            if (c == '/' && pos + 1 < html.length() && html.charAt(pos + 1) == '>') {
                element.selfClosed = true;
                pos += 2;
                break;
            }
            if (c == '/') {
                pos++;
                continue;
            }
            element.attrs.add(parseAttribute());
        }

        stack.peek().children.add(element);
        String lower = element.name.toLowerCase();

        if (element.selfClosed || isVoid(lower)) return;

        if (lower.equals("script") || lower.equals("style")) {
            // the content of script/style is plain text up to the closing tag
            int end = html.toLowerCase().indexOf("</" + lower, pos);
            if (end < 0) end = html.length();
            if (end > pos) element.children.add(new TextNode(html.substring(pos, end)));
            pos = end;
            int close = html.indexOf('>', pos);
            pos = (close < 0) ? html.length() : close + 1;
            return;
        }
        stack.push(element);
    }

    private Attr parseAttribute() {
        int start = pos;
        while (pos < html.length() && !Character.isWhitespace(html.charAt(pos))
                && html.charAt(pos) != '=' && html.charAt(pos) != '>'
                && !(html.charAt(pos) == '/' && pos + 1 < html.length() && html.charAt(pos + 1) == '>')) {
            pos++;
        }
        String name = html.substring(start, pos);
        skipWhitespace();
        if (pos < html.length() && html.charAt(pos) == '=') {
            pos++;
            skipWhitespace();
            char q = html.charAt(pos);
            if (q == '"' || q == '\'') {
                int end = html.indexOf(q, pos + 1);
                String value = html.substring(pos + 1, end);
                pos = end + 1;
                return new Attr(name, value, q);
            }
            int valueStart = pos;
            while (pos < html.length() && !Character.isWhitespace(html.charAt(pos)) && html.charAt(pos) != '>') pos++;
            return new Attr(name, html.substring(valueStart, pos), '"');
        }
        return new Attr(name, null, '"');
    }

    private void skipWhitespace() {
        while (pos < html.length() && Character.isWhitespace(html.charAt(pos))) pos++;
    }
}
