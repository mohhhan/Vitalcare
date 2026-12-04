package com.vitalcare.service.impl;

import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.Appointment;
import com.vitalcare.model.Doctor;
import com.vitalcare.model.Patient;
import com.vitalcare.repository.AppointmentRepository;
import com.vitalcare.repository.DoctorRepository;
import com.vitalcare.service.AppointmentService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected doctor was not found."));
    }

    @Override
    @Transactional
    public Appointment bookAppointment(Patient patient, Long doctorId, LocalDate date, String time, String notes) {
        Doctor doctor = getDoctorById(doctorId);
        Appointment appointment = new Appointment(patient, doctor, date, time);
        appointment.setConsultationNotes(notes == null ? "" : notes.trim());
        appointment.setStatus("Scheduled");
        return appointmentRepository.save(appointment);
    }

    @Override
    public List<Appointment> getAppointmentsForPatient(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateAscAppointmentTimeAsc(patientId);
    }

    @Override
    @Transactional
    public void cancelAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findByIdAndPatientId(appointmentId, patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found for your account."));
        appointment.setStatus("Cancelled");
        appointmentRepository.save(appointment);
    }
}
