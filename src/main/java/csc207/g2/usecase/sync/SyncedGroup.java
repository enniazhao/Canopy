package csc207.g2.usecase.sync;

import java.util.List;

public record SyncedGroup(String name, double weightPercent, List<SyncedAssignment> assignments) { }
