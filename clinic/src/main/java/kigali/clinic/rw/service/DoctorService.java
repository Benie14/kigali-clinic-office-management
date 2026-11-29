package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final SpecializationRepository specializationRepository;
    private final OfficeRepository officeRepository;

    public DoctorService(DoctorRepository doctorRepository, 
                           SpecializationRepository specializationRepository, 
                           OfficeRepository officeRepository) {
        this.doctorRepository = doctorRepository;
        this.specializationRepository = specializationRepository;
        this.officeRepository = officeRepository;
    }

    public Optional<Doctor> getDoctorById(UUID doctorId) {
        return doctorRepository.findById(doctorId);
    }

    public String addSpecializationToDoctor(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return "DOCTOR_NOT_FOUND";

        Specialization spec = specializationRepository.findById(specializationId).orElse(null);
        if (spec == null) return "SPEC_NOT_FOUND";

        if (doctor.getSpecializations().contains(spec)) {
            return "ALREADY_HAS_SPECIALIZATION";
        }

        doctor.getSpecializations().add(spec);
        doctorRepository.save(doctor);
        return "SUCCESS";
    }

    public String removeSpecializationFromDoctor(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return "DOCTOR_NOT_FOUND";

        Specialization spec = specializationRepository.findById(specializationId).orElse(null);
        if (spec == null) return "SPEC_NOT_FOUND";

        if (!doctor.getSpecializations().contains(spec)) {
            return "DOES_NOT_HAVE_SPECIALIZATION";
        }

        doctor.getSpecializations().remove(spec);
        doctorRepository.save(doctor);
        return "SUCCESS";
    }

    public List<Office> getFreeOffices() {
        return officeRepository.findFreeOffices();
    }

    public String moveDoctorOffice(UUID doctorId, int officeNumber) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return "DOCTOR_NOT_FOUND";

        Office office = officeRepository.findByOfficeNumber(officeNumber).orElse(null);
        if (office == null) return "OFFICE_NOT_FOUND";

        boolean taken = doctorRepository.findAll().stream()
                .anyMatch(d -> d.getOffice() != null && d.getOffice().getOfficeNumber() == officeNumber && !d.getId().equals(doctorId));
        if (taken) {
            return "OFFICE_TAKEN";
        }

        doctor.setOffice(office);
        doctorRepository.save(doctor);
        return "SUCCESS";
    }

    public List<Doctor> searchDoctorsByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return doctorRepository.searchByName(name);
    }
}