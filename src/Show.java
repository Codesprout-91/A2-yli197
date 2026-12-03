/**
 * An attraction that performs even when nobody is waiting.
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id a digits-only identifier
     * @param name the show name
     * @param batchSize the maximum audience admitted per performance
     */
    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        return true;
    }

    @Override
    protected String getRefusalReason() {
        return "a show only requires an operator.";
    }

    @Override
    protected String getKindLabel() {
        return "Show";
    }
}
