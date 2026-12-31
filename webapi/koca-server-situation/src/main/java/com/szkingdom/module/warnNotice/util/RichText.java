package com.szkingdom.module.warnNotice.util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通报正文的富文本过滤。只输出白名单里的标签、属性和样式，其余标签丢弃、文字保留，
 * 尖括号一律转义，标签补齐闭合，所以页面直接展示也不会执行脚本或打乱布局。
 */
public final class RichText {

    private RichText() {
    }

    private static final Set<String> TAGS = Set.of("p", "div", "span", "br", "hr", "strong", "b", "em", "i", "u", "s", "del", "sub", "sup",
        "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li", "blockquote", "pre", "a", "img",
        "table", "thead", "tbody", "tfoot", "tr", "td", "th", "caption", "colgroup", "col");
    private static final Set<String> VOID = Set.of("br", "hr", "img", "col");
    /** 连内容一起丢弃的标签。 */
    private static final Pattern DROP = Pattern.compile(
        "(?is)<!--.*?(-->|$)|<(script|style|iframe|object|embed|svg|math|template|noscript|textarea|title|xmp)\\b.*?(</\\2\\s*>|$)");
    private static final Pattern TAG = Pattern.compile("(?s)<(/?)([a-zA-Z][a-zA-Z0-9]*)((?:\"[^\"]*+\"|'[^']*+'|[^'\">]++)*+)>");
    private static final Pattern ATTR = Pattern.compile("(?s)([a-zA-Z][a-zA-Z-]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'>]+))");
    private static final Map<String, Pattern> STYLES = Map.ofEntries(
        Map.entry("color", colour()), Map.entry("background-color", colour()), Map.entry("background", colour()),
        Map.entry("font-family", Pattern.compile("[\\w\\u4e00-\\u9fa5 ,'\\-]{1,200}")),
        Map.entry("font-size", Pattern.compile("\\d{1,3}(\\.\\d+)?(px|pt|em|rem|%)|(x-|xx-)?(small|large)|medium")),
        Map.entry("font-weight", Pattern.compile("bold|normal|bolder|lighter|[1-9]00")),
        Map.entry("font-style", Pattern.compile("italic|normal|oblique")),
        Map.entry("text-decoration", Pattern.compile("(underline|line-through|none)( (underline|line-through))?")),
        Map.entry("text-align", Pattern.compile("left|right|center|justify")),
        Map.entry("text-indent", length()), Map.entry("line-height", Pattern.compile("normal|\\d{1,3}(\\.\\d+)?(px|pt|em|%)?")),
        Map.entry("margin-left", length()), Map.entry("padding-left", length()),
        Map.entry("width", length()), Map.entry("height", length()),
        Map.entry("border-collapse", Pattern.compile("collapse|separate")),
        Map.entry("vertical-align", Pattern.compile("top|middle|bottom|baseline|sub|super")),
        Map.entry("list-style-type", Pattern.compile("[a-z-]{1,30}")));
    private static final Pattern SAFE_LINK = Pattern.compile("(?i)(https?://|mailto:)[^\\s\"'<>]+");
    private static final Pattern SAFE_IMAGE = Pattern.compile("(?i)data:image/(png|jpe?g|gif|webp);base64,[a-z0-9+/=\\s]+");

    private static Pattern colour() {
        return Pattern.compile("(?i)#[0-9a-f]{3,8}|rgba?\\([\\d\\s,.%]{1,40}\\)|[a-z]{3,20}");
    }

    private static Pattern length() {
        return Pattern.compile("-?\\d{1,4}(\\.\\d+)?(px|pt|em|rem|%)?");
    }

    public static String clean(String html) {
        if (html == null || html.isBlank()) return null;
        String source = html.replace("\u0000", ""), previous;
        do {
            previous = source;
            source = DROP.matcher(source).replaceAll("");
        } while (!source.equals(previous));
        StringBuilder out = new StringBuilder(source.length());
        Deque<String> open = new ArrayDeque<>();
        Matcher m = TAG.matcher(source);
        int at = 0;
        while (m.find()) {
            text(out, source.substring(at, m.start()));
            at = m.end();
            String tag = m.group(2).toLowerCase(Locale.ROOT);
            if (!TAGS.contains(tag)) continue;
            if (m.group(1).isEmpty()) {
                out.append('<').append(tag);
                attributes(out, tag, m.group(3));
                out.append('>');
                if (!VOID.contains(tag)) open.push(tag);
            } else if (open.contains(tag)) {
                String top;
                do {
                    top = open.pop();
                    out.append("</").append(top).append('>');
                } while (!top.equals(tag));
            }
        }
        text(out, source.substring(at));
        while (!open.isEmpty()) out.append("</").append(open.pop()).append('>');
        return out.toString();
    }

    /** 是否没有可见内容（只有空标签、空格）。 */
    public static boolean isBlank(String html) {
        return html == null || !html.contains("<img") && plain(html).isBlank();
    }

    /** 去掉标签得到纯文本，用于导出和识别机构名称。 */
    public static String plain(String html) {
        if (html == null) return "";
        return html.replaceAll("(?i)<br>|</(p|div|li|tr|h[1-6]|blockquote|pre)>", "\n").replaceAll("(?s)<[^>]*>", "")
            .replace("&nbsp;", " ").replace("\u00a0", " ").replace("&lt;", "<").replace("&gt;", ">")
            .replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&").replaceAll("\\n{3,}", "\n\n").trim();
    }

    /** 纯文本转成富文本，每行一段。 */
    public static String fromPlain(String text) {
        StringBuilder out = new StringBuilder();
        for (String line : text.replace("\u0000", "").split("\\r?\\n")) {
            out.append("<p>").append(line.isBlank() ? "<br>" : line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")).append("</p>");
        }
        return out.toString();
    }

    private static void text(StringBuilder out, String s) {
        out.append(s.replace("<", "&lt;").replace(">", "&gt;"));
    }

    private static void attributes(StringBuilder out, String tag, String raw) {
        Matcher m = ATTR.matcher(raw);
        while (m.find()) {
            String name = m.group(1).toLowerCase(Locale.ROOT);
            String value = m.group(2) != null ? m.group(2) : m.group(3) != null ? m.group(3) : m.group(4);
            String safe = null;
            if ("style".equals(name)) safe = style(value);
            else if ("href".equals(name) && "a".equals(tag) && SAFE_LINK.matcher(value.trim()).matches()) safe = value.trim();
            else if ("src".equals(name) && "img".equals(tag) && SAFE_IMAGE.matcher(value.trim()).matches()) safe = value.trim();
            else if (("colspan".equals(name) || "rowspan".equals(name) || "width".equals(name) || "height".equals(name) || "border".equals(name))
                && value.matches("\\d{1,4}%?")) safe = value;
            else if ("align".equals(name) && value.matches("(?i)left|right|center|justify")) safe = value;
            else if ("alt".equals(name) && "img".equals(tag)) safe = value;
            if (safe == null || safe.isEmpty()) continue;
            out.append(' ').append(name).append("=\"").append(safe.replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;")).append('"');
        }
        if ("a".equals(tag)) out.append(" target=\"_blank\" rel=\"noopener noreferrer\"");
    }

    private static String style(String raw) {
        StringJoiner out = new StringJoiner("; ");
        for (String item : raw.replace("&quot;", "'").split(";")) {
            int colon = item.indexOf(':');
            if (colon < 1) continue;
            String name = item.substring(0, colon).trim().toLowerCase(Locale.ROOT), value = item.substring(colon + 1).trim();
            Pattern rule = STYLES.get(name);
            if (rule != null && rule.matcher(value).matches()) out.add(name + ": " + value);
        }
        return out.toString();
    }
}
