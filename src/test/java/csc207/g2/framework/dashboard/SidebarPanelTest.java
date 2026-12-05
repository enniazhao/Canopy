package csc207.g2.framework.dashboard;

import csc207.g2.adapters.dashboard.CourseGroup;
import csc207.g2.adapters.dashboard.TaskFilter;
import csc207.g2.framework.storage.JsonCourseGroupDataAccess;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SidebarPanelTest {
    private static final String CSC207 = "CSC207";
    private static final String STA302 = "STA302";

    @TempDir
    Path tempDir;

    @Test
    void unchangedGroupsReturnFalseWithoutSaving() throws Exception {
        Path file = tempDir.resolve("course-groups.json");
        AtomicInteger refreshes = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filter -> { }, refreshes::incrementAndGet);
            assertFalse(sidebar.moveCourses(List.of(CSC207, STA302), CourseGroup.ACTIVE));
            assertFalse(Files.exists(file));
            assertEquals(0, refreshes.get());
        });
    }

    @Test
    void failedSaveKeepsCourseGroupsAndCurrentFilter() throws Exception {
        Path file = tempDir.resolve("missing-directory").resolve("course-groups.json");
        List<TaskFilter> filters = new ArrayList<>();
        AtomicInteger refreshes = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filters::add, refreshes::incrementAndGet);
            sidebar.selectCourse(CSC207);

            assertFalse(sidebar.moveCourses(List.of(CSC207, STA302), CourseGroup.ARCHIVED));
            assertEquals(CourseGroup.ACTIVE, sidebar.groupOf(CSC207));
            assertEquals(CourseGroup.ACTIVE, sidebar.groupOf(STA302));
            assertEquals(List.of(new TaskFilter(TaskFilter.Kind.COURSE, CSC207)), filters);
            assertEquals(0, refreshes.get());
        });
    }

    @Test
    void archivingOpenCourseReturnsToTodoAfterSaving() throws Exception {
        Path file = tempDir.resolve("course-groups.json");
        List<TaskFilter> filters = new ArrayList<>();
        JsonCourseGroupDataAccess storage = new JsonCourseGroupDataAccess(file);

        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filter -> {
                if (filter.kind() == TaskFilter.Kind.TODO) {
                    assertEquals(Map.of(CSC207, CourseGroup.ARCHIVED), storage.load());
                }
                filters.add(filter);
            }, () -> { });
            sidebar.selectCourse(CSC207);

            assertTrue(sidebar.moveCourses(List.of(CSC207), CourseGroup.ARCHIVED));
            assertEquals(CourseGroup.ARCHIVED, sidebar.groupOf(CSC207));
            assertEquals(List.of(new TaskFilter(TaskFilter.Kind.COURSE, CSC207),
                    TaskFilter.of(TaskFilter.Kind.TODO)), filters);
        });
    }

    @Test
    void courseManagerMovesSelectedCoursesBetweenAllThreeGroups() throws Exception {
        Path file = tempDir.resolve("course-groups.json");
        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filter -> { }, () -> { });
            JPanel manager = sidebar.buildCourseManager();

            moveFromSection((JPanel) manager.getComponent(0), CourseGroup.MISC, CSC207, STA302);
            assertEquals(CourseGroup.MISC, sidebar.groupOf(CSC207));
            assertEquals(CourseGroup.MISC, sidebar.groupOf(STA302));

            moveFromSection((JPanel) manager.getComponent(1), CourseGroup.ARCHIVED, CSC207);
            assertEquals(CourseGroup.ARCHIVED, sidebar.groupOf(CSC207));
            assertEquals(CourseGroup.MISC, sidebar.groupOf(STA302));

            moveFromSection((JPanel) manager.getComponent(2), CourseGroup.ACTIVE, CSC207);
            assertEquals(Map.of(CSC207, CourseGroup.ACTIVE, STA302, CourseGroup.MISC),
                    new JsonCourseGroupDataAccess(file).load());
        });
    }

    @Test
    void coursesFollowTheirDefaultSectionUntilTheUserMovesThem() throws Exception {
        Path file = tempDir.resolve("course-groups.json");
        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filter -> { }, () -> { });
            sidebar.setDefaultGroups(Map.of(STA302, CourseGroup.ARCHIVED));
            sidebar.setCourses(List.of(CSC207, STA302));

            assertEquals(CourseGroup.ACTIVE, sidebar.groupOf(CSC207));
            assertEquals(CourseGroup.ARCHIVED, sidebar.groupOf(STA302));

            assertTrue(sidebar.moveCourses(List.of(STA302), CourseGroup.ACTIVE));
            sidebar.setDefaultGroups(Map.of(STA302, CourseGroup.ARCHIVED));
            assertEquals(CourseGroup.ACTIVE, sidebar.groupOf(STA302));
            assertEquals(Map.of(STA302, CourseGroup.ACTIVE), new JsonCourseGroupDataAccess(file).load());
        });
    }

    @Test
    void personalTasksAreNeverFiledUnderACourseSection() throws Exception {
        Path file = tempDir.resolve("course-groups.json");
        // An older version let "Personal Tasks" be archived like a course.
        new JsonCourseGroupDataAccess(file).save(Map.of(SidebarPanel.PERSONAL, CourseGroup.ARCHIVED));
        SwingUtilities.invokeAndWait(() -> {
            SidebarPanel sidebar = sidebar(file, filter -> { }, () -> { });
            assertEquals(CourseGroup.ACTIVE, sidebar.groupOf(SidebarPanel.PERSONAL));
        });
    }

    private static void moveFromSection(JPanel section, CourseGroup destination, String... codes) {
        for (String code : codes) {
            components(section).filter(JCheckBox.class::isInstance).map(JCheckBox.class::cast)
                    .filter(checkbox -> code.equals(checkbox.getText()))
                    .findFirst().orElseThrow().doClick();
        }
        JComboBox<?> destinations = (JComboBox<?>) components(section)
                .filter(JComboBox.class::isInstance).findFirst().orElseThrow();
        destinations.setSelectedItem(destination);
        components(section).filter(JButton.class::isInstance).map(JButton.class::cast)
                .filter(button -> "Move selected".equals(button.getText()))
                .findFirst().orElseThrow().doClick();
    }

    private static Stream<Component> components(Container parent) {
        return Arrays.stream(parent.getComponents()).flatMap(child -> child instanceof Container container
                ? Stream.concat(Stream.of(child), components(container)) : Stream.of(child));
    }

    private static SidebarPanel sidebar(Path file, Consumer<TaskFilter> onFilter, Runnable onGroupsChanged) {
        SidebarPanel sidebar = new SidebarPanel(onFilter, () -> { }, () -> { }, () -> { }, () -> { },
                () -> { }, () -> { }, onGroupsChanged, new JsonCourseGroupDataAccess(file));
        sidebar.setCourses(List.of(CSC207, STA302));
        return sidebar;
    }
}
