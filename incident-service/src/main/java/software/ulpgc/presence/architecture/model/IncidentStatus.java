package software.ulpgc.presence.architecture.model;


public enum IncidentStatus {
    PENDING_JUSTIFICATION, PENDING_REVIEW, ACCEPTED, REJECTED, CANCELLED;

    public boolean canBecome(IncidentStatus next){
        return switch (this) {
            case PENDING_JUSTIFICATION -> PENDING_REVIEW == next || CANCELLED == next;
            case PENDING_REVIEW -> ACCEPTED ==  next || REJECTED == next || CANCELLED == next;
            case ACCEPTED, REJECTED -> CANCELLED == next;
            case CANCELLED -> PENDING_JUSTIFICATION == next;
        };
    }
}
