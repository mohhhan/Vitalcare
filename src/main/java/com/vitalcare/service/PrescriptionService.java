package com.vitalcare.service;

import com.vitalcare.model.Patient;
import com.vitalcare.model.Prescription;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

public interface PrescriptionService {
    Prescription createPrescription(Patient patient, String doctorName, String diagnosis,
                                    String medicines, String notes, LocalDate date);
    List<Prescription> getPrescriptionsForPatient(Long patientId);
    Prescription getPrescriptionForPatient(Long prescriptionId, Long patientId);
    byte[] getPrescriptionQrPng(Long prescriptionId, Long patientId);
    Prescription verifyPrescriptionByToken(String token, Long patientId);
    Prescription verifyPrescriptionByQrImage(InputStream imageStream, Long patientId);
}
