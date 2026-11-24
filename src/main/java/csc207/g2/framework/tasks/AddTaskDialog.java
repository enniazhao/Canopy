package csc207.g2.framework.tasks;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Modal popup dialog for creating a custom task.
 */
public class AddTaskDialog extends JDialog {

    /** Entered form values passed to the onSubmit callback. */
    public record NewTaskData(String title,
                              LocalDate dueDate,
                              String courseCode,
                              String notes) { }

    private static final String PERSONAL_OPTION = "Personal";

    private final Consumer<NewTaskData> onSubmit;
    private final JTextField titleField = new JTextField(26);
    private final JTextField dueDateField = new JTextField(26);
    private final JComboBox<String> courseDropdown = new JComboBox<>();
    private final JTextArea notesArea = new JTextArea(4, 26);
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * @param owner         parent component or window used to center the modal dialog
     * @param syncedCourses list of course codes (e.g., ["CSC207", "MAT223"]); "Personal" is always added first
     * @param onSubmit      callback invoked with valid entered values when "Add Task" is clicked
     */
    public AddTaskDialog(Component owner,
                         List<String> syncedCourses,
                         Consumer<NewTaskData> onSubmit) {
        super(owner != null ? SwingUtilities.getWindowAncestor(owner) : (Window) null,
                "Add Task",
                ModalityType.APPLICATION_MODAL);
        this.onSubmit = onSubmit;

        populateCourses(syncedCourses);
        setContentPane(buildContent());
        pack();
        setMinimumSize(new Dimension(400, getPreferredSize().height));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void populateCourses(List<String> syncedCourses) {
        List<String> items = new ArrayList<>();
        items.add(PERSONAL_OPTION);
        if (syncedCourses != null) {
            for (String code : syncedCourses) {
                if (code != null && !code.isBlank() && !items.contains(code)) {
                    items.add(code);
                }
            }
        }
        for (String item : items) {
            courseDropdown.addItem(item);
        }
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Form fields
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        titleField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g., Review lecture notes");
        titleField.setAlignmentX(Component.LEFT_ALIGNMENT);

        dueDateField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "YYYY-MM-DD (optional)");
        dueDateField.setAlignmentX(Component.LEFT_ALIGNMENT);

        courseDropdown.setAlignmentX(Component.LEFT_ALIGNMENT);
        courseDropdown.setMaximumSize(new Dimension(Integer.MAX_VALUE, courseDropdown.getPreferredSize().height));

        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        errorLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Component.error.focusedBorderColor");
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(fieldLabel("Title *"));
        form.add(Box.createVerticalStrut(5));
        form.add(titleField);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Due Date"));
        form.add(Box.createVerticalStrut(5));
        form.add(dueDateField);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Course"));
        form.add(Box.createVerticalStrut(5));
        form.add(courseDropdown);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Notes"));
        form.add(Box.createVerticalStrut(5));
        form.add(notesScroll);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);

        root.add(form, BorderLayout.CENTER);

        // Action buttons
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton addBtn = new JButton("Add Task");
        addBtn.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        addBtn.addActionListener(e -> handleSubmit());
        getRootPane().setDefaultButton(addBtn);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(cancelBtn);
        buttons.add(addBtn);
        root.add(buttons, BorderLayout.SOUTH);

        return root;
    }

    private void handleSubmit() {
        titleField.putClientProperty(FlatClientProperties.OUTLINE, null);
        dueDateField.putClientProperty(FlatClientProperties.OUTLINE, null);

        String title = titleField.getText().strip();
        if (title.isEmpty()) {
            titleField.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
            errorLabel.setText("Title is required.");
            titleField.requestFocusInWindow();
            return;
        }

        LocalDate dueDate = null;
        String rawDate = dueDateField.getText().strip();
        if (!rawDate.isEmpty()) {
            try {
                dueDate = LocalDate.parse(rawDate);
            } catch (DateTimeParseException ex) {
                dueDateField.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
                errorLabel.setText("Due date must follow YYYY-MM-DD (e.g., 2026-12-01).");
                dueDateField.requestFocusInWindow();
                return;
            }
        }

        String selectedCourse = (String) courseDropdown.getSelectedItem();
        String courseCode = PERSONAL_OPTION.equals(selectedCourse) ? null : selectedCourse;
        String notes = notesArea.getText().strip();

        if (onSubmit != null) {
            onSubmit.accept(new NewTaskData(title, dueDate, courseCode, notes));
        }
        dispose();
    }

    private static JComponent fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}