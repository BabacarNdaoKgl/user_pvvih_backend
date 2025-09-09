package sn.uasz.User_API_PVVIH.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import sn.uasz.User_API_PVVIH.dtos.*;
import sn.uasz.User_API_PVVIH.entities.*;

@Mapper(componentModel = "spring")
public interface AdminMapper {

    AdminMapper INSTANCE = Mappers.getMapper(AdminMapper.class);

    // Assurez-vous que ces méthodes existent dans AdminMapper
    @Mapping(target = "hopitalId", source = "hopital.id")
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    @Mapping(target = "nomUtilisateur", source = "utilisateur.nom")
    @Mapping(target = "prenomUtilisateur", source = "utilisateur.prenom")
    @Mapping(target = "nationaliteUtilisateur", source = "utilisateur.nationalite")
    AssistantSocialDto assistantSocialToDto(AssistantSocial assistantSocial);

    @Mapping(target = "hopital", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    AssistantSocial dtoToAssistantSocial(AssistantSocialDto assistantSocialDto);

    // Association
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    AssociationDto associationToDto(Association association);

    @Mapping(target = "utilisateur", ignore = true)
    Association dtoToAssociation(AssociationDto associationDto);

    // Doctor
    // Doctor - avec ignore pour les champs problématiques
    @Mapping(target = "hopitalId", source = "hopital.id")
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    @Mapping(target = "nomUtilisateur", source = "utilisateur.nom")
    @Mapping(target = "prenomUtilisateur", source = "utilisateur.prenom")
    @Mapping(target = "nationaliteUtilisateur", source = "utilisateur.nationalite")
    DoctorDto doctorToDto(Doctor doctor);

    @Mapping(target = "hopital", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Doctor dtoToDoctor(DoctorDto doctorDto);

    // Hopital
    HopitalDto hopitalToDto(Hopital hopital);
    Hopital dtoToHopital(HopitalDto hopitalDto);

    // Membre
    @Mapping(target = "associationCode", source = "association.codeAssociation")
    @Mapping(target = "associationPseudo", source = "association.pseudo") // Ajoutez cette ligne
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    @Mapping(target = "nomUtilisateur", source = "utilisateur.nom")
    @Mapping(target = "prenomUtilisateur", source = "utilisateur.prenom")
    @Mapping(target = "emailUser", source = "utilisateur.username") // ou le champ email si vous en avez un
    @Mapping(target = "nomCompletUtilisateur", expression = "java(membre.getUtilisateur().getPrenom() + \" \" + membre.getUtilisateur().getNom())")
    MembreDto membreToDto(Membre membre);

    @Mapping(target = "association", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Membre dtoToMembre(MembreDto membreDto);

    // Patient

    @Mapping(target = "nomUtilisateur", source = "utilisateur.nom")
    @Mapping(target = "prenomUtilisateur", source = "utilisateur.prenom")
    @Mapping(target = "nationaliteUtilisateur", source = "utilisateur.nationalite")
    @Mapping(target = "doctorCreateCode", source = "doctorCreate.codeDoctor")
    @Mapping(target = "utilisateurId", source = "utilisateur.id")
    PatientDto patientToDto(Patient patient);

    @Mapping(target = "doctorCreate", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Patient dtoToPatient(PatientDto patientDto);

    // Méthodes utilitaires pour les IDs
    default Hopital mapHopitalId(Long id) {
        if (id == null) return null;
        return Hopital.builder().id(id).build();
    }

    default Association mapAssociationCode(String code) {
        if (code == null) return null;
        return Association.builder().codeAssociation(code).build();
    }

    default User mapUtilisateurId(Long id) {
        if (id == null) return null;
        return User.builder().id(id).build();
    }

    default Doctor mapDoctorCreateCode(String code) {
        if (code == null) return null;
        return Doctor.builder().codeDoctor(code).build();
    }
}