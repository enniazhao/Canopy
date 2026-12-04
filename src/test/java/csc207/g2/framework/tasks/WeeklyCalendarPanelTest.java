package csc207.g2.framework.tasks;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import csc207.g2.adapters.tasks.TaskRowData;
import javax.swing.JButton;
import javax.swing.JToggleButton;
import javax.swing.JProgressBar;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeeklyCalendarPanelTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2025-01-01T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void displaysMondayThroughSundayAcrossNewYear() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            WeeklyCalendarPanel calendar =
                    new WeeklyCalendarPanel(CLOCK, List::of, task -> { });

            LocalDate expectedMonday = LocalDate.of(2024, 12, 30);
            DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, MMM d");
            List<String> expectedDays = IntStream.range(0, 7)
                    .mapToObj(day -> expectedMonday.plusDays(day).format(format))
                    .toList();

            BorderLayout layout = (BorderLayout) calendar.getLayout();
            JScrollPane days = (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
            List<String> displayedDays = componentsIn(days.getViewport())
                    .filter(JLabel.class::isInstance)
                    .map(JLabel.class::cast)
                    .map(JLabel::getText)
                    .toList();

            assertEquals(expectedDays, displayedDays);
        });
    }

    @Test
    void separatesSundayNightFromMondayMorning() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            TaskRowData sunday = personalTask("Sunday task", "2025-01-05T23:59");
            TaskRowData monday = personalTask("Monday task", "2025-01-06T00:00");
            WeeklyCalendarPanel calendar =
                    new WeeklyCalendarPanel(CLOCK, () -> List.of(sunday, monday), task -> { });

            assertEquals(List.of("Sunday task"), taskTitles(calendar));

            clickButton(calendar, "Next ›");

            assertEquals(List.of("Monday task"), taskTitles(calendar));
        });
    }

    @Test
    void todayReturnsToCurrentWeek() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            TaskRowData task = personalTask("This week's task", "2025-01-03T10:00");
            WeeklyCalendarPanel calendar =
                    new WeeklyCalendarPanel(CLOCK, () -> List.of(task), selected -> { });

            clickButton(calendar, "Next ›");
            assertEquals(List.of(), taskTitles(calendar));

            clickButton(calendar, "Today");
            assertEquals(List.of("This week's task"), taskTitles(calendar));
        });
    }

    @Test
    void reopenedCanvasAssignmentAppearsAndDoesNotCountAsDone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            TaskRowData task = new TaskRowData("42", "Submitted report", "WRR300",
                    LocalDateTime.parse("2025-01-03T10:00"), 10,
                    false, true, false, true, "", null, null);
            WeeklyCalendarPanel calendar = new WeeklyCalendarPanel(CLOCK,
                    () -> List.of(task.withCompletion(false, true)), selected -> { });

            assertEquals(List.of("Submitted report"), taskTitles(calendar));
            JProgressBar progress = componentsIn(calendar.progressComponent())
                    .filter(JProgressBar.class::isInstance)
                    .map(JProgressBar.class::cast)
                    .findFirst().orElseThrow();
            assertEquals(1, progress.getMaximum());
            assertEquals(0, progress.getValue());
        });
    }

    private static TaskRowData personalTask(String title, String dueAt) {
        return new TaskRowData(title, title, null, LocalDateTime.parse(dueAt),
                0, false, false, false, false, "", null, null);
    }

    private static List<String> taskTitles(WeeklyCalendarPanel calendar) {
        return componentsIn(calendar)
                .filter(JToggleButton.class::isInstance)
                .map(JToggleButton.class::cast)
                .map(JToggleButton::getText)
                .toList();
    }

    private static void clickButton(WeeklyCalendarPanel calendar, String text) {
        componentsIn(calendar)
                .filter(JButton.class::isInstance)
                .map(JButton.class::cast)
                .filter(button -> text.equals(button.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing button: " + text))
                .doClick();
    }

    private static Stream<Component> componentsIn(Container parent) {
        return Arrays.stream(parent.getComponents()).flatMap(component -> {
            if (component instanceof Container container) {
                return Stream.concat(Stream.of(component), componentsIn(container));
            }
            return Stream.of(component);
        });
    }
}
