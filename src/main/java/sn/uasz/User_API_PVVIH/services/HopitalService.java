package sn.uasz.User_API_PVVIH.services;

import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import sn.uasz.User_API_PVVIH.dtos.HopitalDto;
import sn.uasz.User_API_PVVIH.entities.Hopital;
import sn.uasz.User_API_PVVIH.entities.User;
import sn.uasz.User_API_PVVIH.mappers.AdminMapper;
import sn.uasz.User_API_PVVIH.repositories.HopitalRepository;
import sn.uasz.User_API_PVVIH.repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HopitalService {

    private final HopitalRepository hopitalRepository;
    private final AdminMapper adminMapper;
    private final UserRepository userRepository;

    public HopitalService(HopitalRepository hopitalRepository, AdminMapper adminMapper,
                         UserRepository userRepository) {
        this.hopitalRepository = hopitalRepository;
        this.adminMapper = adminMapper;
        this.userRepository = userRepository;
    }

    public List<HopitalDto> getAllHospitals() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Vérifier si l'utilisateur est ADMIN
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent consulter la liste des hôpitaux");
        }

        return hopitalRepository.findAll().stream()
                .map(adminMapper::hopitalToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public HopitalDto creerHopital(HopitalDto dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        // Vérifier le privilège ADMIN
        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent créer des hôpitaux");
        }

        // Vérifier que le nom est fourni
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new RuntimeException("Le nom de l'hôpital est obligatoire");
        }

        // Vérifier si un hôpital avec le même nom existe déjà dans la même ville
        if (hopitalRepository.existsByNomAndVille(dto.getNom(), dto.getVille())) {
            throw new RuntimeException("Un hôpital avec ce nom existe déjà dans cette ville: " + dto.getNom());
        }

        Hopital hopital = adminMapper.dtoToHopital(dto);
        
        // Définir l'état actif par défaut si non spécifié
        if (dto.getActive() == null) {
            hopital.setActive(true);
        }

        Hopital savedHopital = hopitalRepository.save(hopital);

        return adminMapper.hopitalToDto(savedHopital);
    }

    @Transactional
    public HopitalDto modifierHopital(Long id, HopitalDto dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        // Vérifier le privilège ADMIN
        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent modifier des hôpitaux");
        }

        Hopital existingHopital = hopitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hôpital non trouvé avec ID: " + id));

        // Vérifier si le nouveau nom existe déjà dans la même ville (sauf pour l'hôpital actuel)
        if (!existingHopital.getNom().equals(dto.getNom()) || 
            !existingHopital.getVille().equals(dto.getVille())) {
            
            if (hopitalRepository.existsByNomAndVilleAndIdNot(dto.getNom(), dto.getVille(), id)) {
                throw new RuntimeException("Un hôpital avec ce nom existe déjà dans cette ville: " + dto.getNom());
            }
        }

        // Mettre à jour les champs de l'hôpital
        existingHopital.setNom(dto.getNom());
        existingHopital.setPays(dto.getPays());
        existingHopital.setVille(dto.getVille());
        
        if (dto.getActive() != null) {
            existingHopital.setActive(dto.getActive());
        }

        Hopital updatedHopital = hopitalRepository.save(existingHopital);
        return adminMapper.hopitalToDto(updatedHopital);
    }

    @Transactional
    public void supprimerHopital(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        // Vérifier le privilège ADMIN
        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent supprimer des hôpitaux");
        }

        Hopital hopital = hopitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hôpital non trouvé avec ID: " + id));

        // Vérifier si l'hôpital a des médecins associés
        boolean hasDoctors = hopitalRepository.countDoctorsByHospital(id) > 0;
        if (hasDoctors) {
            throw new RuntimeException("Impossible de supprimer l'hôpital : des médecins y sont associés");
        }

        // Vérifier si l'hôpital a des assistants sociaux associés
        boolean hasAssistants = hopitalRepository.countAssistantsByHospital(id) > 0;
        if (hasAssistants) {
            throw new RuntimeException("Impossible de supprimer l'hôpital : des assistants sociaux y sont associés");
        }

        // Supprimer l'hôpital
        hopitalRepository.delete(hopital);
    }

    public HopitalDto getHopitalById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent consulter les détails d'un hôpital");
        }

        Hopital hopital = hopitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hôpital non trouvé avec ID: " + id));

        return adminMapper.hopitalToDto(hopital);
    }

    public boolean existsById(Long id) {
        return hopitalRepository.existsById(id);
    }

    public long countHospitals() {
        return hopitalRepository.count();
    }

    // Méthode pour trouver les hôpitaux par pays
    public List<HopitalDto> getHospitalsByCountry(String pays) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent consulter cette liste");
        }

        return hopitalRepository.findByPays(pays).stream()
                .map(adminMapper::hopitalToDto)
                .collect(Collectors.toList());
    }

    // Méthode pour trouver les hôpitaux par ville
    public List<HopitalDto> getHospitalsByCity(String ville) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent consulter cette liste");
        }

        return hopitalRepository.findByVille(ville).stream()
                .map(adminMapper::hopitalToDto)
                .collect(Collectors.toList());
    }

    // Méthode pour activer/désactiver un hôpital
    @Transactional
    public HopitalDto toggleHospitalStatus(Long id, boolean active) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur authentifié introuvable"));

        // Vérifier le privilège ADMIN
        if (!"ADMIN".equalsIgnoreCase(currentUser.getProfil())) {
            throw new RuntimeException("Seuls les administrateurs peuvent modifier le statut des hôpitaux");
        }

        Hopital hopital = hopitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hôpital non trouvé avec ID: " + id));

        hopital.setActive(active);
        Hopital updatedHopital = hopitalRepository.save(hopital);

        return adminMapper.hopitalToDto(updatedHopital);
    }
}