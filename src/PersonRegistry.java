import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores staff and visitors as one managed collection of park people.
 *
 * <p>Staff and visitor identifiers share one namespace so the same numeric ID
 * cannot refer to two different people in the system.</p>
 */
public class PersonRegistry {

    private static final Comparator<Person> PERSON_ID_ORDER =
            new Comparator<Person>() {
                @Override
                public int compare(Person first, Person second) {
                    return first.getId().compareTo(second.getId());
                }
            };

    private final Map<String, Person> peopleById;

    /**
     * Creates an empty person registry.
     */
    public PersonRegistry() {
        peopleById = new HashMap<>();
    }

    /**
     * Adds a staff member to the system.
     *
     * @param staff the staff member to add
     * @return true when the staff member is added
     */
    public synchronized boolean addStaff(Staff staff) {
        return addPerson(staff, "staff");
    }

    /**
     * Adds a visitor to the system.
     *
     * @param visitor the visitor to add
     * @return true when the visitor is added
     */
    public synchronized boolean addVisitor(Visitor visitor) {
        return addPerson(visitor, "visitor");
    }

    /**
     * Finds any person by ID.
     *
     * @param id the person identifier
     * @return the matching person, or null
     */
    public synchronized Person findPerson(String id) {
        return peopleById.get(id);
    }

    /**
     * Finds a staff member by ID.
     *
     * @param id the staff identifier
     * @return the staff member, or null when the ID is missing or not staff
     */
    public synchronized Staff findStaff(String id) {
        Person person = peopleById.get(id);
        return person instanceof Staff ? (Staff) person : null;
    }

    /**
     * Finds a visitor by ID.
     *
     * @param id the visitor identifier
     * @return the visitor, or null when the ID is missing or not a visitor
     */
    public synchronized Visitor findVisitor(String id) {
        Person person = peopleById.get(id);
        return person instanceof Visitor ? (Visitor) person : null;
    }

    /**
     * Updates a staff member in place so attraction references remain valid.
     *
     * @param id the staff identifier
     * @param name the new name
     * @param age the new age
     * @param role the new role
     * @return true when the staff member is updated
     */
    public synchronized boolean updateStaff(String id, String name, int age, String role) {
        Staff staff = findStaff(id);
        if (staff == null) {
            System.out.println("Staff update failed: no staff member has ID " + id + ".");
            return false;
        }
        staff.updateDetails(name, age, role);
        return true;
    }

    /**
     * Updates a visitor in place so queue and history references remain valid.
     *
     * @param id the visitor identifier
     * @param name the new name
     * @param age the new age
     * @param ticketType the new ticket type
     * @return true when the visitor is updated
     */
    public synchronized boolean updateVisitor(String id, String name, int age,
                                              String ticketType) {
        Visitor visitor = findVisitor(id);
        if (visitor == null) {
            System.out.println("Visitor update failed: no visitor has ID " + id + ".");
            return false;
        }
        visitor.updateDetails(name, age, ticketType);
        return true;
    }

    /**
     * Deletes a staff member from the registry.
     *
     * @param id the staff identifier
     * @return true when a staff member is deleted
     */
    public synchronized boolean deleteStaff(String id) {
        if (findStaff(id) == null) {
            System.out.println("Staff delete failed: no staff member has ID " + id + ".");
            return false;
        }
        peopleById.remove(id);
        System.out.println("Staff deleted: ID " + id + ".");
        return true;
    }

    /**
     * Deletes a visitor from the registry.
     *
     * @param id the visitor identifier
     * @return true when a visitor is deleted
     */
    public synchronized boolean deleteVisitor(String id) {
        if (findVisitor(id) == null) {
            System.out.println("Visitor delete failed: no visitor has ID " + id + ".");
            return false;
        }
        peopleById.remove(id);
        System.out.println("Visitor deleted: ID " + id + ".");
        return true;
    }

    /**
     * Returns all registered people in ID order.
     *
     * @return a defensive list copy
     */
    public synchronized List<Person> getAllPeople() {
        List<Person> people = new ArrayList<>(peopleById.values());
        Collections.sort(people, PERSON_ID_ORDER);
        return people;
    }

    /**
     * Returns all staff in ID order.
     *
     * @return a defensive list copy
     */
    public synchronized List<Staff> getAllStaff() {
        List<Staff> staff = new ArrayList<>();
        for (Person person : getAllPeople()) {
            if (person instanceof Staff) {
                staff.add((Staff) person);
            }
        }
        return staff;
    }

    /**
     * Returns all visitors in ID order.
     *
     * @return a defensive list copy
     */
    public synchronized List<Visitor> getAllVisitors() {
        List<Visitor> visitors = new ArrayList<>();
        for (Person person : getAllPeople()) {
            if (person instanceof Visitor) {
                visitors.add((Visitor) person);
            }
        }
        return visitors;
    }

    /**
     * Returns the total number of registered people.
     *
     * @return the number of staff and visitors
     */
    public synchronized int size() {
        return peopleById.size();
    }

    private boolean addPerson(Person person, String typeName) {
        if (person == null) {
            System.out.println("Person add failed: " + typeName + " cannot be null.");
            return false;
        }
        if (peopleById.containsKey(person.getId())) {
            System.out.println("Person add failed: ID " + person.getId()
                    + " already belongs to " + peopleById.get(person.getId()).getName() + ".");
            return false;
        }
        peopleById.put(person.getId(), person);
        System.out.println("Person added: " + person);
        return true;
    }
}
