package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.service.TextFormatter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextFormatterTest {

    private final TextFormatter formatter = new TextFormatter();

    @Test
    void nullAndBlankBecomeEmpty() {
        assertThat(formatter.html(null)).isEmpty();
        assertThat(formatter.html("   \n\t ")).isEmpty();
    }

    @Test
    void singleLineIsEscapedLikePlainText() {
        assertThat(formatter.html("Risk & \"Compliance\" <b>"))
                .isEqualTo("Risk &amp; &quot;Compliance&quot; &lt;b&gt;");
    }

    @Test
    void newlinesBecomeLineBreaks() {
        assertThat(formatter.html("line one\nline two")).isEqualTo("line one<br>line two");
        assertThat(formatter.html("a\r\nb")).isEqualTo("a<br>b");
    }

    @Test
    void blankLineAddsSpacing() {
        assertThat(formatter.html("a\n\nb")).isEqualTo("a<br><br>b");
    }

    @Test
    void bulletLinesBecomeUnorderedList() {
        assertThat(formatter.html("- Networking Fundamentals\n- Self-studied CompTIA Security+ topics"))
                .isEqualTo("<ul class=\"list-disc pl-5 flex flex-col gap-1\">"
                        + "<li>Networking Fundamentals</li>"
                        + "<li>Self-studied CompTIA Security+ topics</li></ul>");
        assertThat(formatter.html("* one\n* two")).contains("<ul class=\"list-disc pl-5 flex flex-col gap-1\">");
    }

    @Test
    void numberedLinesBecomeOrderedList() {
        assertThat(formatter.html("1. First\n2) Second"))
                .isEqualTo("<ol class=\"list-decimal pl-5 flex flex-col gap-1\">"
                        + "<li>First</li><li>Second</li></ol>");
    }

    @Test
    void mixedTextAndLists() {
        assertThat(formatter.html("Intro\n- one\n- two\nOutro"))
                .isEqualTo("Intro<br>"
                        + "<ul class=\"list-disc pl-5 flex flex-col gap-1\"><li>one</li><li>two</li></ul>"
                        + "<br>Outro");
    }

    @Test
    void listItemsAreEscaped() {
        assertThat(formatter.html("- <script>alert(1)</script>"))
                .contains("&lt;script&gt;alert(1)&lt;/script&gt;")
                .doesNotContain("<script>");
    }
}
