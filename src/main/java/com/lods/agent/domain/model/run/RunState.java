package com.lods.agent.domain.model.run;

import java.util.EnumSet;
import java.util.Set;

public enum RunState {
    ACCEPTED,
    PREPARING,
    ROUTING,
    RUNNING_MODEL,
    RUNNING_TOOLS,
    WAITING_USER,
    COMPLETED,
    FAILED,
    CANCELLED,
    INTERRUPTED;

    private static final Set<RunState> TERMINAL =
            EnumSet.of(COMPLETED, FAILED, CANCELLED, INTERRUPTED);
    private static final Set<RunState> LEASED =
            EnumSet.of(ACCEPTED, PREPARING, ROUTING, RUNNING_MODEL, RUNNING_TOOLS);

    public boolean terminal() {
        return TERMINAL.contains(this);
    }

    public boolean holdsLease() {
        return LEASED.contains(this);
    }

    public boolean active() {
        return !terminal();
    }
}
