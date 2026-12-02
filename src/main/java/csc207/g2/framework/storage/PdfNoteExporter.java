package csc207.g2.framework.storage;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Run;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Writes one notepad page, with its bold, italic, underline and sizes, to a PDF file. */
public class PdfNoteExporter {

    public void export(Note note, Path file) {
        Document document = new Document();
        try (OutputStream out = Files.newOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph body = new Paragraph();
            if (note.runs != null && !note.runs.isEmpty()) {
                for (Run run : note.runs) {
                    if (run.text != null && !run.text.isEmpty()) {
                        body.add(new Chunk(run.text, fontOf(run)));
                    }
                }
            } else {
                body.add(new Chunk(note.body == null ? "" : note.body,
                        FontFactory.getFont(FontFactory.HELVETICA, 14)));
            }
            document.add(body);
            document.close();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not build the PDF: " + e.getMessage(), e);
        }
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
        return FontFactory.getFont(FontFactory.HELVETICA, run.size > 0 ? run.size : 14, style);
    }
}