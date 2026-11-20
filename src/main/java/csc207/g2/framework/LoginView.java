package csc207.g2.framework;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.function.BiConsumer;

/**
 * Login form. It only collects input; whoever creates it decides what logging in does.
 */
public class LoginView extends JPanel {

    /**
     * @param onLogin            called with the Canvas URL and API key when the user logs in
     * @param onOpenDesignSystem called when the user opens the design system page
     */
    public LoginView(BiConsumer<String, String> onLogin, Runnable onOpenDesignSystem) {
        super(new GridBagLayout());

        JLabel title = new JLabel("Welcome to Canopy");
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");
        JLabel subtitle = new JLabel("Log in with your Canvas URL and API key.");
        subtitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JTextField domainField = new JTextField(26);
        domainField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "q.utoronto.ca");
        JPasswordField apiKeyField = new JPasswordField(26);
        apiKeyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Paste your access token");
        apiKeyField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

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
        c.insets = new Insets(0, 0, 24, 0);
        form.add(apiKeyField, c);

        c.insets = new Insets(0, 0, 12, 0);
        form.add(loginButton, c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(designSystemButton, c);

        add(form);

        ActionListener submit = e ->
                onLogin.accept(domainField.getText().strip(), new String(apiKeyField.getPassword()).strip());
        loginButton.addActionListener(submit);
        apiKeyField.addActionListener(submit);
        designSystemButton.addActionListener(e -> onOpenDesignSystem.run());
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
        return label;
    }
}
