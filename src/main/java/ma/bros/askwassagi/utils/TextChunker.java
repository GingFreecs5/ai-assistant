package ma.bros.askwassagi.utils;

import java.util.ArrayList;
import java.util.List;

public final class TextChunker {

    private TextChunker() {
    }

    public static List<String> splitByLength(String text, int maxLen) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        String[] paragraphs = text.split("\n\n"); // keep some semantic structure
        StringBuilder current = new StringBuilder();

        for (String para : paragraphs) {
            String p = para.trim();
            if (p.isEmpty()) continue;

            if (current.length() + p.length() + 2 <= maxLen) {
                if (!current.isEmpty()) {
                    current.append("\n\n");
                }
                current.append(p);
            } else {
                if (!current.isEmpty()) {
                    chunks.add(current.toString());
                }
                if (p.length() > maxLen) {
                    // hard split long paragraph
                    int start = 0;
                    while (start < p.length()) {
                        int end = Math.min(start + maxLen, p.length());
                        chunks.add(p.substring(start, end));
                        start = end;
                    }
                    current.setLength(0);
                } else {
                    current.setLength(0);
                    current.append(p);
                }
            }
        }

        if (!current.isEmpty()) {
            chunks.add(current.toString());
        }

        return chunks;
    }
}