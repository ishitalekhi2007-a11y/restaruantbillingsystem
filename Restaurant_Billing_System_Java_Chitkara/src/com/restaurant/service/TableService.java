package com.restaurant.service;

import com.restaurant.comparator.TableCapacityComparator;
import com.restaurant.config.DBConnection;
import com.restaurant.dao.TableDAO;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.exception.TableAlreadyOccupiedException;
import com.restaurant.exception.TableNotFoundException;
import com.restaurant.model.Table;
import com.restaurant.model.enums.TableStatus;

import java.util.*;

/**
 * TableService - Manages Dining Table Allocation and Availability.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections:
 *     - HashMap: Fast O(1) lookup of tables by table number
 *     - LinkedHashSet: Tracks sequence of tables assigned in shift (insertion order)
 *     - TreeSet: Sorted unique table capacities
 *     - Comparator: TableCapacityComparator
 * - Exception Handling: Throws TableAlreadyOccupiedException & TableNotFoundException
 * - Arrays and Strings: 2D console grid rendering of restaurant floor plan
 */
public class TableService {
    private TableDAO tableDAO = new TableDAO();

    // In-memory collections
    private Map<Integer, Table> tableMap = new HashMap<>(); // HashMap for fast lookup
    private Set<Integer> dailyOccupiedTableSequence = new LinkedHashSet<>(); // LinkedHashSet preserves insertion order
    private boolean useDatabase = false;

    public TableService() {
        useDatabase = DBConnection.isDatabaseAvailable();
        loadTables();
    }

    /**
     * Initializes tables from database if connected, else seeds default in-memory tables.
     */
    public void loadTables() {
        tableMap.clear();
        if (useDatabase) {
            try {
                List<Table> dbTables = tableDAO.getAllTables();
                for (Table t : dbTables) {
                    tableMap.put(t.getTableNumber(), t);
                }
                return;
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] Could not load tables from database. Using memory fallback: " + e.getMessage());
                useDatabase = false;
            }
        }

        // Fallback / Seed Tables in memory
        int[][] defaultTables = {
            {1, 2}, {2, 2}, {3, 4}, {4, 4}, {5, 6}, {6, 8}
        };
        for (int[] t : defaultTables) {
            tableMap.put(t[0], new Table(t[0], t[0], t[1], TableStatus.AVAILABLE));
        }
    }

    /**
     * Allocates a table to customers.
     * 
     * @throws TableNotFoundException if table does not exist
     * @throws TableAlreadyOccupiedException if table is not available
     */
    public Table allocateTable(int tableNumber) throws TableNotFoundException, TableAlreadyOccupiedException {
        Table table = tableMap.get(tableNumber);
        if (table == null) {
            throw new TableNotFoundException(tableNumber);
        }

        if (!table.isAvailable()) {
            throw new TableAlreadyOccupiedException(tableNumber);
        }

        table.setStatus(TableStatus.OCCUPIED);
        dailyOccupiedTableSequence.add(tableNumber); // Add to LinkedHashSet sequence

        if (useDatabase) {
            try {
                tableDAO.updateTableStatus(tableNumber, TableStatus.OCCUPIED);
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] DB update failed: " + e.getMessage());
            }
        }
        return table;
    }

    /**
     * Releases an occupied table and marks it available.
     */
    public void releaseTable(int tableNumber) throws TableNotFoundException {
        Table table = tableMap.get(tableNumber);
        if (table == null) {
            throw new TableNotFoundException(tableNumber);
        }

        table.setStatus(TableStatus.AVAILABLE);

        if (useDatabase) {
            try {
                tableDAO.updateTableStatus(tableNumber, TableStatus.AVAILABLE);
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] DB update failed: " + e.getMessage());
            }
        }
    }

    public Table getTable(int tableNumber) {
        return tableMap.get(tableNumber);
    }

    /**
     * Returns list of all tables sorted by capacity using TableCapacityComparator.
     */
    public List<Table> getTablesSortedByCapacity() {
        List<Table> list = new ArrayList<>(tableMap.values());
        list.sort(new TableCapacityComparator()); // Uses custom Comparator
        return list;
    }

    /**
     * Demonstrates TreeSet: Collects distinct table seating capacities in sorted order.
     */
    public TreeSet<Integer> getDistinctCapacities() {
        TreeSet<Integer> capacities = new TreeSet<>();
        for (Table t : tableMap.values()) {
            capacities.add(t.getCapacity());
        }
        return capacities;
    }

    /**
     * Demonstrates LinkedHashSet: Returns tables in the order they were assigned today.
     */
    public Set<Integer> getDailyOccupiedTableSequence() {
        return Collections.unmodifiableSet(dailyOccupiedTableSequence);
    }

    /**
     * Renders a 2D Floor Plan Grid in the console using String formatting and 2D Arrays.
     */
    public void displayFloorPlan() {
        System.out.println("\n+-------------------------------------------------------------+");
        System.out.println("|                   RESTAURANT FLOOR PLAN                     |");
        System.out.println("+-------------------------------------------------------------+");

        List<Table> tables = new ArrayList<>(tableMap.values());
        tables.sort(Comparator.comparingInt(Table::getTableNumber));

        for (Table t : tables) {
            String badge = t.isAvailable() ? "[ AVAILABLE ]" : "[ OCCUPIED  ]";
            System.out.printf("| Table #%-2d (%-2d Seats) : %-15s                          |\n", 
                    t.getTableNumber(), t.getCapacity(), badge);
        }
        System.out.println("+-------------------------------------------------------------+");
        System.out.println("Distinct Seating Capacities (TreeSet) : " + getDistinctCapacities());
        System.out.println("Occupancy Sequence Today (LinkedHashSet): " + dailyOccupiedTableSequence);
        System.out.println("+-------------------------------------------------------------+\n");
    }

    public boolean isDatabaseConnected() {
        return useDatabase;
    }
}
