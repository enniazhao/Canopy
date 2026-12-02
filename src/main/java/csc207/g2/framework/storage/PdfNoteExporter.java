package csc207.g2.framework.storage;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Run;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import java.util.List;

/** Writes one notepad page, with its formatting, alignment and line spacing, to a PDF file. */
public class PdfNoteExporter {

    private static final int DEFAULT_SIZE = 14;

    private static final float LINE_HEIGHT = 1.2f;

    public void export(Note note, Path file) {
        Document document = new Document();
        try (OutputStream out = Files.newOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph paragraph = newParagraph(0f, "LEFT");
            boolean startOfParagraph = true;
            if (note.runs != null && !note.runs.isEmpty()) {
                for (Run run : note.runs) {
                    if (run.table != null) {
                        if (!paragraph.isEmpty()) {
                            document.add(paragraph);
                        }
                        PdfPTable table = tableOf(run.table);
                        if (table != null) {
                            document.add(table);
                        }
                        paragraph = newParagraph(run.lineSpacing, run.align);
                        startOfParagraph = true;
                        continue;
                    }
                    if (run.text == null || run.text.isEmpty()) {
                        continue;
                    }
                    String[] lines = run.text.split("\n", -1);
                    for (int i = 0; i < lines.length; i++) {
                        if (i > 0) {
                            document.add(paragraph);
                            paragraph = newParagraph(run.lineSpacing, run.align);
                            startOfParagraph = true;
                        }
                        if (startOfParagraph) {
                            paragraph.setAlignment(alignmentOf(run.align));
                            paragraph.setLeading(0f, LINE_HEIGHT + run.lineSpacing);
                            startOfParagraph = false;
                        }
                        if (!lines[i].isEmpty()) {
                            paragraph.add(chunkOf(lines[i], run));
                        }
                    }
                }
            } else {
                paragraph.add(new Chunk(note.body == null ? "" : note.body,
                        FontFactory.getFont(FontFactory.HELVETICA, DEFAULT_SIZE)));
            }
            document.add(paragraph);
            document.close();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not build the PDF: " + e.getMessage(), e);
        }
    }

    private static Paragraph newParagraph(float spacing, String align) {
        Paragraph p = new Paragraph();
        p.setLeading(0f, LINE_HEIGHT + spacing);
        p.setAlignment(alignmentOf(align));
        return p;
    }

    private static Chunk chunkOf(String text, Run run) {
        Chunk chunk = new Chunk(text, fontOf(run));
        Color highlight = highlightOf(run.highlight);
        if (highlight != null) {
            chunk.setBackground(highlight);
        }
        return chunk;
    }

    private static Font fontOf(Run run) {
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

    /** Rows of cell text become a full-width PDF table; short rows are padded with empty cells. */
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
                table.addCell(new Phrase(text, font));
            }
        }
        return table;
    }
}