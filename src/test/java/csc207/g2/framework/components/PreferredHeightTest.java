package csc207.g2.framework.components;

import org.junit.jupiter.api.Test;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreferredHeightTest {

    @Test
    void capKeepsThePreferredHeightAndGivenWidth() {
        JPanel row = rowWith(new JLabel("Due tomorrow"));

        PreferredHeight.cap(row, 300);

        assertEquals(300, row.getMaximumSize().width);
        assertEquals(row.getPreferredSize().height, row.getMaximumSize().height);
    }

    @Test
    void refreshGrowsNestedCapsAfterTheTextGetsBigger() {
        JLabel label = new JLabel("Assignment 1");
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        JPanel row = PreferredHeight.cap(rowWith(label));
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(row);
        card.add(new JLabel("Course"));
        PreferredHeight.cap(card);
        int rowBefore = row.getMaximumSize().height;
        int cardBefore = card.getMaximumSize().height;

        label.setFont(label.getFont().deriveFont(24f));
        PreferredHeight.refresh(card);

        assertTrue(row.getMaximumSize().height > rowBefore);
        assertTrue(card.getMaximumSize().height > cardBefore);
        assertEquals(row.getPreferredSize().height, row.getMaximumSize().height);
        assertEquals(card.getPreferredSize().height, card.getMaximumSize().height);
        assertEquals(Integer.MAX_VALUE, card.getMaximumSize().width);
    }

    private static JPanel rowWith(JLabel label) {
        JPanel row = new JPanel(new BorderLayout());
        row.add(label, BorderLayout.CENTER);
        return row;
    }
}
