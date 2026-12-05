package csc207.g2.usecase.ai;

/** Input describing the assignment or task to break into study subtasks. */
public record GenerateBreakdownInputData(String title,
                                         String courseCode,
                                         String description,
                                         String dueDate,
                                         Double pointsPossible,
                                         double weightPercent) {
}
