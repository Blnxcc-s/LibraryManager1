package com.library.service;
import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final List<LibraryItem> items;

    public Library() {
        this.items = new ArrayList<>();
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be empty.");
        }
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with ID '" + item.getId() + "' already exists.");
        }
        items.add(item);
    }

    public boolean remove(String id) {
        LibraryItem existing = findById(id);
        if (existing == null) {
            return false;
        }
        return items.remove(existing);
    }

    public boolean update(String id, LibraryItem updatedItem) {
        if (updatedItem == null) {
            throw new IllegalArgumentException("Updated item cannot be null.");
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equalsIgnoreCase(id)) {

                LibraryItem duplicate = findById(updatedItem.getId());
                if (duplicate != null && !duplicate.getId().equalsIgnoreCase(id)) {
                    throw new IllegalArgumentException("Another item already uses ID '" + updatedItem.getId() + "'.");
                }
                items.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        List<LibraryItem> matches = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            matches.addAll(items);
            return matches;
        }

        String q = keyword.trim().toLowerCase();
        for (LibraryItem item : items) {
            boolean directMatch =
                    item.getId().toLowerCase().contains(q) ||
                            item.getTitle().toLowerCase().contains(q) ||
                            String.valueOf(item.getYear()).contains(q) ||
                            item.getDetails().toLowerCase().contains(q);

            if (directMatch) {
                matches.add(item);
            }
        }
        return matches;
    }

    public LibraryItem findById(String id) {
        if (id == null) {
            return null;
        }
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        return null;
    }


    public static void main(String[] args) {
        Library library = new Library();

        Book b1 = new Book("B01", "Clean Code", 2008, "Robert C. Martin", "Programming");
        Book b2 = new Book("B02", "The Pragmatic Programmer", 1999, "Andrew Hunt", "Software Engineering");
        Magazine m1 = new Magazine("M01", "National Geographic", 2025, 412);

        library.add(b1);
        library.add(b2);
        library.add(m1);

        System.out.println("=== ALL ITEMS ===");
        for (LibraryItem item : library.getAll()) {
            System.out.println(item.getDetails());
        }

        System.out.println("\n=== BORROW & RETURN TEST ===");
        b1.borrow("Alex");
        System.out.println("After borrowing B01: " + b1.getDetails());
        b1.returnItem();
        System.out.println("After returning B01: " + b1.getDetails());

        System.out.println("\n=== SEARCH TEST ('code') ===");
        for (LibraryItem found : library.search("code")) {
            System.out.println(found.getDetails());
        }

        System.out.println("\n=== UPDATE TEST (B02) ===");
        Book updatedB2 = new Book("B02", "The Pragmatic Programmer (20th Anniv.)", 2019, "Andrew Hunt", "Software Engineering");
        library.update("B02", updatedB2);
        System.out.println(library.findById("B02").getDetails());

        System.out.println("\n=== REMOVE TEST (M01) ===");
        System.out.println("Removed M01: " + library.remove("M01"));
        System.out.println("Remaining count: " + library.getAll().size());
    }
}