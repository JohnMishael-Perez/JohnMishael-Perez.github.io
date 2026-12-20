package com.portfolio.grcportfolio.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Turns plain, owner-entered body text into safe HTML for the public site.
 * Line breaks are preserved ({@code <br>}), lines starting with "- ", "* " or
 * a bullet become a bullet list, and lines like "1. " or "1) " become a
 * numbered list. Everything is HTML-escaped first — raw HTML in editor text
 * is never trusted or rendered. Single-line text renders exactly like
 * Thymeleaf's th:text (escaped).
 */
@Component
public class TextFormatter {

    private static final Pattern BULLET = Pattern.compile("^[-*\u2022]\\s+(.+)$");
    private static final Pattern NUMBERED = Pattern.compile("^\\d+[.)]\\s+(.+)$");

    private enum Block { PARA, UL, OL }

    public String html(String text) {
        if (text == null || text.isBlank()) return "";
        String[] lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        List<String> parts = new ArrayList<>();
        List<Block> kinds = new ArrayList<>();
        StringBuilder para = new StringBuilder();
        List<String> listItems = null;
        Block listKind = null;
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty()) {
                flushPara(para, parts, kinds);
                flushList(listItems, listKind, parts, kinds);
                listItems = null;
                listKind = null;
                continue;
            }
            String item = match(BULLET, line);
            Block kind = Block.UL;
            if (item == null) {
                item = match(NUMBERED, line);
                kind = Block.OL;
            }
            if (item != null) {
                flushPara(para, parts, kinds);
                if (listItems == null || listKind != kind) {
                    flushList(listItems, listKind, parts, kinds);
                    listItems = new ArrayList<>();
                    listKind = kind;
                }
                listItems.add(item);
                continue;
            }
            flushList(listItems, listKind, parts, kinds);
            listItems = null;
            listKind = null;
            if (para.length() > 0) para.append("<br>");
            para.append(escape(raw.stripTrailing()));
        }
        flushPara(para, parts, kinds);
        flushList(listItems, listKind, parts, kinds);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                boolean bothPara = kinds.get(i - 1) == Block.PARA && kinds.get(i) == Block.PARA;
                out.append(bothPara ? "<br><br>" : "<br>");
            }
            out.append(parts.get(i));
        }
        return out.toString();
    }

    private void flushPara(StringBuilder para, List<String> parts, List<Block> kinds) {
        if (para.length() > 0) {
            parts.add(para.toString());
            kinds.add(Block.PARA);
            para.setLength(0);
        }
    }

    private void flushList(List<String> items, Block kind, List<String> parts, List<Block> kinds) {
        if (items == null || items.isEmpty()) return;
        boolean bullet = kind == Block.UL;
        String tag = bullet ? "ul" : "ol";
        String cls = bullet ? "list-disc pl-5 flex flex-col gap-1" : "list-decimal pl-5 flex flex-col gap-1";
        StringBuilder sb = new StringBuilder();
        sb.append('<').append(tag).append(" class=\"").append(cls).append("\">");
        for (String it : items) {
            sb.append("<li>").append(escape(it)).append("</li>");
        }
        sb.append("</").append(tag).append('>');
        parts.add(sb.toString());
        kinds.add(kind);
    }

    private String match(Pattern p, String line) {
        Matcher m = p.matcher(line);
        return m.matches() ? m.group(1).strip() : null;
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
