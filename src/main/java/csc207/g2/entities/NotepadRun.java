package csc207.g2.entities;

import java.util.List;

/** One stretch of notepad text with the same formatting, or a table. */
public class NotepadRun {
    public String text = "";
    public boolean bold;
    public boolean italic;
    public boolean underline;
    public int size = 14;
    public String family = "SansSerif";
    public String highlight = "";
    public String align = "LEFT";
    public float lineSpacing;
    public List<List<String>> table;
}
