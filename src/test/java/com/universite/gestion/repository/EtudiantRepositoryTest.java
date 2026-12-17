package com.universite.gestion.repository;

import com.universite.gestion.model.Etudiant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository repository;

    @Test
    void enregistrerUnEtudiantLuiAttribueUnIdentifiant() {

        Etudiant etudiant = repository.save(
                new Etudiant("Sara Alaoui", "sara@univ.ma")
        );

        assertNotNull(etudiant.getId());
        assertEquals(1, repository.count());
    }

    @Test
    void deuxEtudiantsNePeuventPasAvoirLeMemeEmail() {

        repository.saveAndFlush(
                new Etudiant("Sara Alaoui", "sara@univ.ma")
        );

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(
                        new Etudiant("Autre Nom", "sara@univ.ma")
                )
        );
    }

    @Test
    void supprimerUnEtudiant() {

        Etudiant etudiant = repository.save(
                new Etudiant("Karim", "karim@univ.ma")
        );

        repository.deleteById(etudiant.getId());

        assertTrue(repository.findAll().isEmpty());
    }
}