package org.example;

import entity.Candidature;
import entity.Visa;
import service.ServiceCandidature;
import service.ServiceVisa;

import java.util.Date;

public class Main {
    public static void main(String[] args) {
        ServiceVisa serviceVisa = new ServiceVisa();
        ServiceCandidature serviceCandidature = new ServiceCandidature();

        // Add a new Visa
        Visa visa = new Visa("Visa", new byte[]{}, new Date(), "lien_paiement", "PENDING");
        serviceVisa.ajouter(visa);

        // Retrieve all Visas
        System.out.println("All Visas:");
        serviceVisa.getAll().forEach(System.out::println);

        // Add a new Candidature
        Candidature candidature = new Candidature(1, "lien_cv");
        serviceCandidature.ajouter(candidature);

        // Retrieve all Candidatures
        System.out.println("All Candidatures:");
        serviceCandidature.getAll().forEach(System.out::println);
    }
}