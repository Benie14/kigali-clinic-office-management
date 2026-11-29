package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository, AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }

        prescription.setAppointment(appointment);
        prescription.setIssuedDate(LocalDate.now());
        prescriptionRepository.save(prescription);
        return "Prescription saved successfully";
    }

    public List<Prescription> getPrescriptionsForAppointment(UUID appointmentId) {
        if (!appointmentRepository.existsById(appointmentId)) {
            return List.of();
        }
        return prescriptionRepository.findByAppointment_Id(appointmentId);
    }

    public List<Prescription> getPrescriptionsForPatient(String ssNumber) {
        return prescriptionRepository.findByPatientSsNumberOrderByIssuedDateDesc(ssNumber);
    }

    public Optional<Prescription> getPrescriptionById(UUID id) {
        return prescriptionRepository.findById(id);
    }

    public String updatePrescription(UUID id, Prescription updated) {
        Prescription entity = prescriptionRepository.findById(id).orElse(null);
        if (entity == null) {
            return "The prescription with that id does not exist";
        }
        entity.setMedicineName(updated.getMedicineName());
        entity.setDosage(updated.getDosage());
        entity.setDurationDays(updated.getDurationDays());
        prescriptionRepository.save(entity);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        Prescription entity = prescriptionRepository.findById(id).orElse(null);
        if (entity == null) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepository.delete(entity);
        return "Prescription deleted successfully";
    }
}
