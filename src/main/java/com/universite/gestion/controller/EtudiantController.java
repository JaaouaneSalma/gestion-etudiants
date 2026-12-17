package com.universite.gestion.controller;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import com.universite.gestion.model.Etudiant;
import com.universite.gestion.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantRepository repository;

    public EtudiantController(EtudiantRepository repository) {
        this.repository = repository;
    }

    // READ : afficher tous les étudiants
    @GetMapping
    public List<Etudiant> lister() {
        return repository.findAll();
    }

    // READ : rechercher un étudiant par ID
    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> chercher(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE : ajouter un étudiant
    @PostMapping
    public ResponseEntity<?> ajouter(@RequestBody Etudiant etudiant) {

        // Vérifier le nom
        if (etudiant.getNom() == null || etudiant.getNom().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Le nom est obligatoire"));
        }

        // Vérifier le format de l'email
        if (etudiant.getEmail() == null ||
                !etudiant.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email invalide"));
        }

        // Enregistrer l'étudiant
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(repository.saveAndFlush(etudiant));

        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Cet email est déjà utilisé"));
        }
    }

    // UPDATE : modifier un étudiant
    @PutMapping("/{id}")
    public ResponseEntity<Etudiant> modifier(
            @PathVariable Long id,
            @RequestBody Etudiant etudiant) {

        return repository.findById(id)
                .map(ancien -> {
                    ancien.setNom(etudiant.getNom());
                    ancien.setEmail(etudiant.getEmail());

                    return ResponseEntity.ok(repository.save(ancien));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE : supprimer un étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}