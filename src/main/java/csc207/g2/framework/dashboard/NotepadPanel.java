package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.framework.components.Toast;
import csc207.g2.framework.storage.JsonNotepadDataAccess;
import csc207.g2.framework.storage.JsonNotepadDataAccess.Note;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JOptionPane;
import java.awt.GridLayout;

/** Notepad: a list of pages on the left, the selected page on the right. Save writes every page to disk. */
public class NotepadPanel extends JPanel {

    private final JsonNotepadDataAccess storage;
    private final List<Note> notes;
    private final DefaultListModel<Note> listModel = new DefaultListModel<>();
    private final JList<Note> list = new JList<>(listModel);
    private final JTextField titleField = new JTextField();
    private final JTextArea bodyArea = new JTextArea();
    private final JButton deleteButton = new JButton("Delete");
    private Note current;
    private boolean loading;

    public NotepadPanel(JsonNotepadDataAccess storage) {
        super(new BorderLayout());
        this.storage = storage;
        this.notes = storage.load();
        notes.forEach(listModel::addElement);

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
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(titleField, BorderLayout.CENTER);
        top.add(save, BorderLayout.EAST);

        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setMargin(new java.awt.Insets(8, 8, 8, 8));

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        right.add(top, BorderLayout.NORTH);
        right.add(new JScrollPane(bodyArea), BorderLayout.CENTER);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        // Edits go into the page as you type; Save writes them to disk.
        onChange(titleField, () -> {
            if (!loading && current != null) {
                current.title = titleField.getText();
                list.repaint();
            }
        });
        onChange(bodyArea, () -> {
            if (!loading && current != null) {
                current.body = bodyArea.getText();
            }
        });

        if (listModel.isEmpty()) {
            show(null);
        } else {
            list.setSelectedIndex(0);
        }
    }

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
        titleField.setText(note == null ? "" : note.title);
        bodyArea.setText(note == null ? "" : note.body);
        loading = false;
        titleField.setEnabled(note != null);
        bodyArea.setEnabled(note != null);
        deleteButton.setEnabled(note != null);
    }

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