package csc207.g2.usecase.logout;

/** What logging out needs from the local cache of Canvas data. */
public interface LogoutCacheDataAccessInterface {

    /** Removes the cached Canvas data and reports whether that worked. */
    boolean clearSnapshot();
}
