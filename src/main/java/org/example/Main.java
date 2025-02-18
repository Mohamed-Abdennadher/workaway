package org.example;

import entities.User;
import entities.Reclamation;
import entities.TraitementReclamation;
import service.UserService;
import service.ReclamationService;
import service.TraitementReclamationService;

import java.sql.SQLException;
import java.sql.Timestamp;

public class Main {
    public static void main(String[] args) throws Exception {
        UserService userService = new UserService();
        ReclamationService reclamationService = new ReclamationService();
        TraitementReclamationService traitementReclamationService = new TraitementReclamationService();

        try {
            // Création de nouveaux utilisateurs (vérification d'unicité de l'email)
            User user1 = new User(1, "Chahed", "chahed@example.com", "password123", "client");
            User user2 = new User(2, "Ahmed", "ahmed@example.com", "password123", "client");

            userService.create(user1);
            userService.create(user2);

            // Création des réclamations
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
            Reclamation rec1 = new Reclamation(1, "Problème de connexion", "Impossible de se connecter à l'application", "En cours", 1, user1, timestamp);
            Reclamation rec2 = new Reclamation(2, "Erreur de facturation", "La facture ne correspond pas à l'achat", "En cours", 1, user2, timestamp);

            reclamationService.create(rec1);
            reclamationService.create(rec2);

            // Création des traitements de réclamation
            Timestamp traitementTimestamp = new Timestamp(System.currentTimeMillis());
            TraitementReclamation tr1 = new TraitementReclamation(1, rec1.getId(), user1.getId_u(), "Problème résolu", traitementTimestamp.toLocalDateTime());
            TraitementReclamation tr2 = new TraitementReclamation(2, rec2.getId(), user2.getId_u(), "Erreur corrigée", traitementTimestamp.toLocalDateTime());


            traitementReclamationService.create(tr1);
            traitementReclamationService.create(tr2);

            // Affichage de toutes les réclamations et traitements
            System.out.println("Toutes les réclamations : " + reclamationService.getAll());
            System.out.println("Tous les traitements : " + traitementReclamationService.getAll());

        } catch (SQLException e) {
            System.out.println("Erreur SQL: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erreur générale: " + e.getMessage());
        }
    }

}
