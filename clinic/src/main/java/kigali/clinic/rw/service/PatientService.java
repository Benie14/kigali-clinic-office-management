package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public PatientService(PatientRepository patientRepository, AppointmentRepository appointmentRepository,
                          DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(UUID id) {
        return patientRepository.findById(id);
    }

    public Optional<Long> getAppointmentCount(UUID patientId) {
        if (!patientRepository.existsById(patientId)) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepository.countByPatient_Id(patientId));
    }

    public List<Patient> findByLastName(String lastName) {
        return patientRepository.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public Optional<List<Patient>> findPatientsOfDoctor(UUID doctorId) {
        return doctorRepository.existsById(doctorId)
                ? Optional.of(patientRepository.findPatientsOfDoctor(doctorId))
                : Optional.empty();
    }

    public List<Patient> findFrequentPatients(long minimum) {
        return patientRepository.findFrequentPatients(minimum);
    }

    public List<Appointment> getUpcomingAppointments(String ssNumber) {
        if (!patientRepository.existsBySsNumber(ssNumber)) {
            return List.of();
        }
        return appointmentRepository.findByPatientSsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                ssNumber,
                LocalDate.now(),
                List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED));
    }

    public Patient createPatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public Patient updatePatient(UUID id, Patient patientDetails) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        patient.setFirstName(patientDetails.getFirstName());
        patient.setLastName(patientDetails.getLastName());
        patient.setDateOfBirth(patientDetails.getDateOfBirth());

        return patientRepository.save(patient);
    }

    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
}