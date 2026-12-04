package com.vitalcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Doctor entity mapped to the 'doctors' MySQL table.
 */
@Entity
@Table(name = "doctors")
public class Doctor extends Person {

    @Column(name = "specialization", nullable = false, length = 100)
    private String specialization;

    @Column(name = "experience_years", nullable = false)
    private Integer experienceYears;

    @Column(name = "rating", nullable = false)
    private Double rating;

    @Column(name = "availability_status", nullable = false, length = 30)
    private String availabilityStatus;

    @Column(name = "avatar_initials", nullable = false, length = 10)
    private String avatarInitials;

    public Doctor() {
        super();
    }

    public Doctor(String fullName, String email, String specialization,
                  Integer experienceYears, Double rating, String availabilityStatus, String avatarInitials) {
        super(fullName, email);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.rating = rating;
        this.availabilityStatus = availabilityStatus;
        this.avatarInitials = avatarInitials;
    }

    @Override
    public String getDisplayTitle() {
        return getFullName() + " - " + specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getAvatarInitials() {
        return avatarInitials;
    }

    public void setAvatarInitials(String avatarInitials) {
        this.avatarInitials = avatarInitials;
    }
}
