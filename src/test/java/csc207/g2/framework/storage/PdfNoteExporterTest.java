package csc207.g2.framework.storage;

import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import csc207.g2.entities.Note;
import csc207.g2.entities.NotepadRun;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfNoteExporterTest {

    @Test
    void writesAFormattedNoteToAValidPdf(@TempDir Path dir) throws Exception {
        Note note = new Note();
        note.title = "Lecture 5";
        NotepadRun heading = new NotepadRun();
        heading.text = "Key idea\n";
        heading.bold = true;
        heading.underline = true;
        heading.size = 20;
        NotepadRun body = new NotepadRun();
        body.text = "Some italic text";
        body.italic = true;
        note.runs = List.of(heading, body);
        Path file = dir.resolve("note.pdf");

        new PdfNoteExporter().export(note, file);

        byte[] bytes = Files.readAllBytes(file);
        assertTrue(bytes.length > 100);
        assertTrue(new String(bytes, 0, 5).startsWith("%PDF"));
    }

    @Test
    void exportsAnOldPlainTextNoteAndAnEmptyNote(@TempDir Path dir) throws Exception {
        Note plain = new Note();
        plain.body = "Just plain text";
        Path plainFile = dir.resolve("plain.pdf");
        Path emptyFile = dir.resolve("empty.pdf");

        new PdfNoteExporter().export(plain, plainFile);
        new PdfNoteExporter().export(new Note(), emptyFile);

        assertTrue(Files.size(plainFile) > 0);
        assertTrue(Files.size(emptyFile) > 0);
    }

    @Test
    void mapsFontsHighlightsAndAlignmentsToPdfValues() {
        assertEquals(FontFactory.COURIER, PdfNoteExporter.pdfFamily("Monospaced"));
        assertEquals(FontFactory.TIMES_ROMAN, PdfNoteExporter.pdfFamily("Serif"));
        assertEquals(FontFactory.HELVETICA, PdfNoteExporter.pdfFamily("SansSerif"));
        assertEquals(FontFactory.HELVETICA, PdfNoteExporter.pdfFamily("Segoe UI"));
        assertEquals(Element.ALIGN_CENTER, PdfNoteExporter.alignmentOf("CENTER"));
        assertEquals(Element.ALIGN_RIGHT, PdfNoteExporter.alignmentOf("RIGHT"));
        assertEquals(Element.ALIGN_LEFT, PdfNoteExporter.alignmentOf(null));
        assertNotNull(PdfNoteExporter.highlightOf("PINK"));
        assertNull(PdfNoteExporter.highlightOf(""));
    }

    @Test
    void exportsParagraphsWithTheirOwnAlignmentHighlightAndSpacing(@TempDir Path dir) throws Exception {
        NotepadRun first = new NotepadRun();
        first.text = "Left line\n";
        NotepadRun second = new NotepadRun();
        second.text = "Right line highlighted";
        second.align = "RIGHT";
        second.highlight = "YELLOW";
        second.family = "Serif";
        second.lineSpacing = 1.0f;
        Note note = new Note();
        note.runs = List.of(first, second);
        Path file = dir.resolve("formatted.pdf");

        new PdfNoteExporter().export(note, file);

        assertTrue(Files.size(file) > 100);
    }

    @Test
    void exportsATableBetweenParagraphsAndPadsShortRows(@TempDir Path dir) throws Exception {
        NotepadRun before = new NotepadRun();
        before.text = "Marks:\n";
        NotepadRun table = new NotepadRun();
        table.text = " ";
        table.table = List.of(List.of("Lab", "Mark"), List.of("1", "9"), List.of("2"));
        NotepadRun after = new NotepadRun();
        after.text = "\nDone";
        Note note = new Note();
        note.runs = List.of(before, table, after);
        Path file = dir.resolve("table.pdf");

        new PdfNoteExporter().export(note, file);

        assertTrue(Files.size(file) > 100);
    }
}