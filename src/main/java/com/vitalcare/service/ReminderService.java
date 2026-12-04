package com.vitalcare.service;

import com.vitalcare.model.MedicineReminder;
import com.vitalcare.model.Patient;
import java.util.List;

public interface ReminderService {
    MedicineReminder createReminder(Patient patient, String medicineName, String dosage,
                                    String frequency, String reminderTimes, String mealInstruction, String duration);
    List<MedicineReminder> getRemindersForPatient(Long patientId, String filter);
    MedicineReminder getReminderForPatient(Long reminderId, Long patientId);
    MedicineReminder updateReminder(Long reminderId, Long patientId, String medicineName, String dosage,
                                    String frequency, String reminderTimes, String mealInstruction, String duration);
    void markAsTaken(Long reminderId, Long patientId);
    void markAsPending(Long reminderId, Long patientId);
    void deleteReminder(Long reminderId, Long patientId);
}
