import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages all registered attractions and park-wide visitor statistics.
 */
public class Park {

    // Reports and menus must not depend on HashMap bucket order.
    private static final Comparator<Attraction> ATTRACTION_ID_ORDER =
            new Comparator<Attraction>() {
                @Override
                public int compare(Attraction first, Attraction second) {
                    return first.getId().compareTo(second.getId());
                }
            };

    private String name;
    private final Map<String, Attraction> attractionsById;
    private int concurrentServedTotal;
    private RuntimeException concurrentFailure;

    /**
     * Creates an empty park.
     *
     * @param name the park name
     */
    public Park(String name) {
        this.name = InputValidator.requireText(name, "Park name");
        this.attractionsById = new HashMap<>();
    }

    /**
     * Returns the park name.
     *
     * @return the park name
     */
    public synchronized String getName() {
        return name;
    }

    synchronized void restoreName(String restoredName) {
        name = InputValidator.requireText(restoredName, "Park name");
        System.out.println("Restore: park name restored as " + name + ".");
    }

    /**
     * Registers an attraction if its identifier has not already been used.
     *
     * @param attraction the attraction to register
     * @return true when registration succeeds
     */
    public synchronized boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("Park registration failed: attraction cannot be null.");
            return false;
        }
        if (attractionsById.containsKey(attraction.getId())) {
            System.out.println("Park registration refused: attraction ID "
                    + attraction.getId() + " already exists.");
            return false;
        }
        attractionsById.put(attraction.getId(), attraction);
        System.out.println("Park registered: " + attraction);
        return true;
    }

    /**
     * Retrieves an attraction directly using its identifier.
     *
     * @param id the attraction identifier
     * @return the matching attraction, or null when not found
     */
    public synchronized Attraction findAttraction(String id) {
        Attraction attraction = attractionsById.get(id);
        if (attraction == null) {
            System.out.println("Park lookup: no attraction has ID " + id + ".");
        } else {
            System.out.println("Park lookup: ID " + id + " found " + attraction + ".");
        }
        return attraction;
    }

    /**
     * Updates an existing attraction's mutable details.
     *
     * @param id the attraction identifier
     * @param newName the new name
     * @param newBatchSize the new batch size
     * @return true when the attraction is updated
     */
    public synchronized boolean updateAttraction(String id, String newName,
                                                 int newBatchSize) {
        Attraction attraction = attractionsById.get(id);
        if (attraction == null) {
            System.out.println("Attraction update failed: no attraction has ID " + id + ".");
            return false;
        }
        attraction.updateDetails(newName, newBatchSize);
        return true;
    }

    /**
     * Deletes an attraction and all of its queue and history state.
     *
     * @param id the attraction identifier
     * @return true when the attraction is deleted
     */
    public synchronized boolean deleteAttraction(String id) {
        Attraction removed = attractionsById.remove(id);
        if (removed == null) {
            System.out.println("Attraction delete failed: no attraction has ID " + id + ".");
            return false;
        }
        System.out.println("Attraction deleted: " + removed);
        return true;
    }

    /**
     * Checks whether a staff member is currently assigned to any attraction.
     *
     * @param staff the staff member to search for
     * @return true when the staff member operates at least one attraction
     */
    public synchronized boolean isOperatorAssigned(Staff staff) {
        if (staff == null) {
            return false;
        }
        for (Attraction attraction : attractionsById.values()) {
            Staff operator = attraction.getOperator();
            if (operator != null && operator.getId().equals(staff.getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a visitor appears in any waiting line or visit history.
     *
     * @param visitor the visitor to search for
     * @return true when the visitor is referenced by an attraction
     */
    public synchronized boolean isVisitorReferenced(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        for (Attraction attraction : attractionsById.values()) {
            if (attraction.snapshotWaitingLine().contains(visitor)
                    || attraction.snapshotHistory().contains(visitor)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a safe list of registered attractions in ID order.
     *
     * @return a detached list ordered by attraction identifier
     */
    public synchronized List<Attraction> getAttractions() {
        List<Attraction> attractions = new ArrayList<>(attractionsById.values());
        Collections.sort(attractions, ATTRACTION_ID_ORDER);
        return attractions;
    }

    /**
     * Returns the number of registered attractions.
     *
     * @return the attraction count
     */
    public synchronized int getAttractionCount() {
        return attractionsById.size();
    }

    /**
     * Counts every service at one attraction, including repeat visits.
     *
     * @param attraction a registered attraction
     * @return the number of seats served, or zero when the attraction is not registered
     */
    public synchronized int getSeatCount(Attraction attraction) {
        if (attraction == null
                || attractionsById.get(attraction.getId()) != attraction) {
            return 0;
        }
        return attraction.getVisitHistorySize();
    }

    /**
     * Counts all services across all registered attractions.
     *
     * @return total seats served
     */
    public synchronized int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractionsById.values()) {
            total += attraction.getVisitHistorySize();
        }
        return total;
    }

    /**
     * Counts distinct visitors by uniting their identity-based visit records.
     *
     * @return the number of different visitors admitted
     */
    public synchronized int getDistinctVisitorCount() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            distinctVisitors.addAll(attraction.snapshotHistory());
        }
        return distinctVisitors.size();
    }

    /**
     * Prints a report for each attraction and for the whole park.
     */
    public synchronized void displayAttractionReport() {
        System.out.println("Park report for " + name + ":");
        for (Attraction attraction : attractionsById.values()) {
            System.out.println("  " + attraction.getName() + " [ID=" + attraction.getId()
                    + "] served seats=" + attraction.getVisitHistorySize()
                    + ", cycles=" + attraction.getCyclesRun());
        }
        System.out.println("  Distinct visitors=" + getDistinctVisitorCount()
                + ", total seats served=" + getTotalSeatsServed());
    }

    /**
     * Runs cycles for two attractions concurrently and returns the updated total.
     *
     * @param first the first attraction
     * @param firstCycles the number of cycles requested for the first attraction
     * @param second the second attraction
     * @param secondCycles the number of cycles requested for the second attraction
     * @return the final park-wide served-seat total
     */
    public int runConcurrentCycles(Attraction first, int firstCycles,
                                   Attraction second, int secondCycles) {
        Map<Attraction, Integer> work = new HashMap<>();
        if (first != null && first == second) {
            work.put(first, firstCycles + secondCycles);
        } else {
            if (first != null) {
                work.put(first, firstCycles);
            }
            if (second != null) {
                work.put(second, secondCycles);
            }
        }
        return runConcurrentCycles(work);
    }

    /**
     * Runs attraction work on a worker pool and safely combines the shared total.
     *
     * @param cycleRequests attractions and the number of cycles requested for each
     * @return the final park-wide served-seat total
     * @throws IllegalArgumentException when an attraction is not registered in this park
     * @throws IllegalStateException when a task is interrupted or fails
     */
    public int runConcurrentCycles(Map<Attraction, Integer> cycleRequests) {
        if (cycleRequests == null || cycleRequests.isEmpty()) {
            System.out.println("Concurrent run refused: no attraction work was supplied.");
            return getTotalSeatsServed();
        }

        // Validate the complete request before starting any worker. This prevents
        // a valid task from running after another request is later rejected.
        for (Attraction attraction : cycleRequests.keySet()) {
            if (attraction != null
                    && attractionsById.get(attraction.getId()) != attraction) {
                String message = "Concurrent run refused: attraction ID "
                        + attraction.getId() + " is not registered in this park.";
                System.out.println(message);
                throw new IllegalArgumentException(message);
            }
        }

        // Seed the shared total with completed history before worker updates begin.
        resetConcurrentRun(getTotalSeatsServed());
        ExecutorService executor =
                Executors.newFixedThreadPool(Math.max(1, cycleRequests.size()));

        for (Attraction attraction : cycleRequests.keySet()) {
            int requestedCycles = cycleRequests.get(attraction);
            if (attraction == null) {
                System.out.println("Concurrent task skipped: attraction was null.");
                continue;
            }
            if (requestedCycles <= 0) {
                System.out.println("Concurrent task skipped: cycle count must be positive.");
                continue;
            }
            executor.execute(new AttractionRunTask(attraction, requestedCycles));
        }

        executor.shutdown();
        try {
            while (!executor.isTerminated()) {
                Thread.sleep(50);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
            recordConcurrentFailure(new IllegalStateException(
                    "Concurrent run was interrupted and did not complete.", exception));
        }

        RuntimeException failure = getConcurrentFailure();
        if (failure != null) {
            System.out.println(failure.getMessage());
            throw failure;
        }

        int finalTotal = getConcurrentServedTotal();
        System.out.println("Concurrent run complete. Park-wide served total=" + finalTotal + ".");
        return finalTotal;
    }

    private synchronized void resetConcurrentRun(int startingTotal) {
        concurrentServedTotal = startingTotal;
        concurrentFailure = null;
    }

    private synchronized void addConcurrentServed(int served) {
        concurrentServedTotal += served;
    }

    private synchronized int getConcurrentServedTotal() {
        return concurrentServedTotal;
    }

    private synchronized void recordConcurrentFailure(RuntimeException failure) {
        if (concurrentFailure == null) {
            concurrentFailure = failure;
        }
    }

    private synchronized RuntimeException getConcurrentFailure() {
        return concurrentFailure;
    }

    private class AttractionRunTask implements Runnable {

        private final Attraction attraction;
        private final int requestedCycles;

        private AttractionRunTask(Attraction attraction, int requestedCycles) {
            this.attraction = attraction;
            this.requestedCycles = requestedCycles;
        }

        @Override
        public void run() {
            try {
                int served = 0;
                System.out.println("Concurrent start on " + Thread.currentThread().getName()
                        + ": " + attraction.getName());
                for (int cycle = 0; cycle < requestedCycles; cycle++) {
                    if (!attraction.runCycle()) {
                        break;
                    }
                    int cycleServed = attraction.getLastCycleServedCount();
                    served += cycleServed;
                    addConcurrentServed(cycleServed);
                }
                System.out.println("Concurrent finish on " + Thread.currentThread().getName()
                        + ": " + attraction.getName() + " served " + served + " this run.");
            } catch (RuntimeException exception) {
                recordConcurrentFailure(new IllegalStateException(
                        "Concurrent run did not complete because an attraction task failed.",
                        exception));
            }
        }
    }
}
