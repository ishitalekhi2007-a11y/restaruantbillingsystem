package com.restaurant.service;

import com.restaurant.comparator.MenuItemNameComparator;
import com.restaurant.comparator.MenuItemPriceComparator;
import com.restaurant.config.DBConnection;
import com.restaurant.dao.MenuItemDAO;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.model.MenuItem;

import java.util.*;

/**
 * MenuService - Manages Food Catalog and Sorting Algorithms.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections:
 *     - HashMap: Fast ID-based menu item retrieval
 *     - HashSet: Set of unique categories
 *     - TreeSet: Sorted set of dish names
 *     - TreeMap: Grouping and sorting dishes by price
 *     - Comparable: Natural sorting by Item ID
 *     - Comparator: Custom sorting by Price (asc/desc) and Name (alphabetical)
 * - Exception Handling: MenuItemNotFoundException
 */
public class MenuService {
    private MenuItemDAO menuItemDAO = new MenuItemDAO();
    private Map<Integer, MenuItem> menuMap = new HashMap<>(); // HashMap for fast lookup
    private boolean useDatabase = false;

    public MenuService() {
        useDatabase = DBConnection.isDatabaseAvailable();
        loadMenu();
    }

    public void loadMenu() {
        menuMap.clear();
        if (useDatabase) {
            try {
                List<MenuItem> dbItems = menuItemDAO.getAllMenuItems();
                for (MenuItem item : dbItems) {
                    menuMap.put(item.getItemId(), item);
                }
                return;
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] Could not load menu from database: " + e.getMessage());
                useDatabase = false;
            }
        }

        // In-Memory Seed Catalog fallback
        MenuItem[] seeds = {
            new MenuItem(101, "Paneer Tikka", "Starter", 240.00, true),
            new MenuItem(102, "Crispy Corn", "Starter", 180.00, true),
            new MenuItem(103, "Chicken Wings", "Starter", 290.00, true),
            new MenuItem(104, "Dal Makhani", "Main Course", 280.00, true),
            new MenuItem(105, "Butter Paneer Masala", "Main Course", 320.00, true),
            new MenuItem(106, "Kadhai Chicken", "Main Course", 380.00, true),
            new MenuItem(107, "Garlic Naan", "Breads", 60.00, true),
            new MenuItem(108, "Tandoori Roti", "Breads", 30.00, true),
            new MenuItem(109, "Jeera Rice", "Rice", 160.00, true),
            new MenuItem(110, "Gulab Jamun (2 pcs)", "Dessert", 90.00, true),
            new MenuItem(111, "Brownie with Ice Cream", "Dessert", 180.00, true),
            new MenuItem(112, "Fresh Lime Soda", "Beverage", 80.00, true),
            new MenuItem(113, "Cold Coffee", "Beverage", 120.00, true),
            new MenuItem(114, "Masala Chai", "Beverage", 40.00, true)
        };
        for (MenuItem m : seeds) {
            menuMap.put(m.getItemId(), m);
        }
    }

    public MenuItem getItemById(int itemId) throws MenuItemNotFoundException {
        MenuItem item = menuMap.get(itemId);
        if (item == null) {
            throw new MenuItemNotFoundException(itemId);
        }
        return item;
    }

    /**
     * Demonstrates HashSet: Collects unique menu categories.
     */
    public Set<String> getUniqueCategories() {
        Set<String> categories = new HashSet<>();
        for (MenuItem item : menuMap.values()) {
            categories.add(item.getCategory());
        }
        return categories;
    }

    /**
     * Demonstrates TreeSet: Collects distinct dish names in alphabetical order.
     */
    public TreeSet<String> getSortedDishNames() {
        TreeSet<String> sortedNames = new TreeSet<>();
        for (MenuItem item : menuMap.values()) {
            sortedNames.add(item.getName());
        }
        return sortedNames;
    }

    /**
     * Demonstrates TreeMap: Groups menu items by price in ascending order.
     */
    public TreeMap<Double, List<MenuItem>> getItemsGroupedByPrice() {
        TreeMap<Double, List<MenuItem>> treeMap = new TreeMap<>();
        for (MenuItem item : menuMap.values()) {
            treeMap.computeIfAbsent(item.getPrice(), k -> new ArrayList<>()).add(item);
        }
        return treeMap;
    }

    /**
     * Demonstrates Comparable: Sorts items by natural order (Item ID).
     */
    public List<MenuItem> getItemsSortedById() {
        List<MenuItem> list = new ArrayList<>(menuMap.values());
        Collections.sort(list); // Uses MenuItem.compareTo()
        return list;
    }

    /**
     * Demonstrates Comparator: Sorts items by price (ascending or descending).
     */
    public List<MenuItem> getItemsSortedByPrice(boolean ascending) {
        List<MenuItem> list = new ArrayList<>(menuMap.values());
        list.sort(new MenuItemPriceComparator(ascending));
        return list;
    }

    /**
     * Demonstrates Comparator: Sorts items alphabetically by name.
     */
    public List<MenuItem> getItemsSortedByName() {
        List<MenuItem> list = new ArrayList<>(menuMap.values());
        list.sort(new MenuItemNameComparator());
        return list;
    }

    public void displayFullMenu() {
        System.out.println("\n==========================================================================");
        System.out.println("                         CHITKARA BISTRO MENU                             ");
        System.out.println("==========================================================================");
        List<MenuItem> sorted = getItemsSortedById();
        String currentCat = "";
        for (MenuItem item : sorted) {
            if (!item.getCategory().equalsIgnoreCase(currentCat)) {
                currentCat = item.getCategory();
                System.out.println("\n--- [ " + currentCat.toUpperCase() + " ] ---");
            }
            System.out.println(item);
        }
        System.out.println("==========================================================================");
    }
}
