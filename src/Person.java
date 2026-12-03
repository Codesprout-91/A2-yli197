/**
 * Stores the information shared by staff and visitors.
 */
public abstract class Person {

    private final String id;
    private String name;
    private int age;

    /**
     * Creates a person with a validated identity.
     *
     * @param id a digits-only identifier
     * @param name the person's name
     * @param age the person's age
     */
    protected Person(String id, String name, int age) {
        this.id = InputValidator.requireNumericId(id, "Person ID");
        this.name = InputValidator.requireText(name, "Person name");
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Person age must be between 0 and 130.");
        }
        this.age = age;
    }

    /**
     * Returns the immutable person identifier.
     *
     * @return the numeric identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the current person name.
     *
     * @return the person name
     */
    public synchronized String getName() {
        return name;
    }

    /**
     * Returns the current person age.
     *
     * @return the age in years
     */
    public synchronized int getAge() {
        return age;
    }

    /**
     * Builds the common portion of a person's display text.
     *
     * @return readable person information
     */
    protected synchronized String commonDetails() {
        return "ID=" + id + ", name=" + name + ", age=" + age;
    }

    /**
     * Updates the mutable core details while preserving the immutable identity.
     *
     * @param newName the new person name
     * @param newAge the new age
     */
    protected synchronized void updateCoreDetails(String newName, int newAge) {
        String validatedName = InputValidator.requireText(newName, "Person name");
        if (newAge < 0 || newAge > 130) {
            throw new IllegalArgumentException("Person age must be between 0 and 130.");
        }
        name = validatedName;
        age = newAge;
    }
}
