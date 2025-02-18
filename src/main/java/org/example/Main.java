package org.example;

import entities.Entreprise;
import entities.Type_contrat;
import service.EntrepriseService;
import entities.Offre;
import service.OfferService;

import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Créer une instance du service
        EntrepriseService entrepriseService = new EntrepriseService();
        OfferService offerService = new OfferService();

        // 2. Créer une entreprise test
        Entreprise e = new Entreprise();
        e.setNom_entreprise("BB");
        e.setEmail_contact("hammza@brb.com");
        e.setAdresse("tunis");
        e.setDescription("java");
        e.setSecteur_activite("jjjavva");
        e.setSite_web("eeeee");
        e.setTel_contact("99988222");

        // 3. Ajouter l'entreprise à la base de données
        entrepriseService.ajouter(e);

        // 4. Afficher l'entreprise ajoutée
        System.out.println("Entreprise ajoutée avec ID : " + e.getId_entreprise());
        System.out.println("Nom de l'entreprise ajoutée : " + e.getNom_entreprise());
        System.out.println("------------------------------------------------------------------------");

        // 5. Récupérer toutes les entreprises
        List<Entreprise> allEntreprises = entrepriseService.getAll();

        // 6. Afficher toutes les entreprises
        System.out.println("Liste des entreprises : ");
        for (Entreprise en : allEntreprises) {
            System.out.println("ID de l'entreprise : " + en.getId_entreprise());
            System.out.println("Nom de l'entreprise : " + en.getNom_entreprise());
            System.out.println("Email : " + en.getEmail_contact());
            System.out.println("Téléphone : " + en.getTel_contact());
            System.out.println("Adresse : " + en.getAdresse());
            System.out.println("Site Web : " + en.getSite_web());
            System.out.println("Description : " + en.getDescription());
            System.out.println("-----------------------------------------");
        }



        System.out.println("------------------------------------------------------------------------");

        // 7. Ajouter une offre associée à l'entreprise
        Offre offre = new Offre();
        offre.setTitre_offre("Développeur WEBB");
        offre.setDescription("Nous recherchons un développeur WEBBbbb junior");
        offre.setSalaire(6600);
        offre.setType_contrat(Type_contrat.CDD);
        offre.setLocalisation("FRANCE");
        offre.setDate_pub(LocalDateTime.of(2026, 2, 15 , 15, 0));
        offre.setDate_exp(LocalDateTime.of(2029, 2, 15 , 15, 0));
        offre.setNbr_employes_requis(10);

        offre.setId_entreprise(e.getId_entreprise()); // Passer l'ID de l'entreprise

        offerService.ajouter(offre); // Utiliser l'instance de OfferService

        System.out.println("Offre ajoutée avec ID : " + offre.getId_offre());
        System.out.println("Offre ajoutée avec Titre : " + offre.getTitre_offre());
        System.out.println("Offre ajoutée par l'entreprise qui a le nom : " + e.getNom_entreprise() + " et l'id = " + e.getId_entreprise());



        System.out.println("------------------------------------------------------------------------");

        // 8. Récupérer et afficher toutes les offres
        List<Offre> allOffres = offerService.getAll(); // Utiliser l'instance
        System.out.println("Liste des offres : ");
        for (Offre o : allOffres) {
            // Retrieve the entreprise corresponding to the offer's id_entreprise
            Entreprise associatedEntreprise = entrepriseService.getById(o.getId_entreprise());

            System.out.println("ID de l'offre : " + o.getId_offre());
            System.out.println("Titre : " + o.getTitre_offre());
            System.out.println("Description : " + o.getDescription());
            System.out.println("Salaire : " + o.getSalaire());
            System.out.println("Type_contrat : " + o.getType_contrat());
            System.out.println("Localisation : " + o.getLocalisation());
            System.out.println("Date_pub : " + o.getDate_pub());
            System.out.println("Date_exp : " + o.getDate_exp());
            System.out.println("Nbr_employes_requis : " + o.getNbr_employes_requis());

            // Display the correct entreprise name and ID
            if (associatedEntreprise != null) {
                System.out.println("Offre ajoutée par l'entreprise : " + associatedEntreprise.getNom_entreprise() + " (ID: " + associatedEntreprise.getId_entreprise() + ")");
            } else {
                System.out.println("Entreprise associée non trouvée pour l'offre.");
            }

            System.out.println("Valeur du type de contrat : " + o.getType_contrat().name());
            System.out.println("-----------------------------------------");
        }
        // Delete an offer
        //offerService.supprimer(?);

        //  Delete an entreprise witH HERE OFFRE
       // entrepriseService.supprimer(?);



        /*
        // Create a new Offer object with updated data
        Offre updatedOffre = new Offre();
        updatedOffre.setId_offre(22);  // Assuming offer with ID 1 exists
        updatedOffre.setTitre_offre("Développeur Full Stack");
        updatedOffre.setDescription("Nous recherchons un développeur full stack expérimenté");
        updatedOffre.setSalaire(5000);
        updatedOffre.setType_contrat(Type_contrat.CDI);
        updatedOffre.setLocalisation("Paris");
        updatedOffre.setDate_pub(LocalDateTime.of(2025, 2, 20, 10, 0));
        updatedOffre.setDate_exp(LocalDateTime.of(2026, 2, 20, 10, 0));
        updatedOffre.setNbr_employes_requis(3);


        // Update the offer
        offerService.modifier(updatedOffre);
        */

        /*
        // Create a new Entreprise object with updated data
        Entreprise updatedEntreprise = new Entreprise();
        updatedEntreprise.setId_entreprise(68);  // Assuming entreprise with ID 1 exists
        updatedEntreprise.setNom_entreprise("Tech Solutions");
        updatedEntreprise.setEmail_conact("contact@techsolutions.com");
        updatedEntreprise.setTel_contact("99887766");
        updatedEntreprise.setSecteur_activite("Software Development");
        updatedEntreprise.setAdresse("10 Avenue Champs-Élysées, Paris");
        updatedEntreprise.setSite_web("https://techsolutions.com");
        updatedEntreprise.setDiscription("A leading software development company specializing in web and mobile solutions.");

        // Update the entreprise
        entrepriseService.modifier(updatedEntreprise);

        */





    }
}
