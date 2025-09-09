package sn.uasz.User_API_PVVIH.services;

import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sn.uasz.User_API_PVVIH.dtos.PatientDto;
import sn.uasz.User_API_PVVIH.entities.AssistantSocial;
import sn.uasz.User_API_PVVIH.entities.Doctor;
import sn.uasz.User_API_PVVIH.entities.Patient;
import sn.uasz.User_API_PVVIH.entities.User;
import sn.uasz.User_API_PVVIH.mappers.AdminMapper;
import sn.uasz.User_API_PVVIH.repositories.AssistantSocialRepository;
import sn.uasz.User_API_PVVIH.repositories.DoctorRepository;
import sn.uasz.User_API_PVVIH.repositories.PatientRepository;
import sn.uasz.User_API_PVVIH.repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdminMapper adminMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AssistantSocialRepository assistant;

    public PatientService(PatientRepository patientRepository, DoctorRepository doctorRepository,  AdminMapper adminMapper, UserRepository userRepository, PasswordEncoder passwordEncoder, AssistantSocialRepository assistant) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.adminMapper = adminMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.assistant = assistant;
    }

    public List<PatientDto> getAll() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Récupérer l'utilisateur courant
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        Optional<Doctor> doctorOpt = doctorRepository.findByUtilisateur_Username(username);
        Optional<AssistantSocial> assistantOpt = assistant.findByUtilisateur_Username(username);

        List<Patient> patients = new ArrayList<>();

        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            patients = patientRepository.findByDoctorCreate_CodeDoctor(doctor.getCodeDoctor());
        }
        else if("ADMIN".equalsIgnoreCase(currentUser.getProfil())){
            patients = patientRepository.findAll();
        } else if (assistantOpt.isPresent()) {
            AssistantSocial social = assistantOpt.get();
            patients = patientRepository.findAll().stream()
                    .filter(p -> p.getDoctorCreate() != null
                            && p.getDoctorCreate().getHopital().equals(social.getHopital()))
                    .toList();
        } else {
            throw new RuntimeException("Utilisateur non reconnu comme médecin ni assistant social");
        }

        return patients.stream()
                .map(adminMapper::patientToDto)
                .collect(Collectors.toList());
    }

    private String generateAlphaNumericCode(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    @Transactional
    public PatientDto create(PatientDto dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        if (!"DOCTOR".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les médecins peuvent créer des patients");
        }

        Patient patient = adminMapper.dtoToPatient(dto);

        // Attribution du médecin créateur
        if (dto.getDoctorCreateCode() != null) {
            doctorRepository.findByCodeDoctor(dto.getDoctorCreateCode())
                    .ifPresent(patient::setDoctorCreate);
        } else {
            doctorRepository.findByUtilisateur_Username(currentUser.getUsername())
                    .ifPresent(patient::setDoctorCreate);
        }

        // Gestion du username patient
        String patientUsername = dto.getUsername();
        if (patientUsername == null || patientUsername.isBlank()) {
            if (dto.getNomUtilisateur() != null && dto.getPrenomUtilisateur() != null) {
                patientUsername = (dto.getNomUtilisateur() + dto.getPrenomUtilisateur())
                        .replaceAll("\\s+", "")
                        .toLowerCase();
            } else {
                throw new RuntimeException("Le patient doit avoir un username ou nom/prénom.");
            }
        }

        // Création utilisateur patient si inexistant
        User patientUser = userRepository.findByUsername(patientUsername).orElse(null);
        if (patientUser == null) {
            patientUser = User.builder()
                    .username(patientUsername)
                    .nom(dto.getNomUtilisateur())
                    .prenom(dto.getPrenomUtilisateur())
                    .nationalite(dto.getNationalite())
                    .profil("PATIENT")
                    .active(true)
                    .password(passwordEncoder.encode(dto.getPassword()))
                    .dateCreation(LocalDateTime.now())
                    .build();
            patientUser = userRepository.save(patientUser);
        }
        patient.setUtilisateur(patientUser);

        // Génération code patient unique
        String codePatient;
        do {
            codePatient = generateAlphaNumericCode(8);
        } while (patientRepository.existsByCodePatient(codePatient));
        patient.setCodePatient(codePatient);

        // Génération pseudo unique
        String pseudo;
        do {
            pseudo = generateAlphaNumericCode(6);
        } while (patientRepository.existsByPseudo(pseudo));
        patient.setPseudo(pseudo);

        Patient savedPatient = patientRepository.save(patient);

        System.out.println("Patient user id: " +
                (patient.getUtilisateur() != null ? patient.getUtilisateur().getId() : "null"));

        return adminMapper.patientToDto(savedPatient);
    }

    @Transactional
    public PatientDto update(String codePatient, PatientDto dto) {
        Patient existing = patientRepository.findById(codePatient)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé avec codePatient: " + codePatient));

        // Met à jour les champs simples
        existing.setAdressePermanent(dto.getAdressePermanent());
        existing.setAdresseTemporaire(dto.getAdresseTemporaire());
        existing.setAge(dto.getAge());
        existing.setDateNaissance(dto.getDateNaissance());
        existing.setProfession(dto.getProfession());
        existing.setPseudo(dto.getPseudo());
        existing.setSexe(dto.getSexe());
        existing.setStatutMatrimoniale(dto.getStatutMatrimoniale());
        existing.setTelephone(dto.getTelephone());

        // Met à jour le doctorCreate si fourni
        if (dto.getDoctorCreateCode() != null) {
            doctorRepository.findByCodeDoctor(dto.getDoctorCreateCode())
                    .ifPresent(existing::setDoctorCreate);
        }

        // Mise à jour ou création de l'utilisateur lié
        String patientUsername = dto.getUsername();
        if (patientUsername == null || patientUsername.isBlank()) {
            if (dto.getNomUtilisateur() != null && dto.getPrenomUtilisateur() != null) {
                patientUsername = (dto.getNomUtilisateur() + dto.getPrenomUtilisateur())
                        .replaceAll("\\s+", "")
                        .toLowerCase();
            } else {
                throw new RuntimeException("Le patient doit être lié à un utilisateur avec un username ou nom/prénom.");
            }
        }

        User patientUser = userRepository.findByUsername(patientUsername).orElse(null);

        if (patientUser == null) {
            patientUser = User.builder()
                    .username(patientUsername)
                    .nom(dto.getNomUtilisateur())
                    .prenom(dto.getPrenomUtilisateur())
                    .nationalite(dto.getNationalite())
                    .profil("PATIENT")
                    .active(true)
                    .password(dto.getPassword() != null ? passwordEncoder.encode(dto.getPassword()) : null)
                    .dateCreation(LocalDateTime.now())
                    .build();
            patientUser = userRepository.save(patientUser);
        } else {
            patientUser.setNom(dto.getNomUtilisateur());
            patientUser.setPrenom(dto.getPrenomUtilisateur());
            patientUser.setNationalite(dto.getNationalite());
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                patientUser.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
            userRepository.save(patientUser);
        }

        existing.setUtilisateur(patientUser);

        Patient saved = patientRepository.save(existing);
        return adminMapper.patientToDto(saved);
    }

    @Transactional
    public void delete(String codePatient) {
        Patient patient = patientRepository.findById(codePatient)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé avec codePatient: " + codePatient));

        User user = patient.getUtilisateur();

        patientRepository.delete(patient);

        if (user != null) {
            boolean isReferencedInDoctor = doctorRepository.existsByUtilisateur(user);
            if (isReferencedInDoctor) {
                doctorRepository.deleteByUtilisateur(user);
            }
            userRepository.delete(user);
        }
    }
}