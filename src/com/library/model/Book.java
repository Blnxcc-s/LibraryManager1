package com.library.model;

public class Book extends LibraryItem implements Borrowable{
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(String id, String title, int year, String author, String genre){
        super(id, title, year);
        this.author = author;
        this.genre = genre;
        this.borrowed = false;
        this.borrowerName = "";
    }

    public String getAuthor(){
        return author;
    }

    public String getGenre(){
        return genre;
    }

    public String getBorrowerName(){
        return borrowerName;
    }

    public void setAuthor(String author){
        if(author == null || author.trim().equals("")){
            throw new IllegalArgumentException("Author is empty");
        }

        author = author;
    }

    public void setGenre(String genre){
        if(genre == null || genre.trim().equals("")){
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        genre = genre;
    }

    public void borrow(String name){
        if(name == null || name.trim().equals("")){
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }

        if(borrowed == true){
            System.out.println("Book is already borrowed by " + borrowerName + ".");
        }else{
            this.borrowerName = name;
            this.borrowed = true;
        }
    }

    public void returnItem(){
        if(borrowed == false){
            System.out.println("Book is not currently borrowed.");
            return;
        }
        this.borrowed = false;
        this.borrowerName = "";
    }

    public boolean isBorrowed(){
        return borrowed;
    }

    public String getDetails(){
        String status;
        if(borrowed){
            status = "Borrowed by " + borrowerName;
        }else{
            status = "Available";
        }
        return "Book | ID: " + getId() + " | Title: " + getTitle() + " | Author: " + author + " | Genre: " + genre + " | Year: " + getYear() + " | Status: " + status;
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
