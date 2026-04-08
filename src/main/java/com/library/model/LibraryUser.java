package com.library.model;

public class LibraryUser {
    private int id;
    private String fullName;
    private String email;

    public LibraryUser(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    public LibraryUser(int id, String fullName, String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s", id, fullName, email);
    }
}
