package csc207.g2.framework.storage;

import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Run;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfNoteExporterTest {

    @Test
    void writesAFormattedNoteToAValidPdf(@TempDir Path dir) throws Exception {
        Note note = new Note();
        note.title = "Lecture 5";
        Run heading = new Run();
        heading.text = "Key idea\n";
        heading.bold = true;
        heading.underline = true;
        heading.size = 20;
        Run body = new Run();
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
}