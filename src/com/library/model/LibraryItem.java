package com.library.model;

public abstract class LibraryItem {
    private String id;
    private String title;
    private int year;

    public LibraryItem(String id, String title, int year) {
        this.id = id;
        this.title = title;
        this.year = year;
    }

    public String getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public int getYear(){
        return year;
    }

    public String setId(String id){
        if(id == null){
           throw new IllegalArgumentException("Id cannot be empty.");
        }else{
            return id = id;
        }
    }

    public String setTitle(String title){
        if(title == null){
            throw new IllegalArgumentException("Title cannot be empty.");
        }else{
            return title = title;
        }
    }

    public int setYear(int year){
        if(year < 1000 || year > 2100){
            throw new IllegalArgumentException("Year  must be between 1000 to 2100");
        }else{
            return year = year;
        }
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return "LibraryItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", year=" + year +
                '}';
    }
}
