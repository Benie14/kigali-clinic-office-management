package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.SpecializationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SpecializationService {

    private final SpecializationRepository specializationRepository;

    public SpecializationService(SpecializationRepository specializationRepository) {
        this.specializationRepository = specializationRepository;
    }

    public List<Specialization> getAllSpecializations() {
        return specializationRepository.findAll();
    }

    public List<Specialization> findUnusedSpecializations() {
        return specializationRepository.findUnusedSpecializations();
    }

    public Optional<Specialization> getSpecializationById(UUID id) {
        return specializationRepository.findById(id);
    }

    public Specialization createSpecialization(Specialization specialization) {
        return specializationRepository.save(specialization);
    }

    public Specialization updateSpecialization(UUID id, Specialization specializationDetails) {
        return specializationRepository.findById(id).map(spec -> {
            spec.setName(specializationDetails.getName());
            return specializationRepository.save(spec);
        }).orElseThrow(() -> new RuntimeException("Specialization not found with id " + id));
    }

    public void deleteSpecialization(UUID id) {
        specializationRepository.deleteById(id);
    }
}