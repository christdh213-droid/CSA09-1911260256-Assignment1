package healthcentre.model;

public interface QueueEligible {
    int URGENT_FROM = 100;

    int calculatePriority();

    default boolean isUrgent() { return calculatePriority() >= URGENT_FROM; }
}
