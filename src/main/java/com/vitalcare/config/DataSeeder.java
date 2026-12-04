package com.vitalcare.config;

import com.vitalcare.model.Doctor;
import com.vitalcare.model.Medicine;
import com.vitalcare.repository.DoctorRepository;
import com.vitalcare.repository.MedicineRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds initial doctors and sample medicines on startup if the tables are empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;

    public DataSeeder(DoctorRepository doctorRepository, MedicineRepository medicineRepository) {
        this.doctorRepository = doctorRepository;
        this.medicineRepository = medicineRepository;
    }

    @Override
    public void run(String... args) {
        if (doctorRepository.count() == 0) {
            doctorRepository.saveAll(List.of(
                    new Doctor("Dr. Sneha Kapoor", "sneha.kapoor@vitalcare.demo", "Cardiologist", 12, 4.9, "Online", "SK"),
                    new Doctor("Dr. Rajiv Mehta", "rajiv.mehta@vitalcare.demo", "Diabetologist", 9, 4.7, "Online", "RM"),
                    new Doctor("Dr. Priya Nair", "priya.nair@vitalcare.demo", "General Physician", 7, 4.8, "Busy", "PN"),
                    new Doctor("Dr. Arjun Patel", "arjun.patel@vitalcare.demo", "Neurologist", 15, 4.6, "Online", "AP")
            ));
        }

        if (medicineRepository.count() == 0) {
            medicineRepository.saveAll(List.of(
                    new Medicine("Metformin 500mg", "Strip of 15 tablets", "Cipla", new BigDecimal("42.00"), "Diabetes Care"),
                    new Medicine("Amlodipine 5mg", "Strip of 10 tablets", "Sun Pharma", new BigDecimal("38.00"), "Blood Pressure"),
                    new Medicine("Atorvastatin 10mg", "Strip of 10 tablets", "Dr. Reddy's", new BigDecimal("55.00"), "Heart & Cholesterol")
            ));
        }
    }
}
