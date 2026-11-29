package csc207.g2.adapters.sync;

import csc207.g2.adapters.dashboard.DashboardViewModel;
import csc207.g2.adapters.tasks.TaskDetailData;
import csc207.g2.adapters.tasks.TaskRowData;
import csc207.g2.entities.Assignment;
import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Course;
import csc207.g2.usecase.sync.SyncCoursesOutputData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncPresenterTest {

    @Test
    void sidebarAndTaskRowsUseTheSameCourseCode() {
        Course course = new Course(1, "CSC207H1 F LEC0101", "Software Design");
        Course unnamed = new Course(2, null, null);
        Assignment assignment = new Assignment();
        assignment.setId(10);
        assignment.setName("Lab 1");
        AssignmentGroup group = new AssignmentGroup("Labs", null, 10, null, List.of(assignment));
        DashboardViewModel viewModel = new DashboardViewModel();

        new SyncPresenter(viewModel).prepareSuccessView(new SyncCoursesOutputData(
                List.of(course, unnamed), Map.of(1, List.of(group)), Map.of(), List.of(unnamed)));

        assertEquals(List.of("CSC207", "Course 2"), viewModel.getCourses());
        TaskRowData row = viewModel.getTaskRows().get(0);
        assertEquals("CSC207", row.courseCode());
        assertTrue(row.canvasAssignment());
        assertEquals("Couldn't load assignments for Course 2", viewModel.getErrorMessage());
    }

    @Test
    void customTaskWithACourseIsNotTreatedAsACanvasAssignment() {
        TaskDetailData detail = TaskDetailData.from(
                new TaskRowData("task-1", "Review notes", "CSC207", null, 0, false, false, false));

        assertFalse(detail.isCanvasAssignment());
        assertEquals(null, detail.htmlUrl());
        assertEquals(null, detail.pointsPossible());
    }
}
