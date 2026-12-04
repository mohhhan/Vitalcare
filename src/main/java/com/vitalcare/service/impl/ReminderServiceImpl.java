package com.vitalcare.service.impl;

import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.MedicineReminder;
import com.vitalcare.model.Patient;
import com.vitalcare.repository.MedicineReminderRepository;
import com.vitalcare.service.ReminderService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final MedicineReminderRepository reminderRepository;

    public ReminderServiceImpl(MedicineReminderRepository reminderRepository) {
        this.reminderRepository = reminderRepository;
    }

    @Override
    @Transactional
    public MedicineReminder createReminder(Patient patient, String medicineName, String dosage,
                                           String frequency, String reminderTimes,
                                           String mealInstruction, String duration) {
        MedicineReminder reminder = new MedicineReminder();
        reminder.setPatient(patient);
        reminder.setMedicineName(medicineName.trim());
        reminder.setDosage(dosage.trim());
        reminder.setFrequency(frequency.trim());
        reminder.setReminderTimes(reminderTimes.trim());
        reminder.setMealInstruction(mealInstruction.trim());
        reminder.setDuration(duration.trim());
        reminder.setStatus("Pending");
        return reminderRepository.save(reminder);
    }

    @Override
    public List<MedicineReminder> getRemindersForPatient(Long patientId, String filter) {
        if ("Pending".equalsIgnoreCase(filter)) {
            return reminderRepository.findByPatientIdAndStatusOrderByCreatedAtDesc(patientId, "Pending");
        } else if ("Taken".equalsIgnoreCase(filter)) {
            return reminderRepository.findByPatientIdAndStatusOrderByCreatedAtDesc(patientId, "Taken");
        }
        return reminderRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    @Override
    public MedicineReminder getReminderForPatient(Long reminderId, Long patientId) {
        return reminderRepository.findByIdAndPatientId(reminderId, patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine reminder not found."));
    }

    @Override
    @Transactional
    public MedicineReminder updateReminder(Long reminderId, Long patientId, String medicineName, String dosage,
                                           String frequency, String reminderTimes,
                                           String mealInstruction, String duration) {
        MedicineReminder reminder = getReminderForPatient(reminderId, patientId);
        reminder.setMedicineName(medicineName.trim());
        reminder.setDosage(dosage.trim());
        reminder.setFrequency(frequency.trim());
        reminder.setReminderTimes(reminderTimes.trim());
        reminder.setMealInstruction(mealInstruction.trim());
        reminder.setDuration(duration.trim());
        return reminderRepository.save(reminder);
    }

    @Override
    @Transactional
    public void markAsTaken(Long reminderId, Long patientId) {
        MedicineReminder reminder = getReminderForPatient(reminderId, patientId);
        reminder.setStatus("Taken");
        reminderRepository.save(reminder);
    }

    @Override
    @Transactional
    public void markAsPending(Long reminderId, Long patientId) {
        MedicineReminder reminder = getReminderForPatient(reminderId, patientId);
        reminder.setStatus("Pending");
        reminderRepository.save(reminder);
    }

    @Override
    @Transactional
    public void deleteReminder(Long reminderId, Long patientId) {
        MedicineReminder reminder = getReminderForPatient(reminderId, patientId);
        reminderRepository.delete(reminder);
    }
}
