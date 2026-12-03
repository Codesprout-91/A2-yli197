import java.util.Comparator;

/**
 * Orders visitors by name and uses ticket type to break equal-name ties.
 */
public class VisitorNameTicketComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then ticket type.
     *
     * @param first the first visitor
     * @param second the second visitor
     * @return the comparison result
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int nameComparison = first.getName().compareTo(second.getName());
        if (nameComparison != 0) {
            return nameComparison;
        }
        return first.getTicketType().compareTo(second.getTicketType());
    }
}
