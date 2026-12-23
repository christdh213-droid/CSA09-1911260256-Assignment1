/** Anything that can wait in the queue. */
public interface QueueEligible {
    int URGENT_FROM = 100;                       // implicitly public static final

    int calculatePriority();

    /** Default method: one shared rule, so implementing classes need no extra code. */
    default boolean isUrgent() { return calculatePriority() >= URGENT_FROM; }
}
