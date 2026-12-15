package com.library.model;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;
    private boolean borrowed;
    private String borrowerName;

    public Magazine(String id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
        this.borrowed = false;
        this.borrowerName = null;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than 0.");
        }
        this.issueNumber = issueNumber;
    }

    public String getBorrowerName() {
        return borrowerName;
    }


    public void borrow(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        if (borrowed) {
            throw new IllegalStateException("Magazine is already borrowed by " + borrowerName + ".");
        }
        this.borrowerName = name.trim();
        this.borrowed = true;
    }


    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("Magazine is not currently borrowed.");
        }
        this.borrowed = false;
        this.borrowerName = null;
    }


    public boolean isBorrowed() {
        return borrowed;
    }


    public String getDetails() {
        String status = borrowed ? "Borrowed by " + borrowerName : "Available";
        return String.format("Magazine | ID: %s | Title: %s | Issue #%d | Year: %d | Status: %s",
                getId(), getTitle(), issueNumber, getYear(), status);
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
