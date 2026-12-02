package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.storage.JsonNotepadDataAccess;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Run;
import csc207.g2.framework.storage.PdfNoteExporter;

import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.JTextComponent;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import javax.swing.text.StyledDocument;
import javax.swing.text.StyledEditorKit;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Notepad: a list of pages on the left, the selected page on the right with a small formatting bar.
 * Save writes every page to disk; Export PDF writes the open page to a PDF.
 */
public class NotepadPanel extends JPanel {

    private static final int DEFAULT_SIZE = 14;
    private static final Integer[] SIZES = {10, 12, 14, 16, 18, 20, 24, 28, 32};

    private final JsonNotepadDataAccess storage;
    private final List<Note> notes;
    private final DefaultListModel<Note> listModel = new DefaultListModel<>();
    private final JList<Note> list = new JList<>(listModel);
    private final JTextField titleField = new JTextField();
    private final JTextPane bodyPane = new JTextPane();
    private final JButton deleteButton = new JButton("Delete");
    private final JToggleButton boldButton = new JToggleButton("B");
    private final JToggleButton italicButton = new JToggleButton("I");
    private final JToggleButton underlineButton = new JToggleButton("U");
    private final JComboBox<Integer> sizeBox = new JComboBox<>(SIZES);
    private Note current;
    private boolean loading;
    private boolean syncingToolbar;

    public NotepadPanel(JsonNotepadDataAccess storage) {
        super(new BorderLayout());
        this.storage = storage;
        this.notes = storage.load();
        notes.forEach(listModel::addElement);

        Style base = bodyPane.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(base, bodyPane.getFont().getFamily());
        StyleConstants.setFontSize(base, DEFAULT_SIZE);

        JButton newPage = new JButton("New page");
        newPage.addActionListener(e -> addPage());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                show(list.getSelectedValue());
            }
        });

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        left.setPreferredSize(new Dimension(200, 0));
        deleteButton.addActionListener(e -> deletePage());
        JPanel pageButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        pageButtons.add(newPage);
        pageButtons.add(deleteButton);
        left.add(pageButtons, BorderLayout.NORTH);
        left.add(new JScrollPane(list), BorderLayout.CENTER);

        titleField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Page title");
        JButton save = new JButton("Save");
        save.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        save.addActionListener(e -> save("Notepad saved."));
        JButton exportPdf = new JButton("Export PDF");
        exportPdf.addActionListener(e -> exportPdf());
        JPanel actions = new JPanel(new GridLayout(1, 2, 6, 0));
        actions.setOpaque(false);
        actions.add(exportPdf);
        actions.add(save);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(titleField, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.add(top, BorderLayout.NORTH);
        header.add(buildFormatBar(), BorderLayout.CENTER);

        bodyPane.setMargin(new java.awt.Insets(8, 8, 8, 8));

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        right.add(header, BorderLayout.NORTH);
        right.add(new JScrollPane(bodyPane), BorderLayout.CENTER);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        // Edits go into the page as you type; Save writes them to disk.
        onChange(titleField, () -> {
            if (!loading && current != null) {
                current.title = titleField.getText();
                list.repaint();
            }
        });
        onChange(bodyPane, () -> {
            syncNote();
            javax.swing.SwingUtilities.invokeLater(this::refreshToolbar);
        });
        bodyPane.addCaretListener(e -> refreshToolbar());

        if (listModel.isEmpty()) {
            show(null);
        } else {
            list.setSelectedIndex(0);
        }
    }

    // ---- formatting bar ----

    private JPanel buildFormatBar() {
        boldButton.setToolTipText("Bold");
        italicButton.setToolTipText("Italic");
        underlineButton.setToolTipText("Underline");
        sizeBox.setToolTipText("Font size");
        for (JToggleButton b : new JToggleButton[] {boldButton, italicButton, underlineButton}) {
            b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
            b.setFocusable(false);
        }
        sizeBox.setFocusable(false);
        sizeBox.setSelectedItem(DEFAULT_SIZE);

        boldButton.addActionListener(e -> apply(new StyledEditorKit.BoldAction()));
        italicButton.addActionListener(e -> apply(new StyledEditorKit.ItalicAction()));
        underlineButton.addActionListener(e -> apply(new StyledEditorKit.UnderlineAction()));
        sizeBox.addActionListener(e -> {
            if (!syncingToolbar && sizeBox.getSelectedItem() != null) {
                apply(new StyledEditorKit.FontSizeAction("size", (Integer) sizeBox.getSelectedItem()));
            }
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        bar.setOpaque(false);
        bar.add(boldButton);
        bar.add(italicButton);
        bar.add(underlineButton);
        bar.add(sizeBox);
        return bar;
    }

    private void apply(Action action) {
        action.actionPerformed(new ActionEvent(bodyPane, ActionEvent.ACTION_PERFORMED, null));
        bodyPane.requestFocusInWindow();
    }

    /** Shows the formatting at the caret (or the start of the selection) on the toolbar. */
    private void refreshToolbar() {
        AttributeSet a;
        if (bodyPane.getSelectionStart() != bodyPane.getSelectionEnd()) {
            a = bodyPane.getStyledDocument().getCharacterElement(bodyPane.getSelectionStart()).getAttributes();
        } else {
            // At the caret, this is what the next typed character will look like, and it also works on an empty page.
            a = bodyPane.getInputAttributes();
        }
        syncingToolbar = true;
        boldButton.setSelected(StyleConstants.isBold(a));
        italicButton.setSelected(StyleConstants.isItalic(a));
        underlineButton.setSelected(StyleConstants.isUnderline(a));
        sizeBox.setSelectedItem(StyleConstants.getFontSize(a));
        syncingToolbar = false;
    }

    private void setFormatEnabled(boolean enabled) {
        boldButton.setEnabled(enabled);
        italicButton.setEnabled(enabled);
        underlineButton.setEnabled(enabled);
        sizeBox.setEnabled(enabled);
    }

    // ---- pages ----

    private void addPage() {
        Note note = new Note();
        notes.add(note);
        listModel.addElement(note);
        list.setSelectedValue(note, true);
        titleField.requestFocusInWindow();
        titleField.selectAll();
    }

    private void deletePage() {
        Note note = list.getSelectedValue();
        if (note == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + note + "\"? This can't be undone.",
                "Delete page", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        int index = list.getSelectedIndex();
        notes.remove(note);
        if (!save("Page deleted.")) {
            // The file still has this page, so keep it visible and in the data.
            notes.add(index, note);
            return;
        }
        listModel.removeElement(note);
        if (listModel.isEmpty()) {
            show(null);
        } else {
            list.setSelectedIndex(Math.min(index, listModel.size() - 1));
        }
    }

    private void show(Note note) {
        current = note;
        loading = true;
        try {
            titleField.setText(note == null || note.title == null ? "" : note.title);
            loadInto(note);
        } finally {
            loading = false;
        }
        titleField.setEnabled(note != null);
        bodyPane.setEnabled(note != null);
        deleteButton.setEnabled(note != null);
        setFormatEnabled(note != null);
        refreshToolbar();
    }

    private void loadInto(Note note) {
        StyledDocument doc = bodyPane.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());
            if (note != null) {
                if (note.runs != null && !note.runs.isEmpty()) {
                    for (Run run : note.runs) {
                        doc.insertString(doc.getLength(), run.text == null ? "" : run.text, attributesOf(run));
                    }
                } else if (note.body != null && !note.body.isEmpty()) {
                    doc.insertString(0, note.body, attributesOf(new Run()));
                }
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        // New typing starts unformatted at the default size, not with the previous page's style.
        MutableAttributeSet input = bodyPane.getInputAttributes();
        input.removeAttributes(new SimpleAttributeSet(input));
        StyleConstants.setFontSize(input, DEFAULT_SIZE);
        bodyPane.setCaretPosition(0);
    }

    // ---- turning the editor into saved data ----

    private void syncNote() {
        if (loading || current == null) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        try {
            current.body = doc.getText(0, doc.getLength());
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        current.runs = extractRuns();
    }

    private List<Run> extractRuns() {
        StyledDocument doc = bodyPane.getStyledDocument();
        List<Run> runs = new ArrayList<>();
        int length = doc.getLength();
        int pos = 0;
        try {
            while (pos < length) {
                Element element = doc.getCharacterElement(pos);
                int end = Math.min(element.getEndOffset(), length);
                AttributeSet a = element.getAttributes();
                Run run = new Run();
                run.text = doc.getText(pos, end - pos);
                run.bold = StyleConstants.isBold(a);
                run.italic = StyleConstants.isItalic(a);
                run.underline = StyleConstants.isUnderline(a);
                run.size = StyleConstants.getFontSize(a);
                runs.add(run);
                pos = end;
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        return runs;
    }

    private static AttributeSet attributesOf(Run run) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setBold(a, run.bold);
        StyleConstants.setItalic(a, run.italic);
        StyleConstants.setUnderline(a, run.underline);
        StyleConstants.setFontSize(a, run.size > 0 ? run.size : DEFAULT_SIZE);
        return a;
    }

    // ---- save and export ----

    private boolean save(String successMessage) {
        try {
            storage.save(notes);
            Toast.success(successMessage);
            return true;
        } catch (RuntimeException e) {
            Toast.error("Couldn't save the notepad: " + e.getMessage());
            return false;
        }
    }

    private void exportPdf() {
        if (current == null) {
            return;
        }
        String safeName = current.title == null || current.title.isBlank()
                ? "note" : current.title.replaceAll("[\\\\/:*?\"<>|]", "_");
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files", "pdf"));
        chooser.setSelectedFile(new java.io.File(safeName + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser.getSelectedFile().toPath();
        if (!file.getFileName().toString().toLowerCase().endsWith(".pdf")) {
            file = file.resolveSibling(file.getFileName() + ".pdf");
        }
        if (Files.exists(file) && JOptionPane.showConfirmDialog(this,
                "Replace " + file.getFileName() + "?", "Export PDF",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            new PdfNoteExporter().export(current, file);
            Toast.success("Exported " + file.getFileName());
        } catch (RuntimeException e) {
            Toast.error("Couldn't export the PDF: " + e.getMessage());
        }
    }

    private static void onChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }
}