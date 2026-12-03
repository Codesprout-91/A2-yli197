/**
 * Represents a park employee who can operate attractions and perform inspections.
 */
public class Staff extends Person {

    private String role;

    /**
     * Creates a staff member with a default attendant role.
     *
     * @param id a digits-only identifier
     * @param name the staff member's name
     * @param age the staff member's age
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attendant");
    }

    /**
     * Creates a staff member with a specific role.
     *
     * @param id a digits-only identifier
     * @param name the staff member's name
     * @param age the staff member's age
     * @param role the staff member's park role
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = InputValidator.requireText(role, "Staff role");
    }

    /**
     * Returns the staff member's current role.
     *
     * @return the staff role
     */
    public synchronized String getRole() {
        return role;
    }

    /**
     * Updates the staff member's mutable personal and role information.
     *
     * @param newName the new name
     * @param newAge the new age
     * @param newRole the new staff role
     */
    public synchronized void updateDetails(String newName, int newAge, String newRole) {
        updateCoreDetails(newName, newAge);
        role = InputValidator.requireText(newRole, "Staff role");
        System.out.println("Staff updated: " + this);
    }

    /**
     * Begins an inspection and leaves the target closed until it is finished.
     *
     * @param item the inspectable target
     */
    public void startInspection(Inspectable item) {
        if (item == null) {
            System.out.println("Inspection refused: no target was supplied.");
            return;
        }
        try {
            item.startInspection(getName());
        } catch (IllegalStateException exception) {
            System.out.println("Inspection refused by " + getName() + ": "
                    + exception.getMessage());
        }
    }

    /**
     * Completes an inspection and records its outcome.
     *
     * @param item the inspectable target
     * @param result the inspection outcome
     */
    public void finishInspection(Inspectable item, String result) {
        if (item == null) {
            System.out.println("Inspection completion refused: no target was supplied.");
            return;
        }
        try {
            item.finishInspection(result);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Inspection completion failed for " + getName() + ": "
                    + exception.getMessage());
        }
    }

    /**
     * Performs a complete inspection through the shared inspection contract.
     *
     * @param item the inspectable target
     * @param result the inspection outcome
     * @return true when the inspection completed
     */
    public boolean performInspection(Inspectable item, String result) {
        if (item == null) {
            System.out.println("Inspection refused: no target was supplied.");
            return false;
        }

        try {
            // Validate before closing the target so a blank result cannot leave it stuck.
            InputValidator.requireText(result, "Inspection result");
            item.startInspection(getName());
            System.out.println("Inspection in progress: " + item.getInspectionTargetName()
                    + " is closed while " + getName() + " checks it.");
            item.finishInspection(result);
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Inspection failed for " + getName() + ": "
                    + exception.getMessage());
            return false;
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Staff)) {
            return false;
        }
        Staff other = (Staff) object;
        return getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Staff[" + commonDetails() + ", role=" + role + "]";
    }
}
