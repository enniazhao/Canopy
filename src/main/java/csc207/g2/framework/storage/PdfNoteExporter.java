package csc207.g2.framework.storage;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import csc207.g2.entities.Note;
import csc207.g2.entities.NotepadRun;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Writes one notepad page, with its formatting, alignment, spacing and tables, to a PDF file. */
public class PdfNoteExporter {

    private static final int DEFAULT_SIZE = 14;
    private static final float MARGIN = 36f;
    /** A line of text is about 1.2 times its font size tall; line spacing adds a fraction of that on top. */
    private static final float LINE_HEIGHT = 1.2f;

    public void export(Note note, Path file) {
        Document document = new Document(PageSize.A4, MARGIN, MARGIN, MARGIN, MARGIN);
        try (OutputStream out = Files.newOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();
            if (note.runs != null && !note.runs.isEmpty()) {
                writeRuns(document, note.runs);
            } else {
                String body = note.body == null || note.body.isEmpty() ? " " : note.body;
                Paragraph plain = new Paragraph(
                        new Chunk(body, FontFactory.getFont(FontFactory.HELVETICA, DEFAULT_SIZE)));
                plain.setLeading(DEFAULT_SIZE * LINE_HEIGHT);
                document.add(plain);
            }
            document.close();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not build the PDF: " + e.getMessage(), e);
        }
    }

    private static void writeRuns(Document document, List<NotepadRun> runs) throws DocumentException {
        Builder builder = new Builder(document);
        for (NotepadRun run : runs) {
            if (run.table != null) {
                builder.finish();
                PdfPTable table = tableOf(run.table);
                if (table != null) {
                    document.add(table);
                }
                continue;
            }
            String[] lines = (run.text == null ? "" : run.text).replace("\t", "    ").split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                if (i > 0) {
                    builder.newline(run);
                }
                if (!lines[i].isEmpty()) {
                    builder.add(run, lines[i]);
                }
            }
        }
        builder.finish();
    }

    /** Collects the text of one paragraph, so its line height can follow its largest font. */
    private static final class Builder {
        private final Document document;
        private Paragraph paragraph;
        private float largest = DEFAULT_SIZE;
        private float spacing;
        private float previousSpacing;

        Builder(Document document) {
            this.document = document;
        }

        void add(NotepadRun run, String text) {
            if (paragraph == null) {
                // The first text of a paragraph decides its alignment and spacing.
                paragraph = new Paragraph();
                paragraph.setAlignment(alignmentOf(run.align));
                spacing = run.lineSpacing;
                largest = DEFAULT_SIZE;
            }
            paragraph.add(chunkOf(text, run));
            largest = Math.max(largest, run.size > 0 ? run.size : DEFAULT_SIZE);
        }

        /** A line break: ends the paragraph being built, or writes a blank line if nothing was typed on it. */
        void newline(NotepadRun run) throws DocumentException {
            if (paragraph == null) {
                Paragraph blank = new Paragraph(
                        new Chunk(" ", FontFactory.getFont(FontFactory.HELVETICA, DEFAULT_SIZE)));
                blank.setLeading(DEFAULT_SIZE * LINE_HEIGHT * (1f + run.lineSpacing));
                document.add(blank);
                previousSpacing = run.lineSpacing;
            } else {
                finish();
            }
        }

        void finish() throws DocumentException {
            if (paragraph != null) {
                // Inside the paragraph, lines are spaced by its own setting. The gap above its first line follows the
                // paragraph before it, as in the editor, so a double-spaced paragraph after a 1.15 one starts 1.15
                // down.
                float leading = largest * LINE_HEIGHT * (1f + spacing);
                float firstLine = largest * LINE_HEIGHT * (1f + previousSpacing);
                paragraph.setLeading(leading);
                paragraph.setSpacingBefore(firstLine - leading);
                document.add(paragraph);
                previousSpacing = spacing;
                paragraph = null;
            }
        }
    }

    private static Chunk chunkOf(String text, NotepadRun run) {
        Chunk chunk = new Chunk(text, fontOf(run));
        Color highlight = highlightOf(run.highlight);
        if (highlight != null) {
            chunk.setBackground(highlight);
        }
        return chunk;
    }

    private static Font fontOf(NotepadRun run) {
        int style = Font.NORMAL;
        if (run.bold) {
            style |= Font.BOLD;
        }
        if (run.italic) {
            style |= Font.ITALIC;
        }
        if (run.underline) {
            style |= Font.UNDERLINE;
        }
        return FontFactory.getFont(pdfFamily(run.family), run.size > 0 ? run.size : DEFAULT_SIZE, style);
    }

    /** Rows of cell text become a full-width PDF table; short rows are padded and empty cells keep their height. */
    private static PdfPTable tableOf(List<List<String>> rows) {
        int columns = rows.stream().mapToInt(List::size).max().orElse(0);
        if (columns == 0) {
            return null;
        }
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        table.setSpacingBefore(6f);
        table.setSpacingAfter(6f);
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 12);
        for (List<String> row : rows) {
            for (int c = 0; c < columns; c++) {
                String text = c < row.size() && row.get(c) != null ? row.get(c) : "";
                PdfPCell cell = new PdfPCell(new Phrase(text, font));
                cell.setMinimumHeight(26f);
                cell.setPadding(4f);
                table.addCell(cell);
            }
        }
        return table;
    }

    /** The PDF only has Helvetica, Times and Courier built in, so other families fall back to Helvetica. */
    static String pdfFamily(String family) {
        String name = family == null ? "" : family.toLowerCase(Locale.ROOT);
        if (name.contains("mono") || name.contains("courier")) {
            return FontFactory.COURIER;
        }
        if (name.contains("times") || (name.contains("serif") && !name.contains("sans"))) {
            return FontFactory.TIMES_ROMAN;
        }
        return FontFactory.HELVETICA;
    }

    static int alignmentOf(String align) {
        if ("CENTER".equals(align)) {
            return Element.ALIGN_CENTER;
        }
        if ("RIGHT".equals(align)) {
            return Element.ALIGN_RIGHT;
        }
        return Element.ALIGN_LEFT;
    }

    static Color highlightOf(String highlight) {
        if ("YELLOW".equals(highlight)) {
            return new Color(255, 245, 120);
        }
        if ("GREEN".equals(highlight)) {
            return new Color(170, 235, 170);
        }
        if ("PINK".equals(highlight)) {
            return new Color(255, 190, 215);
        }
        return null;
    }
}