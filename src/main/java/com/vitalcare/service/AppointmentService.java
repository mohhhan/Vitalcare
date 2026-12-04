package com.vitalcare.service;

import com.vitalcare.model.Appointment;
import com.vitalcare.model.Doctor;
import com.vitalcare.model.Patient;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    List<Doctor> getAllDoctors();
    Doctor getDoctorById(Long doctorId);
    Appointment bookAppointment(Patient patient, Long doctorId, LocalDate date, String time, String notes);
    List<Appointment> getAppointmentsForPatient(Long patientId);
    void cancelAppointment(Long appointmentId, Long patientId);
}
