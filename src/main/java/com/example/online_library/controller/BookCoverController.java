package com.example.online_library.controller;

import com.example.online_library.model.Book;
import com.example.online_library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookCoverController {

    private final BookRepository bookRepository;

    private record Palette(String bg, String accent, String text, String sub) {}

    private static final List<Palette> PALETTES = List.of(
            new Palette("#16332a", "#c8a96e", "#fff5dc", "#e5cfa0"),
            new Palette("#7c231d", "#f3c6be", "#fff7ec", "#f5efe6"),
            new Palette("#22382e", "#9ec4b0", "#ffffff", "#d5e7dd"),
            new Palette("#2b2d42", "#edf2f4", "#ffffff", "#b8c1ec"),
            new Palette("#4a2c18", "#ddb892", "#fff8f0", "#e6ccb2"),
            new Palette("#1d3557", "#a8dadc", "#f1faee", "#caf0f8"),
            new Palette("#3d2c2e", "#e0afa0", "#f4f3ee", "#bcb8b1"),
            new Palette("#283618", "#dda15e", "#fefae0", "#faedcd")
    );

    @GetMapping(value = "/covers/{id}.svg", produces = "image/svg+xml;charset=UTF-8")
    public ResponseEntity<String> getCover(@PathVariable Long id) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }

        int idx = (int) Math.floorMod(id * 7L + Math.abs((long) book.getTitle().hashCode()), PALETTES.size());
        Palette p = PALETTES.get(idx);

        List<String> titleLines = wrapLines(book.getTitle(), 16, 3);
        String authorLine = escapeXml(truncate(book.getAuthor(), 34));
        String categoryLine = escapeXml(truncate(book.getCategory() == null ? "BOOK" : book.getCategory().toUpperCase(), 18));

        StringBuilder titleSvg = new StringBuilder();
        int startY = 215;
        for (int i = 0; i < titleLines.size(); i++) {
            int y = startY + i * 44;
            titleSvg.append("<text x=\"200\" y=\"").append(y)
                    .append("\" text-anchor=\"middle\" fill=\"").append(p.text())
                    .append("\" font-family=\"Georgia, serif\" font-size=\"32\" font-weight=\"bold\">")
                    .append(escapeXml(titleLines.get(i)))
                    .append("</text>\n");
        }

        String shapeSvg = switch ((int) (id % 3)) {
            case 0 -> "<rect x=\"24\" y=\"24\" width=\"352\" height=\"512\" rx=\"10\" fill=\"none\" stroke=\"" + p.accent() + "\" stroke-width=\"2\"/>";
            case 1 -> "<circle cx=\"200\" cy=\"125\" r=\"42\" fill=\"" + p.accent() + "\" opacity=\"0.22\"/>";
            default -> "<polygon points=\"200,72 245,130 200,188 155,130\" fill=\"none\" stroke=\"" + p.accent() + "\" stroke-width=\"2\" opacity=\"0.65\"/>";
        };

        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="400" height="560" viewBox="0 0 400 560">
                  <rect width="400" height="560" rx="16" fill="%s"/>
                  %s
                  <text x="200" y="92" text-anchor="middle" fill="%s" font-family="sans-serif" font-size="13" letter-spacing="3">%s</text>
                  %s
                  <line x1="95" y1="365" x2="305" y2="365" stroke="%s" stroke-width="2" opacity="0.7"/>
                  <text x="200" y="405" text-anchor="middle" fill="%s" font-family="sans-serif" font-size="17">%s</text>
                  <text x="200" y="505" text-anchor="middle" fill="%s" font-family="sans-serif" font-size="12" letter-spacing="3" opacity="0.8">BOOKSPACE</text>
                </svg>
                """.formatted(p.bg(), shapeSvg, p.sub(), categoryLine, titleSvg.toString(), p.accent(), p.sub(), authorLine, p.accent());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/svg+xml;charset=UTF-8"))
                .body(svg);
    }

    private List<String> wrapLines(String text, int maxChars, int maxLines) {
        String[] words = (text == null ? "Untitled" : text.trim()).split("\\s+");
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String w : words) {
            if (current.length() == 0) {
                current.append(w);
            } else if (current.length() + 1 + w.length() <= maxChars) {
                current.append(' ').append(w);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(w);
                if (lines.size() == maxLines) {
                    break;
                }
            }
        }
        if (lines.size() < maxLines && current.length() > 0) {
            lines.add(current.toString());
        }
        if (lines.size() == maxLines && words.length > 0) {
            String last = lines.get(maxLines - 1);
            if (last.length() > maxChars - 1) {
                lines.set(maxLines - 1, last.substring(0, Math.max(1, maxChars - 1)) + "…");
            }
        }
        return lines;
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}