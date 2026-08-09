package com.erp.model;

/**
 * Abstract Base Class representing a Person in the system.
 */
public abstract class Person {
    private final String id;
    protected String name;
    protected String email;

    // Parameterized Constructor
    public Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Abstract method to be overridden by subclasses (Abstraction & Polymorphism)
    public abstract String getRoleDetails();

    // Getters and Setters (Encapsulation)
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Email: " + email;
    }
}