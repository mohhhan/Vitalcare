package com.vitalcare.service.impl;

import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.Patient;
import com.vitalcare.model.Prescription;
import com.vitalcare.repository.PrescriptionRepository;
import com.vitalcare.service.PrescriptionService;
import com.vitalcare.util.QrCodeGenerator;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final QrCodeGenerator qrCodeGenerator;

    public PrescriptionServiceImpl(PrescriptionRepository prescriptionRepository, QrCodeGenerator qrCodeGenerator) {
        this.prescriptionRepository = prescriptionRepository;
        this.qrCodeGenerator = qrCodeGenerator;
    }

    @Override
    @Transactional
    public Prescription createPrescription(Patient patient, String doctorName, String diagnosis,
                                           String medicines, String notes, LocalDate date) {
        String token = "VC-RX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String qrPayload = buildQrPayload(token, patient.getFullName(), doctorName, diagnosis, date);
        String qrBase64 = qrCodeGenerator.generateQrBase64(qrPayload, 260, 260);

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctorName(doctorName.trim());
        prescription.setDiagnosis(diagnosis.trim());
        prescription.setMedicines(medicines.trim());
        prescription.setPrescriptionNotes(notes == null ? "" : notes.trim());
        prescription.setPrescriptionDate(date != null ? date : LocalDate.now());
        prescription.setQrCodeToken(token);
        prescription.setQrCodeBase64(qrBase64);

        return prescriptionRepository.save(prescription);
    }

    @Override
    public List<Prescription> getPrescriptionsForPatient(Long patientId) {
        return prescriptionRepository.findByPatientIdOrderByPrescriptionDateDesc(patientId);
    }

    @Override
    public Prescription getPrescriptionForPatient(Long prescriptionId, Long patientId) {
        return prescriptionRepository.findByIdAndPatientId(prescriptionId, patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found or access denied."));
    }

    @Override
    public byte[] getPrescriptionQrPng(Long prescriptionId, Long patientId) {
        Prescription rx = getPrescriptionForPatient(prescriptionId, patientId);
        String qrPayload = buildQrPayload(rx.getQrCodeToken(), rx.getPatient().getFullName(),
                rx.getDoctorName(), rx.getDiagnosis(), rx.getPrescriptionDate());
        return qrCodeGenerator.generateQrPngBytes(qrPayload, 320, 320);
    }

    @Override
    public Prescription verifyPrescriptionByToken(String rawInput, Long patientId) {
        String token = extractToken(rawInput);
        return prescriptionRepository.findByQrCodeTokenAndPatientId(token, patientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No prescription found matching token '" + token + "' for your account."));
    }

    @Override
    public Prescription verifyPrescriptionByQrImage(InputStream imageStream, Long patientId) {
        String decodedText = qrCodeGenerator.decodeQrImage(imageStream);
        return verifyPrescriptionByToken(decodedText, patientId);
    }

    private String buildQrPayload(String token, String patientName, String doctorName,
                                  String diagnosis, LocalDate date) {
        return "TOKEN:" + token
                + " | PATIENT:" + patientName
                + " | DOCTOR:" + doctorName
                + " | DIAGNOSIS:" + diagnosis
                + " | DATE:" + date;
    }

    private String extractToken(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException("Please provide a valid QR token.");
        }
        String trimmed = rawInput.trim();
        if (trimmed.startsWith("TOKEN:")) {
            int pipeIdx = trimmed.indexOf('|');
            if (pipeIdx > 6) {
                return trimmed.substring(6, pipeIdx).trim();
            }
            return trimmed.substring(6).trim();
        }
        return trimmed;
    }
}
