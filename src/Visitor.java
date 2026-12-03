/**
 * Represents a park visitor who can be queued for and served by attractions.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    private String ticketType;

    /**
     * Creates a visitor with the default general ticket.
     *
     * @param id a digits-only identifier
     * @param name the visitor's name
     * @param age the visitor's age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "General");
    }

    /**
     * Creates a visitor with a specific ticket type.
     *
     * @param id a digits-only identifier
     * @param name the visitor's name
     * @param age the visitor's age
     * @param ticketType the visitor's ticket category
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = InputValidator.requireText(ticketType, "Ticket type");
    }

    /**
     * Returns the visitor's current ticket category.
     *
     * @return the ticket type
     */
    public synchronized String getTicketType() {
        return ticketType;
    }

    /**
     * Updates the visitor's mutable personal and ticket information.
     *
     * @param newName the new name
     * @param newAge the new age
     * @param newTicketType the new ticket type
     */
    public synchronized void updateDetails(String newName, int newAge, String newTicketType) {
        updateCoreDetails(newName, newAge);
        ticketType = InputValidator.requireText(newTicketType, "Ticket type");
        System.out.println("Visitor updated: " + this);
    }

    /**
     * Orders visitors by age, then by identifier when ages match.
     *
     * @param other the visitor to compare
     * @return a negative number, zero, or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        int ageComparison = Integer.compare(getAge(), other.getAge());
        if (ageComparison != 0) {
            return ageComparison;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Visitor identity is based on the numeric person identifier.
     *
     * @param object the object to compare
     * @return true when both objects represent the same visitor
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) object;
        return getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Visitor[" + commonDetails() + ", ticket=" + ticketType + "]";
    }
}
