package com.vitalcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * Abstract Person superclass shared by Patient and Doctor entities.
 * Demonstrates Inheritance and Polymorphism via abstract display methods.
 */
@MappedSuperclass
public abstract class Person extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    protected Person() {
    }

    protected Person(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    /**
     * Polymorphic method overridden by Patient and Doctor subclasses.
     */
    public abstract String getDisplayTitle();

    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "VC";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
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
}
