import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import entities.Evenement;
import entities.Formation;
import entities.Skill;
import entities.TypeEvenement;
import service.EventService;
import service.FormationService;

public class Main {
    public static void main(String[] args) {
        try {
            // 1️⃣ Créer une instance du service des événements
            EventService serviceEvenement = new EventService();

            // 2️⃣ Créer un événement test
            Evenement evenement = new Evenement();
            evenement.setNomEvent("Workshop Java");
            evenement.setDescription("Atelier de programmation Java avancée");
            evenement.setType(TypeEvenement.CONFERENCE); // Assurez-vous que TypeEvenement.CONFERENCE existe
            evenement.setDateDebut(LocalDateTime.of(2025, 2, 15, 10, 0)); // 15 Février 2025 à 10h
            evenement.setDateFin(LocalDateTime.of(2025, 2, 15, 16, 0));  // 15 Février 2025 à 16h
            evenement.setMaxParticipants(50);
            evenement.setCurrentParticipants(10);

            // 3️⃣ Ajouter des compétences requises
            List<Skill> requiredSkills = new ArrayList<>();
            requiredSkills.add(new Skill(1, "Java"));  // Compétence Java avec ID 1
            requiredSkills.add(new Skill(2, "SQL"));   // Compétence SQL avec ID 2
            evenement.setSkillsRequired(requiredSkills);

            // 4️⃣ Ajouter l'événement à la base de données
            serviceEvenement.ajouter(evenement);
            System.out.println("✅ Événement ajouté avec succès !");

            // 5️⃣ Récupérer tous les événements et les afficher
            System.out.println("\n🔍 Liste des événements disponibles :");
            List<Evenement> allEvents = serviceEvenement.getAll();
            for (Evenement ev : allEvents) {
                System.out.println("-----------------------------------------");
                System.out.println("🆔 ID de l'événement : " + ev.getIdEvent());
                System.out.println("📌 Nom de l'événement : " + ev.getNomEvent());
                System.out.println("📝 Description : " + ev.getDescription());
                System.out.println("📅 Date de début : " + ev.getDateDebut());
                System.out.println("📅 Date de fin : " + ev.getDateFin());
                System.out.println("👥 Max Participants : " + ev.getMaxParticipants());
                System.out.println("👥 Participants actuels : " + ev.getCurrentParticipants());
            }

            //------------------FORMATION-------------------------//
            // 1️⃣ Créer une instance du service des formations
            FormationService formationService = new FormationService();

            // 2️⃣ Créer une formation test
            Formation formation = new Formation();
            formation.setNomFormation("Java");
            formation.setDescription("Atelier de programmation Java pour les débutants");
            formation.setDateDebut(LocalDateTime.of(2025, 2, 15, 10, 0));
            formation.setDateFin(LocalDateTime.of(2025, 2, 15, 16, 0));
            formation.setMaxParticipants(50);
            formation.setCurrentParticipants(12);

            // 3️⃣ Ajouter la formation à la base de données
            formationService.ajouter(formation);
            System.out.println("\n✅ Formation ajoutée avec succès !");

            // 4️⃣ Récupérer toutes les formations et les afficher
            System.out.println("\n🔍 Liste des formations disponibles :");
            List<Formation> allFormation = formationService.getAll();
            for (Formation f : allFormation) {
                System.out.println("-----------------------------------------");
                System.out.println("🆔 ID de la formation : " + f.getIdFormation());
                System.out.println("📌 Nom de la formation : " + f.getNomFormation());
                System.out.println("📝 Description : " + f.getDescription());
                System.out.println("📅 Date de début : " + f.getDateDebut());
                System.out.println("📅 Date de fin : " + f.getDateFin());
                System.out.println("👥 Max Participants : " + f.getMaxParticipants());
                System.out.println("👥 Participants actuels : " + f.getCurrentParticipants());
            }
        } catch (SQLException ex) {
            System.err.println("❌ Erreur SQL : " + ex.getMessage());
        } catch (Exception ex) {
            System.err.println("❌ Erreur inattendue : " + ex.getMessage());
        }
    }
}
