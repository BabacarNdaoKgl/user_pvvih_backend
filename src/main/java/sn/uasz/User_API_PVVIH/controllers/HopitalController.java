package sn.uasz.User_API_PVVIH.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.uasz.User_API_PVVIH.dtos.HopitalDto;
import sn.uasz.User_API_PVVIH.services.HopitalService;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3002")
@RequestMapping("/api/hospitaux")
public class HopitalController {

    private final HopitalService hopitalService;

    public HopitalController(HopitalService hopitalService) {
        this.hopitalService = hopitalService;
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/tous")
    public ResponseEntity<List<HopitalDto>> getAllHospitals() {
        return ResponseEntity.ok(hopitalService.getAllHospitals());
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<HopitalDto> createHospital(@Valid @RequestBody HopitalDto hopitalDto) {
        return ResponseEntity.ok(hopitalService.creerHopital(hopitalDto));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<HopitalDto> updateHospital(@PathVariable Long id, @Valid @RequestBody HopitalDto hopitalDto) {
        return ResponseEntity.ok(hopitalService.modifierHopital(id, hopitalDto));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospital(@PathVariable Long id) {
        hopitalService.supprimerHopital(id);
        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<HopitalDto> getHospitalById(@PathVariable Long id) {
        return ResponseEntity.ok(hopitalService.getHopitalById(id));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/count")
    public ResponseEntity<Long> countHospitals() {
        return ResponseEntity.ok(hopitalService.countHospitals());
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pays/{pays}")
    public ResponseEntity<List<HopitalDto>> getHospitalsByCountry(@PathVariable String pays) {
        return ResponseEntity.ok(hopitalService.getHospitalsByCountry(pays));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ville/{ville}")
    public ResponseEntity<List<HopitalDto>> getHospitalsByCity(@PathVariable String ville) {
        return ResponseEntity.ok(hopitalService.getHospitalsByCity(ville));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<HopitalDto> toggleHospitalStatus(@PathVariable Long id, @RequestParam boolean active) {
        return ResponseEntity.ok(hopitalService.toggleHospitalStatus(id, active));
    }


}