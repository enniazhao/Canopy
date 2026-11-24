package csc207.g2.framework.login;

import com.formdev.flatlaf.FlatClientProperties;
import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.login.LoginViewModel;
import csc207.g2.adapters.login.LoginViewModel.ErrorField;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

/**
 * Login form. Delegates login actions to {@link LoginController} and highlights
 * specific invalid inputs based on {@link LoginViewModel}.
 */
public class LoginView extends JPanel {

    private static final int FIELD_WIDTH = 300;
    private static final int ERROR_MIN_HEIGHT = 36;

    public LoginView(LoginController controller,
                     LoginViewModel viewModel,
                     Runnable onOpenDesignSystem) {
        super(new GridBagLayout());

        JLabel title = new JLabel("Welcome to Canopy");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");
        JLabel subtitle = new JLabel("Log in with your Canvas URL and API key.");
        subtitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JTextField domainField = new JTextField(26);
        domainField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "q.utoronto.ca");
        domainField.setPreferredSize(new Dimension(FIELD_WIDTH, domainField.getPreferredSize().height));
        domainField.setMinimumSize(new Dimension(FIELD_WIDTH, domainField.getPreferredSize().height));

        JPasswordField apiKeyField = new JPasswordField(26);
        apiKeyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Paste your access token");
        apiKeyField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        apiKeyField.setPreferredSize(new Dimension(FIELD_WIDTH, apiKeyField.getPreferredSize().height));
        apiKeyField.setMinimumSize(new Dimension(FIELD_WIDTH, apiKeyField.getPreferredSize().height));

        JTextArea errorArea = createErrorArea();

        JButton loginButton = new JButton("Log in");
        loginButton.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");

        JButton designSystemButton = new JButton("View design system →");
        designSystemButton.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                FlatClientProperties.BUTTON_TYPE_BORDERLESS);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.insets = new Insets(0, 0, 4, 0);
        form.add(title, c);
        c.insets = new Insets(0, 0, 24, 0);
        form.add(subtitle, c);

        c.insets = new Insets(0, 0, 6, 0);
        form.add(fieldLabel("Canvas URL"), c);
        c.insets = new Insets(0, 0, 16, 0);
        form.add(domainField, c);

        c.insets = new Insets(0, 0, 6, 0);
        form.add(fieldLabel("API key"), c);
        c.insets = new Insets(0, 0, 10, 0);
        form.add(apiKeyField, c);

        c.insets = new Insets(0, 0, 12, 0);
        form.add(errorArea, c);

        c.insets = new Insets(0, 0, 12, 0);
        form.add(loginButton, c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(designSystemButton, c);

        add(form);

        ActionListener submit = e -> {
            if (controller != null) {
                controller.onLogin(
                        domainField.getText().strip(),
                        new String(apiKeyField.getPassword()).strip()
                );
            }
        };
        loginButton.addActionListener(submit);
        apiKeyField.addActionListener(submit);
        designSystemButton.addActionListener(e -> {
            if (onOpenDesignSystem != null) {
                onOpenDesignSystem.run();
            }
        });

        DocumentListener clearFieldError = new DocumentListener() {
            private void clear(DocumentEvent e) {
                if (e.getDocument() == domainField.getDocument()) {
                    clearOutline(domainField);
                } else if (e.getDocument() == apiKeyField.getDocument()) {
                    clearOutline(apiKeyField);
                }
                if (!hasAnyErrorOutline(domainField, apiKeyField)) {
                    setErrorText(errorArea, form, null);
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                clear(e);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clear(e);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clear(e);
            }
        };
        domainField.getDocument().addDocumentListener(clearFieldError);
        apiKeyField.getDocument().addDocumentListener(clearFieldError);

        if (viewModel != null) {
            viewModel.addPropertyChangeListener(evt -> {
                String err = viewModel.getErrorMessage();
                ErrorField field = viewModel.getErrorField();

                clearOutline(domainField);
                clearOutline(apiKeyField);

                switch (field) {
                    case DOMAIN -> setErrorOutline(domainField);
                    case API_KEY -> setErrorOutline(apiKeyField);
                    case BOTH -> {
                        setErrorOutline(domainField);
                        setErrorOutline(apiKeyField);
                    }
                    case NONE -> {
                    }
                }

                setErrorText(errorArea, form, err);
            });
        }
    }

    private static JTextArea createErrorArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder());

        Font baseFont = UIManager.getFont("Label.font");
        if (baseFont != null) {
            area.setFont(baseFont.deriveFont(Math.max(11f, baseFont.getSize2D() - 1f)));
        }
        Color errorColor = UIManager.getColor("Component.error.focusedBorderColor");
        if (errorColor != null) {
            area.setForeground(errorColor);
        }

        area.setMinimumSize(new Dimension(FIELD_WIDTH, ERROR_MIN_HEIGHT));
        area.setMaximumSize(new Dimension(FIELD_WIDTH, Integer.MAX_VALUE));
        area.setText("");
        return area;
    }

    private static void setErrorText(JTextArea errorArea, JPanel form, String message) {
        errorArea.setText(message != null ? message.strip() : "");
        errorArea.setSize(new Dimension(FIELD_WIDTH, Short.MAX_VALUE));
        errorArea.revalidate();
        errorArea.repaint();
        form.revalidate();
        form.repaint();
    }

    private static void setErrorOutline(JComponent component) {
        component.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
    }

    private static void clearOutline(JComponent component) {
        component.putClientProperty(FlatClientProperties.OUTLINE, null);
    }

    private static boolean hasAnyErrorOutline(JComponent first, JComponent second) {
        return FlatClientProperties.OUTLINE_ERROR.equals(first.getClientProperty(FlatClientProperties.OUTLINE))
                || FlatClientProperties.OUTLINE_ERROR.equals(second.getClientProperty(FlatClientProperties.OUTLINE));
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        return label;
    }
}