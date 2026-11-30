package csc207.g2.entities;
// config file, aka setting file

import lombok.Data;

@Data public class Configuration {

    private String apiKey;
    private String canvasDomain;
    private OverdueCutoff overdueCutoff = OverdueCutoff.DEFAULT;

    /** Returns the saved overdue cutoff, defaulting to one month when unset. */
    public OverdueCutoff effectiveOverdueCutoff() {
        return overdueCutoff != null ? overdueCutoff : OverdueCutoff.DEFAULT;
    }

}
