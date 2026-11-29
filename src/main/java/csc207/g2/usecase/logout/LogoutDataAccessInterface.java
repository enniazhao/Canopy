package csc207.g2.usecase.logout;

/** What logging out needs from configuration storage. */
public interface LogoutDataAccessInterface {

    /** Removes the saved credentials and reports whether that was persisted. */
    boolean clearConfig();
}
