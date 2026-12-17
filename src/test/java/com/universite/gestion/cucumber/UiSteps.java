package com.universite.gestion.cucumber;

import org.openqa.selenium.remote.RemoteWebDriver;
import java.net.URI;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Soit;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;

public class UiSteps {

    @Value("${local.server.port}")
    private int port;

    private WebDriver driver;

    private String nomAjoute;

    @Before("@ui or @smoke")
    public void ouvrirLeNavigateur() throws Exception {

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--headless=new");
        options.addArguments("--window-size=1280,900");

        String remoteUrl = System.getProperty("selenium.remoteUrl");

        if (remoteUrl != null) {
            driver = new RemoteWebDriver(
                    URI.create(remoteUrl).toURL(),
                    options
            );
        } else {
            driver = new ChromeDriver(options);
        }
    }

    @After("@ui or @smoke")
    public void fermerLeNavigateur(Scenario scenario) {

        if (driver == null) {
            return;
        }

        try {
            if (scenario.isFailed()) {
                byte[] capture = ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BYTES);

                scenario.attach(capture, "image/png", "capture-echec");
            }
        } finally {
            driver.quit();
        }
    }

    @Soit("je suis sur la page d'accueil")
    public void jeSuisSurLaPageDAccueil() {
        driver.get(baseUrl());
    }

    @Quand("j'ajoute depuis l'interface l'étudiant {string} avec l'email {string}")
    public void jAjouteDepuisLInterface(String nom, String email) {

        saisir("nom", nom);
        saisir("email", email);

        driver.findElement(By.id("ajouter")).click();
    }

    @Alors("l'étudiant {string} apparaît dans la liste affichée")
    public void lEtudiantApparait(String nom) {

        attendre().until(d ->
                d.findElements(By.cssSelector("#liste .etudiant"))
                        .stream()
                        .anyMatch(li -> li.getText().contains(nom))
        );
    }

    @Alors("le message affiché est {string}")
    public void leMessageAfficheEst(String message) {

        attendre().until(d ->
                message.equals(
                        d.findElement(By.id("message")).getText()
                )
        );
    }

    // Smoke Test

    @Quand("j'ajoute depuis l'interface un étudiant avec un email unique")
    public void jAjouteUnEtudiantUnique() {

        String suffixe = String.valueOf(System.currentTimeMillis());

        nomAjoute = "Smoke " + suffixe;

        jAjouteDepuisLInterface(
                nomAjoute,
                "smoke" + suffixe + "@univ.ma"
        );
    }

    @Alors("l'étudiant ajouté apparaît dans la liste affichée")
    public void lEtudiantAjouteApparait() {
        lEtudiantApparait(nomAjoute);
    }

    private void saisir(String identifiant, String valeur) {

        if (!valeur.isEmpty()) {
            driver.findElement(By.id(identifiant)).sendKeys(valeur);
        }
    }

    private WebDriverWait attendre() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private String baseUrl() {

        String externe = System.getProperty("app.baseUrl");

        if (externe != null) {
            return externe;
        }

        if (System.getProperty("selenium.remoteUrl") != null) {
            return "http://host.docker.internal:" + port;
        }

        return "http://localhost:" + port;
    }
}