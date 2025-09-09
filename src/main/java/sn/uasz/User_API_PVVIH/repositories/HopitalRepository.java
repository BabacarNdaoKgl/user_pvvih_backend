package sn.uasz.User_API_PVVIH.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.uasz.User_API_PVVIH.entities.Hopital;

import java.util.List;
import java.util.Optional;

public interface HopitalRepository extends JpaRepository<Hopital, Long> {

    boolean existsByNomAndVille(String nom, String ville);

    boolean existsByNomAndVilleAndIdNot(String nom, String ville, Long id);

    List<Hopital> findByPays(String pays);

    List<Hopital> findByVille(String ville);

    @Query("SELECT COUNT(d) FROM Doctor d WHERE d.hopital.id = :hospitalId")
    long countDoctorsByHospital(@Param("hospitalId") Long hospitalId);

    @Query("SELECT COUNT(a) FROM AssistantSocial a WHERE a.hopital.id = :hospitalId")
    long countAssistantsByHospital(@Param("hospitalId") Long hospitalId);
    List<Hopital> findByActiveTrue();
    Optional<Hopital> findByNom(String nom);
}