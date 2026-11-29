package csc207.g2.usecase.login;

import csc207.g2.entities.Configuration;

/** Checks whether Canvas accepts a set of credentials. */
public interface CredentialsValidatorInterface {
    boolean validateCredentials(Configuration config);
}
