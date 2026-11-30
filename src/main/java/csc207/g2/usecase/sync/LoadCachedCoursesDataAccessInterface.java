package csc207.g2.usecase.sync;

import java.util.Optional;

/** What showing cached courses needs from the local cache of Canvas data. */
public interface LoadCachedCoursesDataAccessInterface {

    /** Returns the Canvas data saved by the last sync, or empty if there is none that can be read. */
    Optional<CanvasSnapshot> loadSnapshot();
}
