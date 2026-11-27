package csc207.g2.usecase.sync;

import csc207.g2.entities.Course;
import csc207.g2.entities.TaskFilter.Kind;

import java.util.List;
import java.util.Map;

public record SyncCoursesOutputData(List<String> courses,
                                    Map<Kind, Integer> counts) { }