package csc207.g2.framework.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.framework.components.SplitPane;
import csc207.g2.framework.components.Toast;
import csc207.g2.adapters.notepad.DeleteNoteController;
import csc207.g2.adapters.notepad.LoadNotesController;
import csc207.g2.adapters.notepad.NotepadViewModel;
import csc207.g2.adapters.notepad.SaveNotesController;
import csc207.g2.entities.Note;
import csc207.g2.entities.NotepadRun;
import csc207.g2.framework.storage.PdfNoteExporter;

import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.JToggleButton;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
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
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.text.DefaultEditorKit;
import java.awt.event.KeyEvent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import csc207.g2.adapters.notepad.SearchNotesController;
import java.util.function.Supplier;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import java.util.HashSet;
import java.util.Set;
import java.awt.Font;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Document;

/**
 * Notepad: a list of pages on the left, the selected page on the right with a formatting bar.
 * Save writes every page to disk; Export PDF writes the open page to a PDF.
 */
public class NotepadPanel extends JPanel {

    private static final int DEFAULT_SIZE = 14;
    private static final int PAGE_WIDTH = 595;   // A4 in points, same as the PDF
    private static final int PAGE_HEIGHT = 842;
    private static final int PAGE_MARGIN = 36;
    private static final Integer[] SIZES = {10, 12, 14, 16, 18, 20, 24, 28, 32};
    private static final String[] FAMILIES = {"SansSerif", "Serif", "Monospaced"};
    private static final String[] SPACING_LABELS = {"Single", "1.15", "1.5", "Double"};
    private static final float[] SPACING_VALUES = {0f, 0.15f, 0.5f, 1.0f};
    private static final String[] HIGHLIGHT_LABELS = {"None", "Yellow", "Green", "Pink"};
    private static final String[] HIGHLIGHT_NAMES = {"", "YELLOW", "GREEN", "PINK"};
    private static final Color[] HIGHLIGHT_COLORS = {
            null, new Color(255, 245, 120), new Color(170, 235, 170), new Color(255, 190, 215)};
    private static final String[] ALIGN_NAMES = {"LEFT", "CENTER", "RIGHT"};
    private static final String[] ALIGN_TOOLTIPS = {"Align left", "Align center", "Align right"};
    private static final int[] ALIGN_VALUES = {
            StyleConstants.ALIGN_LEFT, StyleConstants.ALIGN_CENTER, StyleConstants.ALIGN_RIGHT};
    private static final String SUBTLE_COMBO_STYLE =
            "buttonBackground: null; buttonArrowColor: $Label.disabledForeground";
    private static final String TOOLBAR_COMBO_STYLE =
            "buttonBackground: null; buttonArrowColor: $Label.disabledForeground; padding: 3,6,3,4";

    private final NotepadViewModel viewModel;
    private final SaveNotesController saveController;
    private final DeleteNoteController deleteController;
    private final SearchNotesController searchController;
    private final JTextField searchField = new JTextField();
    private Set<String> visibleIds;          // null = show every page
    private boolean refreshingList;
    private static final String ALL_COURSES = "All courses";
    private static final String NO_COURSE = "No course";
    private final Supplier<List<String>> courseSupplier;
    private final JComboBox<String> courseFilterBox = new JComboBox<>();
    private final JComboBox<String> noteCourseBox = new JComboBox<>();
    private boolean fillingCourses;

    private static final float[] ZOOM_STEPS = {0.75f, 0.9f, 1f, 1.1f, 1.25f, 1.5f, 2f};
    private int zoomIndex = 2;
    private final ZoomStyleContext styles = new ZoomStyleContext();
    private final JButton zoomOutButton = new JButton(NotepadIcons.minus());
    private final JButton zoomResetButton = new JButton("100%");
    private final JButton zoomInButton = new JButton(NotepadIcons.plus());
    private final List<Note> notes = new ArrayList<>();
    private final DefaultListModel<Note> listModel = new DefaultListModel<>();
    private int hoveredListIndex = -1;
    private final JList<Note> list = new JList<>(listModel) {
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (listModel.isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean filtering = !searchField.getText().isBlank() || selectedFilterCourse() != null;
                String msg = filtering ? "No matching pages" : "No pages yet";
                Color muted = UIManager.getColor("Label.disabledForeground");
                g2.setColor(muted != null ? muted : Color.GRAY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(msg)) / 2;
                int y = Math.min(getHeight() / 2, 72) + fm.getAscent() / 2;
                g2.drawString(msg, Math.max(8, x), y);
                g2.dispose();
            }
        }
    };
    private final JLabel pageCountLabel = new JLabel("0");
    private final JTextField titleField = new JTextField();
    private float zoom = 1f;

    /** A text pane that is always exactly one page wide, however big the window is. */
    private final JTextPane bodyPane = new JTextPane() {
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return false;
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            super.setBounds(x, y, (int) (PAGE_WIDTH * zoom), height);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension((int) (PAGE_WIDTH * zoom), Math.max(d.height, (int) (PAGE_HEIGHT * zoom)));
        }

        @Override
        public void updateUI() {
            super.updateUI();
            Color edge = UIManager.getColor("Component.borderColor");
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(edge != null ? edge : Color.GRAY),
                    BorderFactory.createEmptyBorder(PAGE_MARGIN, PAGE_MARGIN, PAGE_MARGIN, PAGE_MARGIN)));
        }
    };
    private final JButton deleteButton = new JButton(NotepadIcons.trash());
    private final JButton exportPdfButton = new JButton("Export PDF", NotepadIcons.exportPdf());
    private final JToggleButton boldButton = new JToggleButton(NotepadIcons.bold());
    private final JToggleButton italicButton = new JToggleButton(NotepadIcons.italic());
    private final JToggleButton underlineButton = new JToggleButton(NotepadIcons.underline());
    private final JToggleButton[] alignButtons = {
            new JToggleButton(NotepadIcons.alignLeft()),
            new JToggleButton(NotepadIcons.alignCenter()),
            new JToggleButton(NotepadIcons.alignRight())};
    private final JComboBox<String> familyBox = new JComboBox<>(FAMILIES);
    private final JComboBox<Integer> sizeBox = new JComboBox<>(SIZES);
    private final JComboBox<String> highlightBox = new JComboBox<>(HIGHLIGHT_LABELS);
    private final JComboBox<String> spacingBox = new JComboBox<>(SPACING_LABELS);
    private final JButton tableButton = new JButton(NotepadIcons.table());
    private Note current;
    private boolean loading;
    private boolean syncingToolbar;
    private AttributeSet lastFormat;

    private static final int AUTOSAVE_DELAY_MS = 1500;
    private static final String BULLET = "\u2022 ";
    private final JButton bulletButton = new JButton(NotepadIcons.bulletList());
    private final JLabel statusLabel = new JLabel(" ");
    private final javax.swing.Timer autosaveTimer = new javax.swing.Timer(AUTOSAVE_DELAY_MS, e -> autosave());

    public NotepadPanel(NotepadViewModel viewModel, LoadNotesController loadController,
                        SaveNotesController saveController, DeleteNoteController deleteController,
                        SearchNotesController searchController, Supplier<List<String>> courseSupplier) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.saveController = saveController;
        this.deleteController = deleteController;
        this.searchController = searchController;
        this.courseSupplier = courseSupplier;
        viewModel.addPropertyChangeListener(this::onViewModelChange);
        autosaveTimer.setRepeats(false);
        statusLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        statusLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        bodyPane.setEditorKit(new StyledEditorKit() {
            @Override
            public Document createDefaultDocument() {
                return new DefaultStyledDocument(styles);
            }
        });
        Style base = bodyPane.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(base, FAMILIES[0]);
        StyleConstants.setFontSize(base, DEFAULT_SIZE);

        JButton newPage = new JButton(NotepadIcons.plus());
        newPage.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        newPage.putClientProperty(FlatClientProperties.STYLE, "margin: 5,6,5,6");
        newPage.setToolTipText("New page");
        newPage.setFocusable(false);
        newPage.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newPage.addActionListener(e -> addPage());

        styleIconButton(deleteButton, "Delete page");
        deleteButton.addActionListener(e -> deletePage());

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        list.setCellRenderer(new NoteCellRenderer());
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter listHover = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = list.locationToIndex(e.getPoint());
                if (idx >= 0 && !list.getCellBounds(idx, idx).contains(e.getPoint())) {
                    idx = -1;
                }
                if (idx != hoveredListIndex) {
                    hoveredListIndex = idx;
                    list.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredListIndex != -1) {
                    hoveredListIndex = -1;
                    list.repaint();
                }
            }
        };
        list.addMouseMotionListener(listHover);
        list.addMouseListener(listHover);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshingList) {
                show(list.getSelectedValue());
            }
        });

        JLabel pagesHeading = new JLabel("Pages");
        pagesHeading.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        pageCountLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        pageCountLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JPanel leftTitleRow = new JPanel();
        leftTitleRow.setLayout(new BoxLayout(leftTitleRow, BoxLayout.X_AXIS));
        leftTitleRow.setOpaque(false);
        pagesHeading.setAlignmentY(Component.CENTER_ALIGNMENT);
        pageCountLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        newPage.setAlignmentY(Component.CENTER_ALIGNMENT);
        deleteButton.setAlignmentY(Component.CENTER_ALIGNMENT);
        leftTitleRow.add(pagesHeading);
        leftTitleRow.add(Box.createHorizontalStrut(6));
        leftTitleRow.add(pageCountLabel);
        leftTitleRow.add(Box.createHorizontalGlue());
        leftTitleRow.add(newPage);
        leftTitleRow.add(Box.createHorizontalStrut(4));
        leftTitleRow.add(deleteButton);

        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search pages\u2026");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, NotepadIcons.search());
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        onChange(searchField, () -> runSearch(searchField.getText()));
        courseFilterBox.putClientProperty(FlatClientProperties.STYLE, SUBTLE_COMBO_STYLE);
        noteCourseBox.putClientProperty(FlatClientProperties.STYLE, SUBTLE_COMBO_STYLE);
        courseFilterBox.setToolTipText("Show pages from one course");
        noteCourseBox.setToolTipText("The course this page belongs to");
        fillCourses(courseFilterBox, ALL_COURSES, null);
        fillCourses(noteCourseBox, NO_COURSE, null);
        courseFilterBox.addActionListener(e -> {
            if (!fillingCourses) {
                runSearch(searchField.getText());
            }
        });
        noteCourseBox.addActionListener(e -> {
            if (!fillingCourses && !loading && current != null) {
                Object item = noteCourseBox.getSelectedItem();
                current.courseId = item == null || NO_COURSE.equals(item) ? null : (String) item;
                refreshCurrentRow();
                markDirty();
                refilter();
            }
        });
        courseFilterBox.addPopupMenuListener(courseRefresher(courseFilterBox, ALL_COURSES));
        noteCourseBox.addPopupMenuListener(courseRefresher(noteCourseBox, NO_COURSE));
        JPanel searchBox = new JPanel(new GridLayout(2, 1, 0, 6));
        searchBox.setOpaque(false);
        searchBox.add(searchField);
        searchBox.add(courseFilterBox);
        JPanel leftTop = new JPanel(new BorderLayout(0, 8));
        leftTop.setOpaque(false);
        leftTop.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));
        leftTop.add(leftTitleRow, BorderLayout.NORTH);
        leftTop.add(searchBox, BorderLayout.CENTER);

        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setOpaque(false);
        leftHeader.add(leftTop, BorderLayout.CENTER);
        leftHeader.add(new JSeparator(), BorderLayout.SOUTH);

        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        listScroll.setOpaque(false);
        listScroll.getViewport().setOpaque(false);
        listScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel left = new JPanel(new BorderLayout());
        left.setMinimumSize(new Dimension(200, 0));
        left.add(leftHeader, BorderLayout.NORTH);
        left.add(listScroll, BorderLayout.CENTER);

        titleField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Page title");
        titleField.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        JButton save = new JButton("Save", NotepadIcons.save());
        save.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        save.setIconTextGap(6);
        save.setToolTipText("Save all pages");
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        save.addActionListener(e -> save());
        exportPdfButton.setIconTextGap(6);
        exportPdfButton.setToolTipText("Export current page as PDF");
        exportPdfButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exportPdfButton.addActionListener(e -> exportPdf());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(exportPdfButton);
        actions.add(save);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        top.add(noteCourseBox, BorderLayout.WEST);
        top.add(titleField, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);

        JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.putClientProperty(FlatClientProperties.STYLE, "background: darken($Panel.background, 3%)");
        statusRow.setBorder(BorderFactory.createEmptyBorder(4, 16, 2, 16));
        statusRow.add(statusLabel, BorderLayout.WEST);
        statusRow.add(buildZoomControls(), BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.add(top, BorderLayout.NORTH);
        header.add(buildFormatBar(), BorderLayout.CENTER);
        header.add(statusRow, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setMinimumSize(new Dimension(420, 0));
        right.add(header, BorderLayout.NORTH);

        // The page sits centred on a "desk"; a window narrower than the page scrolls sideways instead of re-wrapping.
        JPanel desk = new JPanel(new GridBagLayout());
        desk.putClientProperty(FlatClientProperties.STYLE, "background: darken($Panel.background, 3%)");
        GridBagConstraints pageSpot = new GridBagConstraints();
        pageSpot.anchor = GridBagConstraints.NORTH;
        pageSpot.weightx = 1;
        pageSpot.weighty = 1;
        pageSpot.insets = new Insets(8, 16, 20, 16);
        desk.add(bodyPane, pageSpot);

        JScrollPane bodyScroll = new JScrollPane(desk);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        bodyScroll.getHorizontalScrollBar().setUnitIncrement(16);
        bodyScroll.addMouseWheelListener(e -> {
            if (e.isControlDown()) {
                setZoom(zoomIndex - (int) Math.signum(e.getPreciseWheelRotation()));
                e.consume();
            }
        });
        right.add(bodyScroll, BorderLayout.CENTER);

        add(new SplitPane(left, right, 0.0, 255), BorderLayout.CENTER);

        // Edits go into the page as you type; Save writes them to disk.
        onChange(titleField, () -> {
            if (!loading && current != null) {
                current.title = titleField.getText();
                list.repaint();
                markDirty();
                refilter();
            }
        });
        bodyPane.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                syncNote();
                markDirty();
                SwingUtilities.invokeLater(() -> {
                    carryFormatIntoTypedText(e.getOffset(), e.getLength());
                    refreshToolbar();
                });
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                // Remember what the deleted text looked like, so typing again at this spot keeps that formatting.
                int offset = e.getOffset();
                StyledDocument doc = bodyPane.getStyledDocument();
                if (!loading && doc.getLength() > 0) {
                    lastFormat = new SimpleAttributeSet(
                            doc.getCharacterElement(Math.min(offset, doc.getLength() - 1)).getAttributes());
                }
                syncNote();
                markDirty();
                SwingUtilities.invokeLater(() -> {
                    restoreFormatAtLineStart();
                    refreshToolbar();
                });
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Formatting changes (bold, highlight, alignment, spacing) don't change the text but are saved.
                syncNote();
                markDirty();
            }
        });
        bodyPane.addCaretListener(e -> {
            restoreFormatAtLineStart();
            refreshToolbar();
        });

        Action insertBreak = bodyPane.getActionMap().get(DefaultEditorKit.insertBreakAction);
        bodyPane.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "indent-tab");
        bodyPane.getActionMap().put("indent-tab", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    StyledDocument doc = bodyPane.getStyledDocument();
                    int start = bodyPane.getSelectionStart();
                    int end = bodyPane.getSelectionEnd();
                    if (end > start) {
                        doc.remove(start, end - start);
                    }
                    doc.insertString(start, "    ", characterAttributesNoHighlight(bodyPane.getInputAttributes()));
                } catch (BadLocationException ex) {
                    throw new IllegalStateException(ex);
                }
            }
        });

        show(null);
        loadController.execute();
    }


    private void onViewModelChange(java.beans.PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> onViewModelChange(evt));
            return;
        }
        switch (evt.getPropertyName()) {
            case NotepadViewModel.NOTES_LOADED -> {
                notes.clear();
                notes.addAll(viewModel.getNotes());
                refreshList();
                if (listModel.isEmpty()) {
                    show(null);
                } else {
                    list.setSelectedIndex(0);
                }
            }
            case NotepadViewModel.SAVED -> statusLabel.setText(viewModel.getStatus());
            case NotepadViewModel.DELETED -> {
                int index = Math.max(0, list.getSelectedIndex());
                notes.removeIf(n -> n.id.equals(viewModel.getDeletedNoteId()));
                refreshList();
                if (listModel.isEmpty()) {
                    show(null);
                } else {
                    list.setSelectedIndex(Math.min(index, listModel.size() - 1));
                }
            }
            case NotepadViewModel.MESSAGE -> {
                if (viewModel.getMessage() != null) {
                    if (viewModel.isMessageIsError()) {
                        Toast.error(viewModel.getMessage());
                    } else {
                        Toast.success(viewModel.getMessage());
                    }
                }
            }
            case NotepadViewModel.SEARCH_RESULT -> {
                visibleIds = new HashSet<>(viewModel.getMatchingNoteIds());
                refreshList();
            }
            default -> { }
        }
    }

    // ---- formatting bar ----

    private JPanel buildFormatBar() {
        styleIconButton(boldButton, "Bold");
        styleIconButton(italicButton, "Italic");
        styleIconButton(underlineButton, "Underline");
        familyBox.setToolTipText("Font");
        sizeBox.setToolTipText("Font size");
        highlightBox.setToolTipText("Highlight");
        spacingBox.setToolTipText("Line spacing (current paragraph or selection)");
        ButtonGroup alignGroup = new ButtonGroup();
        for (int i = 0; i < alignButtons.length; i++) {
            alignGroup.add(alignButtons[i]);
            styleIconButton(alignButtons[i], ALIGN_TOOLTIPS[i]);
        }
        for (JComboBox<?> box : new JComboBox<?>[] {familyBox, sizeBox, highlightBox, spacingBox}) {
            box.setFocusable(false);
            box.putClientProperty(FlatClientProperties.STYLE, TOOLBAR_COMBO_STYLE);
        }
        highlightBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                int idx = index >= 0 ? index : Math.max(0, highlightBox.getSelectedIndex());
                setIcon(NotepadIcons.swatch(HIGHLIGHT_COLORS[idx]));
                setIconTextGap(6);
                return this;
            }
        });
        spacingBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                setIcon(index < 0 ? NotepadIcons.lineSpacing() : null);
                setIconTextGap(6);
                return this;
            }
        });
        sizeBox.setSelectedItem(DEFAULT_SIZE);

        boldButton.addActionListener(e -> apply(new StyledEditorKit.BoldAction()));
        italicButton.addActionListener(e -> apply(new StyledEditorKit.ItalicAction()));
        underlineButton.addActionListener(e -> apply(new StyledEditorKit.UnderlineAction()));
        familyBox.addActionListener(e -> {
            if (!syncingToolbar && familyBox.getSelectedItem() != null) {
                apply(new StyledEditorKit.FontFamilyAction("family", (String) familyBox.getSelectedItem()));
            }
        });
        sizeBox.addActionListener(e -> {
            if (!syncingToolbar && sizeBox.getSelectedItem() != null) {
                apply(new StyledEditorKit.FontSizeAction("size", (Integer) sizeBox.getSelectedItem()));
            }
        });
        highlightBox.addActionListener(e -> {
            if (!syncingToolbar) {
                applyHighlight(highlightBox.getSelectedIndex());
            }
        });
        for (int i = 0; i < alignButtons.length; i++) {
            int index = i;
            alignButtons[i].addActionListener(e -> {
                if (!syncingToolbar) {
                    applyAlignment(index);
                }
            });
        }
        spacingBox.addActionListener(e -> {
            if (!syncingToolbar && current != null) {
                applySpacing(SPACING_VALUES[spacingBox.getSelectedIndex()]);
            }
        });

        styleIconButton(bulletButton, "Bullet list (current paragraph or selection)");
        bulletButton.addActionListener(e -> toggleBullets());

        styleIconButton(tableButton, "Insert a table at the caret");
        tableButton.addActionListener(e -> insertTable());

        JPanel flow = new JPanel(new WrapLayout(FlowLayout.LEFT, 4, 4));
        flow.setOpaque(false);
        flow.setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
        flow.add(toolbarGroup(boldButton, italicButton, underlineButton));
        flow.add(new ToolbarDivider());
        flow.add(toolbarGroup(familyBox, sizeBox, highlightBox));
        flow.add(new ToolbarDivider());
        flow.add(toolbarGroup(alignButtons[0], alignButtons[1], alignButtons[2], spacingBox));
        flow.add(new ToolbarDivider());
        flow.add(toolbarGroup(bulletButton, tableButton));

        JPanel bar = new JPanel(new BorderLayout());
        bar.putClientProperty(FlatClientProperties.STYLE, "background: darken($Panel.background, 2%)");
        bar.add(new JSeparator(), BorderLayout.NORTH);
        bar.add(flow, BorderLayout.CENTER);
        bar.add(new JSeparator(), BorderLayout.SOUTH);
        return bar;
    }

    private JPanel buildZoomControls() {
        styleIconButton(zoomOutButton, "Zoom out (or Ctrl+scroll)");
        styleIconButton(zoomInButton, "Zoom in (or Ctrl+scroll)");
        zoomResetButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        zoomResetButton.putClientProperty(FlatClientProperties.STYLE, "margin: 3,6,3,6");
        zoomResetButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        zoomResetButton.setFocusable(false);
        zoomResetButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        zoomResetButton.setToolTipText("Reset zoom");
        zoomOutButton.addActionListener(e -> setZoom(zoomIndex - 1));
        zoomInButton.addActionListener(e -> setZoom(zoomIndex + 1));
        zoomResetButton.addActionListener(e -> setZoom(2));
        return toolbarGroup(zoomOutButton, zoomResetButton, zoomInButton);
    }

    private static JPanel toolbarGroup(Component... items) {
        JPanel group = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        group.setOpaque(false);
        for (Component item : items) {
            group.add(item);
        }
        return group;
    }

    private static void styleIconButton(AbstractButton button, String tooltip) {
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        button.putClientProperty(FlatClientProperties.STYLE, "margin: 5,5,5,5");
        button.setFocusable(false);
        button.setToolTipText(tooltip);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static final class ToolbarDivider extends JComponent {
        private boolean painted = true;

        ToolbarDivider() {
            setOpaque(false);
        }

        void setPainted(boolean painted) {
            this.painted = painted;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(7, 18);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!painted) {
                return;
            }
            Color line = UIManager.getColor("Component.borderColor");
            g.setColor(line != null ? line : Color.GRAY);
            int x = getWidth() / 2;
            g.drawLine(x, 1, x, getHeight() - 2);
        }
    }

    private void apply(Action action) {
        if (editingTableCell()) {
            return;
        }
        action.actionPerformed(new ActionEvent(bodyPane, ActionEvent.ACTION_PERFORMED, null));
        bodyPane.requestFocusInWindow();
    }

    /** True while the user is typing inside a table cell, where character formatting doesn't apply. */
    private boolean editingTableCell() {
        Component focus = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        return focus != null && SwingUtilities.getAncestorOfClass(TableBlock.class, focus) != null;
    }

    private void applyHighlight(int index) {
        if (editingTableCell()) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        int start = bodyPane.getSelectionStart();
        int end = bodyPane.getSelectionEnd();
        MutableAttributeSet input = bodyPane.getInputAttributes();
        if (HIGHLIGHT_COLORS[index] == null) {
            if (start != end) {
                clearHighlight(doc, start, end);
            }
            input.removeAttribute(StyleConstants.Background);
            input.removeAttribute(StyleConstants.Foreground);
        } else {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setBackground(a, HIGHLIGHT_COLORS[index]);
            StyleConstants.setForeground(a, Color.BLACK);
            if (start != end) {
                doc.setCharacterAttributes(start, end - start, a, false);
            }
            input.addAttributes(a);
        }
        bodyPane.requestFocusInWindow();
    }

    /** Removes the highlight and its black text colour so the text goes back to the theme's colours. */
    private static void clearHighlight(StyledDocument doc, int start, int end) {
        int pos = start;
        while (pos < end) {
            Element element = doc.getCharacterElement(pos);
            int elementEnd = Math.min(element.getEndOffset(), end);
            SimpleAttributeSet copy = new SimpleAttributeSet(element.getAttributes());
            copy.removeAttribute(StyleConstants.Background);
            copy.removeAttribute(StyleConstants.Foreground);
            doc.setCharacterAttributes(pos, elementEnd - pos, copy, true);
            pos = elementEnd;
        }
    }

    private void applyAlignment(int index) {
        if (editingTableCell()) {
            return;
        }
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setAlignment(a, ALIGN_VALUES[index]);
        int start = bodyPane.getSelectionStart();
        int end = bodyPane.getSelectionEnd();
        bodyPane.getStyledDocument().setParagraphAttributes(start, Math.max(end - start, 1), a, false);
        syncNote();
        bodyPane.requestFocusInWindow();
    }

    /** Line spacing applies to the paragraph at the caret, or to every paragraph in the selection. */
    private void applySpacing(float spacing) {
        if (editingTableCell()) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(a, spacing);
        int start = bodyPane.getSelectionStart();
        int end = bodyPane.getSelectionEnd();
        doc.setParagraphAttributes(start, Math.max(end - start, 1), a, false);
        syncNote();
        bodyPane.requestFocusInWindow();
    }

    private static boolean lineHasBullet(StyledDocument doc, int lineStart) {
        try {
            return doc.getLength() - lineStart >= BULLET.length()
                    && BULLET.equals(doc.getText(lineStart, BULLET.length()));
        } catch (BadLocationException e) {
            return false;
        }
    }

    /** Adds a bullet to each selected paragraph, or removes them if every selected paragraph already has one. */
    private void toggleBullets() {
        if (editingTableCell()) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        Element root = doc.getDefaultRootElement();
        int start = bodyPane.getSelectionStart();
        int end = bodyPane.getSelectionEnd();
        int first = root.getElementIndex(start);
        int last = root.getElementIndex(end > start ? end - 1 : end);
        boolean remove = true;
        for (int i = first; i <= last; i++) {
            if (!lineHasBullet(doc, root.getElement(i).getStartOffset())) {
                remove = false;
            }
        }
        try {
            for (int i = last; i >= first; i--) { // bottom-up so earlier offsets stay valid
                int lineStart = root.getElement(i).getStartOffset();
                if (remove) {
                    doc.remove(lineStart, BULLET.length());
                } else if (!lineHasBullet(doc, lineStart)) {
                    AttributeSet look = doc.getLength() > lineStart
                            ? characterAttributesOnly(doc.getCharacterElement(lineStart).getAttributes())
                            : characterAttributesOnly(bodyPane.getInputAttributes());
                    doc.insertString(lineStart, BULLET, look);
                }
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        bodyPane.requestFocusInWindow();
    }

    /** Enter on a bulleted line starts a new bullet; Enter on an empty bullet ends the list. */
    private void continueBullets(Action insertBreak, ActionEvent e) {
        StyledDocument doc = bodyPane.getStyledDocument();
        Element root = doc.getDefaultRootElement();
        int caret = bodyPane.getCaretPosition();
        Element line = root.getElement(root.getElementIndex(caret));
        int lineStart = line.getStartOffset();
        boolean bulleted = bodyPane.getSelectionStart() == bodyPane.getSelectionEnd()
                && caret >= lineStart + BULLET.length() && lineHasBullet(doc, lineStart);
        if (!bulleted) {
            insertBreak.actionPerformed(e);
            return;
        }
        try {
            boolean emptyBullet = line.getEndOffset() - 1 - lineStart == BULLET.length();
            if (emptyBullet) {
                doc.remove(lineStart, BULLET.length());
                return;
            }
            AttributeSet look = characterAttributesOnly(doc.getCharacterElement(lineStart).getAttributes());
            insertBreak.actionPerformed(e);
            int pos = bodyPane.getCaretPosition();
            doc.insertString(pos, BULLET, look);
            bodyPane.setCaretPosition(pos + BULLET.length());
        } catch (BadLocationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Shows the formatting at the caret (or the start of the selection) on the toolbar. */
    private void refreshToolbar() {
        int caretPos = bodyPane.getCaretPosition();
        StyledDocument styled = bodyPane.getStyledDocument();
        if (!loading && bodyPane.getSelectionStart() == bodyPane.getSelectionEnd() && caretPos > 0
                && caretPos <= styled.getLength() && !caretAfterNewline(styled, caretPos)) {
            lastFormat = new SimpleAttributeSet(styled.getCharacterElement(caretPos - 1).getAttributes());
        }

        AttributeSet a;
        if (bodyPane.getSelectionStart() != bodyPane.getSelectionEnd()) {
            a = bodyPane.getStyledDocument().getCharacterElement(bodyPane.getSelectionStart()).getAttributes();
        } else {
            // At the caret, this is what the next typed character will look like; it also works on an empty page.
            a = bodyPane.getInputAttributes();
        }
        Object family = a.getAttribute(StyleConstants.FontFamily);
        Object size = a.getAttribute(StyleConstants.FontSize);
        syncingToolbar = true;
        boldButton.setSelected(StyleConstants.isBold(a));
        italicButton.setSelected(StyleConstants.isItalic(a));
        underlineButton.setSelected(StyleConstants.isUnderline(a));
        familyBox.setSelectedItem(family instanceof String && Arrays.asList(FAMILIES).contains(family)
                ? family : FAMILIES[0]);
        sizeBox.setSelectedItem(size instanceof Integer ? size : DEFAULT_SIZE);
        highlightBox.setSelectedIndex(highlightIndexOf(a));
        AttributeSet paragraph = bodyPane.getStyledDocument()
                .getParagraphElement(bodyPane.getSelectionStart()).getAttributes();
        alignButtons[alignIndexOf(StyleConstants.getAlignment(paragraph))].setSelected(true);
        spacingBox.setSelectedIndex(spacingIndex(StyleConstants.getLineSpacing(paragraph)));
        syncingToolbar = false;
    }

    /**
     * After a deletion, if the caret sits at the start of the page or a line, Swing forgets the formatting.
     * Put the formatting of the text that was just deleted (or of the line's first character) back into
     * the typing attributes, so the next character comes out the same and the toolbar stays lit.
     */
    private void restoreFormatAtLineStart() {
        if (loading || current == null || bodyPane.getSelectionStart() != bodyPane.getSelectionEnd()) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        int caret = bodyPane.getCaretPosition();
        boolean atLineStart = caret == 0 || caretAfterNewline(doc, caret);
        if (!atLineStart) {
            return;
        }
        AttributeSet source = lastFormat;
        if (doc.getLength() > caret) {
            // Text follows the caret on this line: use its formatting.
            source = doc.getCharacterElement(caret).getAttributes();
        }
        if (source != null) {
            MutableAttributeSet input = bodyPane.getInputAttributes();
            input.removeAttributes(new SimpleAttributeSet(input));
            input.addAttributes(characterAttributesOnly(source));
        }
    }

    /**
     * Typing at the start of a line, right after deleting back to it, comes out plain because Swing forgot the
     * formatting. If the new text has none and we remember what was there, give it that formatting.
     */
    private void carryFormatIntoTypedText(int offset, int length) {
        if (loading || current == null || lastFormat == null || length != 1) {
            return;
        }
        StyledDocument doc = bodyPane.getStyledDocument();
        if (offset < 0 || offset >= doc.getLength()) {
            return;
        }
        boolean atLineStart = offset == 0 || caretAfterNewline(doc, offset);
        if (!atLineStart) {
            return;
        }
        AttributeSet typed = doc.getCharacterElement(offset).getAttributes();
        boolean looksPlain = !StyleConstants.isBold(typed) && !StyleConstants.isItalic(typed)
                && !StyleConstants.isUnderline(typed) && !typed.isDefined(StyleConstants.Background);
        boolean hadFormat = StyleConstants.isBold(lastFormat) || StyleConstants.isItalic(lastFormat)
                || StyleConstants.isUnderline(lastFormat) || lastFormat.isDefined(StyleConstants.Background);
        if (looksPlain && hadFormat) {
            doc.setCharacterAttributes(offset, 1, characterAttributesOnly(lastFormat), false);
            // Keep going in the same style for the rest of the line.
            MutableAttributeSet input = bodyPane.getInputAttributes();
            input.addAttributes(characterAttributesOnly(lastFormat));
        }
    }

    private static boolean caretAfterNewline(StyledDocument doc, int caret) {
        try {
            return caret > 0 && doc.getText(caret - 1, 1).charAt(0) == '\n';
        } catch (BadLocationException e) {
            return false;
        }
    }

    /** Keeps only the character formatting (not paragraph settings or element names). */
    private static AttributeSet characterAttributesOnly(AttributeSet source) {
        SimpleAttributeSet result = new SimpleAttributeSet();
        Object[] keys = {StyleConstants.Bold, StyleConstants.Italic, StyleConstants.Underline,
                StyleConstants.FontFamily, StyleConstants.FontSize, StyleConstants.Background,
                StyleConstants.Foreground};
        for (Object key : keys) {
            if (source.isDefined(key)) {
                result.addAttribute(key, source.getAttribute(key));
            }
        }
        if (result.isDefined(StyleConstants.Background) && !result.isDefined(StyleConstants.Foreground)) {
            StyleConstants.setForeground(result, Color.BLACK);
        }
        return result;
    }

    /** Typing attributes without a highlight, so indent spaces don't get a coloured block. */
    private static AttributeSet characterAttributesNoHighlight(AttributeSet source) {
        SimpleAttributeSet result = new SimpleAttributeSet(characterAttributesOnly(source));
        result.removeAttribute(StyleConstants.Background);
        result.removeAttribute(StyleConstants.Foreground);
        return result;
    }

    private int highlightIndexOf(AttributeSet a) {
        if (!a.isDefined(StyleConstants.Background)) {
            return 0;
        }
        Color background = StyleConstants.getBackground(a);
        for (int i = 1; i < HIGHLIGHT_COLORS.length; i++) {
            if (HIGHLIGHT_COLORS[i].equals(background)) {
                return i;
            }
        }
        return 0;
    }

    private static int alignIndexOf(int alignment) {
        for (int i = 0; i < ALIGN_VALUES.length; i++) {
            if (ALIGN_VALUES[i] == alignment) {
                return i;
            }
        }
        return 0;
    }

    private void setFormatEnabled(boolean enabled) {
        boldButton.setEnabled(enabled);
        italicButton.setEnabled(enabled);
        underlineButton.setEnabled(enabled);
        familyBox.setEnabled(enabled);
        sizeBox.setEnabled(enabled);
        highlightBox.setEnabled(enabled);
        spacingBox.setEnabled(enabled);
        bulletButton.setEnabled(enabled);
        tableButton.setEnabled(enabled);
        for (JToggleButton b : alignButtons) {
            b.setEnabled(enabled);
        }
    }

    // ---- search ----

    private String selectedFilterCourse() {
        Object item = courseFilterBox.getSelectedItem();
        return item == null || ALL_COURSES.equals(item) ? null : (String) item;
    }

    /** Reloads a course dropdown from the app's current courses, keeping the selection (even if the course is gone). */
    private void fillCourses(JComboBox<String> box, String firstItem, String selected) {
        fillingCourses = true;
        try {
            box.removeAllItems();
            box.addItem(firstItem);
            List<String> codes = new ArrayList<>();
            List<String> known = courseSupplier.get();
            if (known != null) {
                codes.addAll(known);
            }
            if (selected != null && !codes.contains(selected)) {
                codes.add(selected);
            }
            codes.forEach(box::addItem);
            box.setSelectedItem(selected == null ? firstItem : selected);
        } finally {
            fillingCourses = false;
        }
    }

    /** Courses load after the panel is built, so refresh the list each time the dropdown opens. */
    private PopupMenuListener courseRefresher(JComboBox<String> box, String firstItem) {
        return new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                Object item = box.getSelectedItem();
                fillCourses(box, firstItem, item == null || firstItem.equals(item) ? null : (String) item);
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                // nothing to do
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                // nothing to do
            }
        };
    }

    private void runSearch(String query) {
        searchController.execute(new ArrayList<>(notes), query, selectedFilterCourse());
    }

    private boolean matchesFilter(Note note) {
        return visibleIds == null || visibleIds.contains(note.id);
    }

    private void refilter() {
        if (!searchField.getText().isBlank() || selectedFilterCourse() != null) {
            runSearch(searchField.getText());
        }
    }

    /** Rebuilds the page list from the notes that match the search, keeping the open page if it still matches. */
    private void refreshList() {
        Note keep = current;
        refreshingList = true;
        try {
            listModel.clear();
            for (Note n : notes) {
                if (matchesFilter(n) || n == keep) {
                    listModel.addElement(n);
                }
            }
            if (keep != null && listModel.contains(keep)) {
                list.setSelectedValue(keep, true);
            }
        } finally {
            refreshingList = false;
        }
        if (keep != null && !listModel.contains(keep)) {
            show(null);
        }
        updatePageCount();
    }

    private void updatePageCount() {
        pageCountLabel.setText(String.valueOf(listModel.size()));
    }

    private void refreshCurrentRow() {
        if (current == null) {
            return;
        }
        int idx = listModel.indexOf(current);
        if (idx >= 0) {
            refreshingList = true;
            try {
                listModel.set(idx, current);
            } finally {
                refreshingList = false;
            }
        }
    }

// ---- zoom ----

    private void setZoom(int index) {
        zoomIndex = Math.max(0, Math.min(ZOOM_STEPS.length - 1, index));
        zoom = ZOOM_STEPS[zoomIndex];
        styles.setZoom(zoom);
        zoomResetButton.setText(Math.round(zoom * 100) + "%");
        zoomOutButton.setEnabled(zoomIndex > 0);
        zoomInButton.setEnabled(zoomIndex < ZOOM_STEPS.length - 1);

        StyledDocument doc = bodyPane.getStyledDocument();
        boolean wasLoading = loading;
        loading = true;   // so this refresh isn't treated as an edit (no sync, no autosave)
        try {
            if (doc.getLength() > 0) {
                // An empty attribute change makes every text view re-read its font.
                doc.setCharacterAttributes(0, doc.getLength(), new SimpleAttributeSet(), false);
            }
        } finally {
            loading = wasLoading;
        }
        bodyPane.revalidate();
        bodyPane.repaint();
    }

    /** Scales every font the text pane draws, without touching the saved sizes. */
    private static final class ZoomStyleContext extends StyleContext {
        private float zoom = 1f;

        void setZoom(float zoom) {
            this.zoom = zoom;
        }

        @Override
        public Font getFont(AttributeSet attr) {
            Font font = super.getFont(attr);
            return zoom == 1f ? font : font.deriveFont(font.getSize2D() * zoom);
        }
    }

    // ---- pages ----

    private void addPage() {
        courseFilterBox.setSelectedIndex(0);
        searchField.setText("");
        Note note = new Note();
        notes.add(note);
        if (visibleIds != null) {
            visibleIds.add(note.id);
        }
        listModel.addElement(note);
        updatePageCount();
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
        autosaveTimer.stop();
        deleteController.execute(new ArrayList<>(notes), note.id);
    }

    private void show(Note note) {
        if (autosaveTimer.isRunning()) {
            autosaveTimer.stop();
            autosave();
        }
        current = note;
        lastFormat = null;   // don't carry the previous page's formatting into this one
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
        exportPdfButton.setEnabled(note != null);
        setFormatEnabled(note != null);
        fillCourses(noteCourseBox, NO_COURSE, note == null ? null : note.courseId);
        noteCourseBox.setEnabled(note != null);
        refreshToolbar();

    }

    private void loadInto(Note note) {
        StyledDocument doc = bodyPane.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());
            if (note != null) {
                if (note.runs != null && !note.runs.isEmpty()) {
                    int pos = 0;
                    for (NotepadRun run: note.runs) {
                        String text = run.text == null ? "" : run.text;
                        AttributeSet look;
                        if (run.table != null) {
                            SimpleAttributeSet component = new SimpleAttributeSet();
                            StyleConstants.setComponent(component, new TableBlock(run.table));
                            look = component;
                            text = " ";
                        } else {
                            look = attributesOf(run);
                        }
                        doc.insertString(doc.getLength(), text, look);
                        SimpleAttributeSet paragraph = new SimpleAttributeSet();
                        StyleConstants.setAlignment(paragraph, ALIGN_VALUES[alignNameIndex(run.align)]);
                        StyleConstants.setLineSpacing(paragraph, run.lineSpacing);
                        doc.setParagraphAttributes(pos, Math.max(text.length(), 1), paragraph, false);
                        pos += text.length();
                    }
                } else if (note.body != null && !note.body.isEmpty()) {
                    doc.insertString(0, note.body, attributesOf(new NotepadRun()));
                }
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }


        // New typing starts unformatted at the default size and font, not with the previous page's style.
        MutableAttributeSet input = bodyPane.getInputAttributes();
        input.removeAttributes(new SimpleAttributeSet(input));
        StyleConstants.setFontSize(input, DEFAULT_SIZE);
        StyleConstants.setFontFamily(input, FAMILIES[0]);
        bodyPane.setCaretPosition(0);
    }

    private static int spacingIndex(float spacing) {
        int best = 0;
        for (int i = 1; i < SPACING_VALUES.length; i++) {
            if (Math.abs(SPACING_VALUES[i] - spacing) < Math.abs(SPACING_VALUES[best] - spacing)) {
                best = i;
            }
        }
        return best;
    }

    private static int alignNameIndex(String name) {
        for (int i = 0; i < ALIGN_NAMES.length; i++) {
            if (ALIGN_NAMES[i].equals(name)) {
                return i;
            }
        }
        return 0;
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
        list.repaint();
    }

    private List<NotepadRun> extractRuns() {
        StyledDocument doc = bodyPane.getStyledDocument();
        List<NotepadRun> runs = new ArrayList<>();
        int length = doc.getLength();
        int pos = 0;
        try {
            while (pos < length) {
                Element element = doc.getCharacterElement(pos);
                int end = Math.min(element.getEndOffset(), length);
                AttributeSet a = element.getAttributes();
                NotepadRun run = new NotepadRun();
                run.text = doc.getText(pos, end - pos);
                Component embedded = StyleConstants.getComponent(a);
                if (embedded instanceof TableBlock block) {
                    run.table = block.rows();
                }
                run.bold = StyleConstants.isBold(a);
                run.italic = StyleConstants.isItalic(a);
                run.underline = StyleConstants.isUnderline(a);
                Object family = a.getAttribute(StyleConstants.FontFamily);
                Object size = a.getAttribute(StyleConstants.FontSize);
                run.family = family instanceof String ? (String) family : FAMILIES[0];
                run.size = size instanceof Integer ? (Integer) size : DEFAULT_SIZE;
                run.highlight = HIGHLIGHT_NAMES[highlightIndexOf(a)];
                AttributeSet paragraph = doc.getParagraphElement(pos).getAttributes();
                run.align = ALIGN_NAMES[alignIndexOf(StyleConstants.getAlignment(paragraph))];
                run.lineSpacing = StyleConstants.getLineSpacing(paragraph);
                runs.add(run);
                pos = end;
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        return runs;
    }

    private static AttributeSet attributesOf(NotepadRun run) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setBold(a, run.bold);
        StyleConstants.setItalic(a, run.italic);
        StyleConstants.setUnderline(a, run.underline);
        StyleConstants.setFontSize(a, run.size > 0 ? run.size : DEFAULT_SIZE);
        StyleConstants.setFontFamily(a, run.family != null ? run.family : FAMILIES[0]);
        for (int i = 1; i < HIGHLIGHT_NAMES.length; i++) {
            if (HIGHLIGHT_NAMES[i].equals(run.highlight)) {
                StyleConstants.setBackground(a, HIGHLIGHT_COLORS[i]);
                StyleConstants.setForeground(a, Color.BLACK);
            }
        }
        return a;
    }

    // ---- save and export ----

    private void save() {
        autosaveTimer.stop();
        saveController.execute(new ArrayList<>(notes), false);
    }

    private void autosave() {
        saveController.execute(new ArrayList<>(notes), true);
    }

    /** Called after every edit; saves once typing has paused. */
    private void markDirty() {
        if (loading || current == null) {
            return;
        }
        statusLabel.setText("Unsaved changes\u2026");
        autosaveTimer.restart();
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

    // ---- tables ----

    private void insertTable() {
        JSpinner rows = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
        JSpinner columns = new JSpinner(new SpinnerNumberModel(3, 1, 8, 1));
        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.add(new JLabel("Rows"));
        form.add(rows);
        form.add(new JLabel("Columns"));
        form.add(columns);
        if (JOptionPane.showConfirmDialog(this, form, "Insert table",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        List<List<String>> data = new ArrayList<>();
        for (int r = 0; r < (Integer) rows.getValue(); r++) {
            List<String> row = new ArrayList<>();
            for (int c = 0; c < (Integer) columns.getValue(); c++) {
                row.add("");
            }
            data.add(row);
        }

        StyledDocument doc = bodyPane.getStyledDocument();
        int caret = bodyPane.getSelectionStart();
        SimpleAttributeSet component = new SimpleAttributeSet();
        StyleConstants.setComponent(component, new TableBlock(data));
        try {
            // The table sits on its own line, with a fresh line below it to keep typing.
            if (caret > 0 && !caretAfterNewline(doc, caret)) {
                doc.insertString(caret, "\n", new SimpleAttributeSet());
                caret++;
            }
            doc.insertString(caret, " ", component);
            doc.insertString(caret + 1, "\n", new SimpleAttributeSet());
            bodyPane.setCaretPosition(caret + 2);
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        bodyPane.requestFocusInWindow();
    }

    private int offsetOf(TableBlock block) {
        StyledDocument doc = bodyPane.getStyledDocument();
        for (int pos = 0; pos < doc.getLength(); pos++) {
            if (StyleConstants.getComponent(doc.getCharacterElement(pos).getAttributes()) == block) {
                return pos;
            }
        }
        return -1;
    }

    /** Makes the text pane re-measure a table after its rows or columns changed. */
    private void relayout(TableBlock block) {
        SwingUtilities.invokeLater(() -> {
            int offset = offsetOf(block);
            if (offset >= 0) {
                bodyPane.getStyledDocument().setCharacterAttributes(offset, 1, new SimpleAttributeSet(), false);
            }
            bodyPane.revalidate();
            bodyPane.repaint();
        });
    }

    private void deleteTable(TableBlock block) {
        int offset = offsetOf(block);
        if (offset >= 0) {
            try {
                bodyPane.getStyledDocument().remove(offset, 1);
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** An editable grid that lives inside the text. Right-click it to add or remove rows and columns. */
    private final class TableBlock extends JPanel {
        private static final int COLUMN_WIDTH = 110;
        private final DefaultTableModel model;
        private final JTable table;

        TableBlock(List<List<String>> data) {
            super(new BorderLayout());
            int columns = Math.max(1, data.stream().mapToInt(List::size).max().orElse(1));
            model = new DefaultTableModel(0, columns);
            for (List<String> row : data) {
                Object[] cells = new Object[columns];
                for (int c = 0; c < columns; c++) {
                    cells[c] = c < row.size() && row.get(c) != null ? row.get(c) : "";
                }
                model.addRow(cells);
            }
            if (model.getRowCount() == 0) {
                Object[] blank = new Object[columns];
                java.util.Arrays.fill(blank, "");
                model.addRow(blank);
            }

            table = new JTable(model);
            table.setShowGrid(true);
            table.setShowHorizontalLines(true);
            table.setShowVerticalLines(true);
            table.setIntercellSpacing(new java.awt.Dimension(1, 1));

            table.setRowSelectionAllowed(false);
            table.setColumnSelectionAllowed(false);
// Draw every cell as unselected and unfocused, so no selection or focus colour (grey or black) can appear.
            table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    Component cell = super.getTableCellRendererComponent(t, value, false, false, row, column);
                    cell.setBackground(t.getBackground());
                    cell.setForeground(t.getForeground());
                    return cell;
                }
            });


            table.setFillsViewportHeight(true);

            table.setRowHeight(26);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            Color border = UIManager.getColor("Component.borderColor");
            table.setGridColor(border != null ? border : Color.GRAY);
            sizeColumns();
            setBorder(BorderFactory.createLineBorder(border != null ? border : Color.GRAY));
            add(table, BorderLayout.CENTER);

            model.addTableModelListener(e -> {
                syncNote();
                markDirty();
            });

            JPopupMenu menu = new JPopupMenu();
            addItem(menu, "Add row", () -> {
                Object[] blank = new Object[model.getColumnCount()];
                java.util.Arrays.fill(blank, "");
                model.addRow(blank);
                relayout(this);
            });
            addItem(menu, "Add column", () -> {
                model.addColumn("");
                for (int r = 0; r < model.getRowCount(); r++) {
                    model.setValueAt("", r, model.getColumnCount() - 1);
                }
                sizeColumns();
                relayout(this);
            });
            addItem(menu, "Remove last row", () -> {
                if (model.getRowCount() > 1) {
                    model.removeRow(model.getRowCount() - 1);
                    relayout(this);
                }
            });
            addItem(menu, "Remove last column", () -> {
                if (model.getColumnCount() > 1) {
                    model.setColumnCount(model.getColumnCount() - 1);
                    sizeColumns();
                    relayout(this);
                }
            });
            menu.addSeparator();
            addItem(menu, "Delete table", () -> deleteTable(this));
            table.setComponentPopupMenu(menu);

            addHierarchyListener(e -> {
                if (isShowing()) {
                    table.setSelectionBackground(table.getBackground());
                    table.setSelectionForeground(table.getForeground());
                    SwingUtilities.invokeLater(() -> {
                        table.revalidate();
                        table.repaint();
                    });
                }
            });
        }

        private void addItem(JPopupMenu menu, String label, Runnable action) {
            JMenuItem item = new JMenuItem(label);
            item.addActionListener(e -> action.run());
            menu.add(item);
        }

        private void sizeColumns() {
            int count = Math.max(1, table.getColumnModel().getColumnCount());
            int width = Math.min(COLUMN_WIDTH, (PAGE_WIDTH - 2 * PAGE_MARGIN - 4) / count);
            for (int c = 0; c < count; c++) {
                table.getColumnModel().getColumn(c).setPreferredWidth(width);
            }
        }

        List<List<String>> rows() {
            List<List<String>> result = new ArrayList<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                List<String> row = new ArrayList<>();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object value = model.getValueAt(r, c);
                    row.add(value == null ? "" : value.toString());
                }
                result.add(row);
            }
            return result;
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
                // Plain text fields have no attribute changes.
            }
        });
    }

    /** Renders each notepad page as a compact Canopy card with title, body preview, and course badge. */
    private final class NoteCellRenderer extends JPanel implements ListCellRenderer<Note> {

        private static final int ARC = 10;

        private final JLabel titleLabel = new JLabel();
        private final JLabel previewLabel = new JLabel();
        private final JLabel courseBadge = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color accent = UIManager.getColor("Component.accentColor");
                g2.setColor(accent != null
                        ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 32)
                        : new Color(128, 128, 128, 32));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        private final JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        private final Component badgeGap = Box.createVerticalStrut(5);
        private boolean selected;
        private boolean hovered;

        NoteCellRenderer() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

            titleLabel.putClientProperty("html.disable", Boolean.TRUE);
            titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            previewLabel.putClientProperty("html.disable", Boolean.TRUE);
            previewLabel.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            previewLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
            previewLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            courseBadge.putClientProperty("html.disable", Boolean.TRUE);
            courseBadge.putClientProperty(FlatClientProperties.STYLE_CLASS, "mini");
            courseBadge.putClientProperty(FlatClientProperties.STYLE,
                    "font: $semibold.font; foreground: $Component.accentColor");
            courseBadge.setOpaque(false);
            courseBadge.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));

            badgeRow.setOpaque(false);
            badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            badgeRow.add(courseBadge);

            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color base = UIManager.getColor("TextField.background");
                    if (base == null) {
                        base = getBackground();
                    }
                    Color accent = UIManager.getColor("Component.accentColor");
                    Color border = UIManager.getColor("Component.borderColor");
                    if (border == null) {
                        border = Color.GRAY;
                    }

                    Color fill = selected && accent != null ? blend(base, accent, 0.08f) : base;
                    g2.setColor(fill);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);

                    if (selected && accent != null) {
                        g2.setColor(accent);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, ARC, ARC);
                    } else {
                        g2.setColor(hovered && accent != null ? blend(border, accent, 0.45f) : border);
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
            card.add(titleLabel);
            card.add(Box.createVerticalStrut(3));
            card.add(previewLabel);
            card.add(badgeGap);
            card.add(badgeRow);
            add(card, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Note> jList, Note value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            selected = isSelected;
            hovered = !isSelected && index == hoveredListIndex;

            String title = value == null || value.title == null || value.title.isBlank() ? "Untitled" : value.title;
            titleLabel.setText(title);

            String snippet = firstLine(value == null ? null : value.body);
            previewLabel.setText(snippet.isEmpty() ? "Empty page" : snippet);

            boolean hasCourse = value != null && value.courseId != null && !value.courseId.isBlank();
            badgeGap.setVisible(hasCourse);
            badgeRow.setVisible(hasCourse);
            if (hasCourse) {
                courseBadge.setText(value.courseId);
            }
            return this;
        }

        private static String firstLine(String body) {
            if (body == null || body.isBlank()) {
                return "";
            }
            for (String line : body.split("\\R")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed;
                }
            }
            return "";
        }

        private static Color blend(Color c1, Color c2, float ratio) {
            float inv = 1f - ratio;
            return new Color(
                    Math.round(c1.getRed() * inv + c2.getRed() * ratio),
                    Math.round(c1.getGreen() * inv + c2.getGreen() * ratio),
                    Math.round(c1.getBlue() * inv + c2.getBlue() * ratio));
        }
    }

    /** FlowLayout that computes its preferred height across wrapped rows inside BorderLayout headers. */
    private static final class WrapLayout extends FlowLayout {

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public void layoutContainer(Container target) {
            super.layoutContainer(target);
            Component[] comps = target.getComponents();
            for (int i = 0; i < comps.length; i++) {
                if (comps[i] instanceof ToolbarDivider div) {
                    boolean samePrev = i > 0 && Math.abs(comps[i - 1].getY() - div.getY()) < 16;
                    boolean sameNext = i + 1 < comps.length && Math.abs(comps[i + 1].getY() - div.getY()) < 16;
                    div.setPainted(samePrev && sameNext);
                }
            }
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth <= 0) {
                    return super.preferredLayoutSize(target);
                }
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2);
                int width = 0;
                int height = insets.top + insets.bottom + getVgap() * 2;
                int rowWidth = 0;
                int rowHeight = 0;
                for (Component m : target.getComponents()) {
                    if (!m.isVisible()) {
                        continue;
                    }
                    Dimension d = m.getPreferredSize();
                    if (rowWidth > 0 && rowWidth + getHgap() + d.width > maxWidth) {
                        width = Math.max(width, rowWidth);
                        height += rowHeight + getVgap();
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth > 0) {
                        rowWidth += getHgap();
                    }
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                width = Math.max(width, rowWidth) + insets.left + insets.right + getHgap() * 2;
                height += rowHeight;
                return new Dimension(width, height);
            }
        }
    }
}
