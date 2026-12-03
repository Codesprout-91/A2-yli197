/**
 * Coordinates the person registry and park attraction model.
 *
 * <p>This facade is the application-facing API used by the interactive menu.
 * It keeps cross-reference rules, such as preventing deletion of a staff member
 * who still operates an attraction, in one place.</p>
 */
public class ParkManagementSystem {

    private final PersonRegistry people;
    private final Park park;

    /**
     * Creates an empty management system.
     *
     * @param parkName the park name
     */
    public ParkManagementSystem(String parkName) {
        this(new PersonRegistry(), new Park(parkName));
    }

    /**
     * Restores a system from already-created components.
     *
     * @param people the restored people registry
     * @param park the restored park
     */
    ParkManagementSystem(PersonRegistry people, Park park) {
        if (people == null || park == null) {
            throw new IllegalArgumentException("People registry and park are required.");
        }
        this.people = people;
        this.park = park;
    }

    /**
     * Returns the managed people registry.
     *
     * @return the registry used by this system
     */
    public PersonRegistry getPeople() {
        return people;
    }

    /**
     * Returns the managed park.
     *
     * @return the park model
     */
    public Park getPark() {
        return park;
    }

    /**
     * Creates a registered staff member.
     *
     * @param staff the staff member to add
     * @return true when the person is added
     */
    public boolean addStaff(Staff staff) {
        return people.addStaff(staff);
    }

    /**
     * Creates a registered visitor.
     *
     * @param visitor the visitor to add
     * @return true when the person is added
     */
    public boolean addVisitor(Visitor visitor) {
        return people.addVisitor(visitor);
    }

    /**
     * Reads any registered person by ID.
     *
     * @param id the person identifier
     * @return the matching person, or null
     */
    public Person findPerson(String id) {
        Person person = people.findPerson(id);
        if (person == null) {
            System.out.println("Person lookup: no person has ID " + id + ".");
        } else {
            System.out.println("Person lookup: ID " + id + " found " + person + ".");
        }
        return person;
    }

    /**
     * Updates a registered staff member in place.
     *
     * @param id the staff identifier
     * @param name the new name
     * @param age the new age
     * @param role the new role
     * @return true when the staff member is updated
     */
    public boolean updateStaff(String id, String name, int age, String role) {
        return people.updateStaff(id, name, age, role);
    }

    /**
     * Updates a registered visitor in place.
     *
     * @param id the visitor identifier
     * @param name the new name
     * @param age the new age
     * @param ticketType the new ticket type
     * @return true when the visitor is updated
     */
    public boolean updateVisitor(String id, String name, int age, String ticketType) {
        return people.updateVisitor(id, name, age, ticketType);
    }

    /**
     * Deletes staff only when no attraction still depends on the person.
     *
     * @param id the staff identifier
     * @return true when the person is deleted
     */
    public boolean deleteStaff(String id) {
        Staff staff = people.findStaff(id);
        if (staff == null) {
            System.out.println("Staff delete failed: no staff member has ID " + id + ".");
            return false;
        }
        if (park.isOperatorAssigned(staff)) {
            System.out.println("Staff delete refused: remove " + staff.getName()
                    + " from all attractions first.");
            return false;
        }
        return people.deleteStaff(id);
    }

    /**
     * Deletes a visitor only when no attraction queue or history depends on them.
     *
     * @param id the visitor identifier
     * @return true when the person is deleted
     */
    public boolean deleteVisitor(String id) {
        Visitor visitor = people.findVisitor(id);
        if (visitor == null) {
            System.out.println("Visitor delete failed: no visitor has ID " + id + ".");
            return false;
        }
        if (park.isVisitorReferenced(visitor)) {
            System.out.println("Visitor delete refused: " + visitor.getName()
                    + " appears in an attraction queue or history.");
            return false;
        }
        return people.deleteVisitor(id);
    }

    /**
     * Adds a new ride or show to the park.
     *
     * @param attraction the attraction to register
     * @return true when the attraction is added
     */
    public boolean addAttraction(Attraction attraction) {
        return park.registerAttraction(attraction);
    }

    /**
     * Updates an existing attraction.
     *
     * @param attractionId the attraction identifier
     * @param name the new name
     * @param batchSize the new batch size
     * @return true when the attraction is updated
     */
    public boolean updateAttraction(String attractionId, String name, int batchSize) {
        return park.updateAttraction(attractionId, name, batchSize);
    }

    /**
     * Deletes an existing attraction.
     *
     * @param attractionId the attraction identifier
     * @return true when the attraction is deleted
     */
    public boolean deleteAttraction(String attractionId) {
        return park.deleteAttraction(attractionId);
    }

    /**
     * Reads a registered attraction by ID.
     *
     * @param attractionId the attraction identifier
     * @return the matching attraction, or null
     */
    public Attraction findAttraction(String attractionId) {
        return park.findAttraction(attractionId);
    }

    /**
     * Assigns a registered staff member to a registered attraction.
     *
     * @param attractionId the attraction identifier
     * @param staffId the staff identifier
     * @return true when assignment succeeds
     */
    public boolean assignOperator(String attractionId, String staffId) {
        Attraction attraction = park.findAttraction(attractionId);
        Staff staff = people.findStaff(staffId);
        if (attraction == null || staff == null) {
            System.out.println("Operator assignment failed: attraction and staff must exist.");
            return false;
        }
        attraction.assignOperator(staff);
        return true;
    }

    /**
     * Removes the current operator from an attraction.
     *
     * @param attractionId the attraction identifier
     * @return true when an operator is removed
     */
    public boolean removeOperator(String attractionId) {
        Attraction attraction = park.findAttraction(attractionId);
        if (attraction == null || attraction.getOperator() == null) {
            System.out.println("Operator removal failed: attraction has no assigned operator.");
            return false;
        }
        attraction.removeOperator();
        return true;
    }

    /**
     * Adds a registered visitor to a registered attraction's waiting line.
     *
     * @param attractionId the attraction identifier
     * @param visitorId the visitor identifier
     * @return true when the visitor joins the queue
     */
    public boolean queueVisitor(String attractionId, String visitorId) {
        Attraction attraction = park.findAttraction(attractionId);
        Visitor visitor = people.findVisitor(visitorId);
        if (attraction == null || visitor == null) {
            System.out.println("Queue operation failed: attraction and visitor must exist.");
            return false;
        }
        attraction.addVisitorToQueue(visitor);
        return true;
    }

    /**
     * Runs one cycle for a registered attraction.
     *
     * @param attractionId the attraction identifier
     * @return true when the cycle completes
     */
    public boolean runAttractionCycle(String attractionId) {
        Attraction attraction = park.findAttraction(attractionId);
        if (attraction == null) {
            System.out.println("Cycle operation failed: attraction ID "
                    + attractionId + " does not exist.");
            return false;
        }
        return attraction.runCycle();
    }

    /**
     * Prints all people, attractions and park counts.
     */
    public void displaySystemReport() {
        System.out.println("System report for " + park.getName() + ":");
        System.out.println("Registered people=" + people.size());
        for (Person person : people.getAllPeople()) {
            System.out.println("  " + person);
        }
        park.displayAttractionReport();
    }
}
