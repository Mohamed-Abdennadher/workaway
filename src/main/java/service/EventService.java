    package service;

    import entities.Evenement;
    import entities.Skill;
    import entities.User;
    import entities.UserSession;
    import enums.Role;
    import enums.TypeEvenement;
    import utils.DataSource;

    import java.sql.*;
    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;
    import java.util.stream.Collectors;

    public class EventService implements IService<Evenement>{
        private Connection cnx;
        List<User> users = new ArrayList<>() ;

        public EventService() {
            this.cnx = DataSource.getInstance().getConnection();
        }


        @Override
        public void ajouter(Evenement e) {
            try {
                String req = "INSERT INTO evenement (nomEvent, description, type, dateDebut, dateFin, maxParticipants, currentParticipants, id_user) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
                pstmt.setString(1, e.getNomEvent());
                pstmt.setString(2, e.getDescription());
                pstmt.setString(3, e.getType().toString());
                pstmt.setTimestamp(4, Timestamp.valueOf(e.getDateDebut()));
                pstmt.setTimestamp(5, Timestamp.valueOf(e.getDateFin()));
                pstmt.setInt(6, e.getMaxParticipants());
                pstmt.setInt(7, e.getCurrentParticipants());

                // ✅ Store the creator's ID
                String userId = UserSession.getInstance().getUser().getId();
                pstmt.setString(8, userId);

                pstmt.executeUpdate();

                // Retrieve the generated event ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int eventId = rs.getInt(1);
                    e.setIdEvent(eventId);
                    ajouterSkills(e);
                }



            } catch (SQLException ex) {
                System.out.println("Erreur lors de l'ajout de l'événement : " + ex.getMessage());
            }
        }


        private void ajouterSkills(Evenement e) throws SQLException {
            String req = "INSERT INTO evenement_skills (evenement_id, skill_id) VALUES (?, ?)";
            PreparedStatement pstmt = cnx.prepareStatement(req);

            for (Skill skill : e.getSkillsRequired()) {
                // Vérifier que le skill_id existe dans la table skill avant de l'insérer
                if (skillExists(skill.getId())) {
                    pstmt.setInt(1, e.getIdEvent());
                    pstmt.setInt(2, skill.getId());
                    pstmt.executeUpdate();
                } else {
                    System.out.println("La compétence avec l'ID " + skill.getId() + " n'existe pas dans la table skill.");
                }
            }
        }

        private boolean skillExists(int skillId) throws SQLException {
            String query = "SELECT COUNT(*) FROM skill WHERE id = ?";
            PreparedStatement pstmt = cnx.prepareStatement(query);
            pstmt.setInt(1, skillId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }



        @Override
        public void modifier(Evenement evenement) {

            String requete = "UPDATE evenement SET nomEvent=?, description=?, type=?, dateDebut=?, dateFin=?, maxParticipants=?, currentParticipants=? WHERE idEvent=?";

            try {
                // Log the query for debugging purposes
                System.out.println("Executing update query: " + requete);

                // Prepare the statement
                PreparedStatement pst = cnx.prepareStatement(requete);

                // Set the parameters for the query
                pst.setString(1, evenement.getNomEvent());
                pst.setString(2, evenement.getDescription());
                pst.setString(3, evenement.getType().toString());  // Assuming TypeEvenement is an enum, adjust if necessary
                pst.setTimestamp(4, Timestamp.valueOf(evenement.getDateDebut()));  // Convert LocalDateTime to Timestamp
                pst.setTimestamp(5, Timestamp.valueOf(evenement.getDateFin()));    // Convert LocalDateTime to Timestamp
                pst.setInt(6, evenement.getMaxParticipants());
                pst.setInt(7, evenement.getCurrentParticipants());
                pst.setInt(8, evenement.getIdEvent()); // Assuming id_event is the unique identifier for the event

                // Execute the update query
                int rowsAffected = pst.executeUpdate();

                // Check if the update was successful
                if (rowsAffected > 0) {
                    System.out.println("Événement mis à jour avec succès.");
                } else {
                    System.out.println("Aucun événement trouvé ou l'événement n'a pas été mis à jour.");
                }

            } catch (SQLException e) {
                System.out.println("Erreur lors de la mise à jour de l'événement : " + e.getMessage());
            }
        }


        @Override
        public void supprimer(int idEvenement) {
            String requete = "DELETE FROM evenement WHERE idEvent = ?";

            try {
                // Préparer la requête
                PreparedStatement pst = cnx.prepareStatement(requete);
                pst.setInt(1, idEvenement); // Définir le paramètre ID

                // Exécuter la suppression
                int rowsAffected = pst.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Événement avec l'ID " + idEvenement + " supprimé avec succès.");
                } else {
                    System.out.println("Aucun événement avec l'ID " + idEvenement + " trouvé.");
                }

            } catch (SQLException e) {
                System.out.println("Erreur lors de la suppression : " + e.getMessage());
            }
        }



        @Override
        public Evenement getOne(Evenement evenement) {
            throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
        }

        @Override
        public List<Evenement> getAll() {
            Map<Integer, Evenement> evenementMap = new HashMap<>();
            String requete = "SELECT e.*, s.id AS skill_id, s.nom AS skill_name " +
                    "FROM evenement e " +
                    "LEFT JOIN evenement_skills es ON e.idEvent = es.evenement_id " +
                    "LEFT JOIN skill s ON es.skill_id = s.id";

            try (PreparedStatement pst = cnx.prepareStatement(requete);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    int eventId = rs.getInt("idEvent");
                    Evenement evenement = evenementMap.get(eventId);

                    if (evenement == null) {
                        evenement = new Evenement();
                        evenement.setIdEvent(eventId);
                        evenement.setNomEvent(rs.getString("nomEvent"));
                        evenement.setDescription(rs.getString("description"));
                        evenement.setType(TypeEvenement.valueOf(rs.getString("type")));
                        evenement.setDateDebut(rs.getTimestamp("dateDebut").toLocalDateTime());
                        evenement.setDateFin(rs.getTimestamp("dateFin").toLocalDateTime());
                        evenement.setMaxParticipants(rs.getInt("maxParticipants"));
                        evenement.setCurrentParticipants(rs.getInt("currentParticipants"));
                        evenement.setSkillsRequired(new ArrayList<>());
                        evenementMap.put(eventId, evenement);
                    }

                    // Ajouter les compétences si elles existent
                    int skillId = rs.getInt("skill_id");
                    if (skillId > 0) {
                        Skill skill = new Skill();
                        skill.setId(skillId);
                        skill.setName(rs.getString("skill_name"));
                        evenement.getSkillsRequired().add(skill);
                    }
                }

            } catch (SQLException e) {
                System.out.println("Erreur lors de la récupération des événements : " + e.getMessage());
            }

            // Retourner la liste des événements
            return new ArrayList<>(evenementMap.values());
        }


        public List<Skill> getAllSkills() {
            List<Skill> skills = new ArrayList<>();
            try {
                String sql = "SELECT * FROM skill";  // Correct table name
                PreparedStatement stmt = cnx.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Skill skill = new Skill();
                    skill.setId(rs.getInt("id"));
                    skill.setName(rs.getString("nom"));  // Correct column name: "nom"
                    skills.add(skill);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return skills;
        }




        public void ajouterParticipant(int eventId, String userId) {
            String checkQuery = "SELECT * FROM userevenement_event WHERE id_event = ? AND id_user = ?";
            String insertQuery = "INSERT INTO userevenement_event (id_event, id_user) VALUES (?, ?)";
            String updateQuery = "UPDATE evenement SET currentParticipants = currentParticipants + 1 WHERE idEvent = ?";

            try (
                    PreparedStatement checkStmt = cnx.prepareStatement(checkQuery);
                    PreparedStatement insertStmt = cnx.prepareStatement(insertQuery);
                    PreparedStatement updateStmt = cnx.prepareStatement(updateQuery) // ✅ Correction ici (fermeture correcte)
            ) {
                // Vérifier si l'utilisateur est déjà inscrit
                checkStmt.setInt(1, eventId);
                checkStmt.setString(2, userId);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    System.out.println("Utilisateur déjà inscrit à cet événement.");
                    return;
                }

                // Ajouter l'utilisateur à l'événement
                insertStmt.setInt(1, eventId);
                insertStmt.setString(2, userId);
                insertStmt.executeUpdate();

                // Mettre à jour le nombre actuel de participants
                updateStmt.setInt(1, eventId);
                updateStmt.executeUpdate();

                System.out.println("L'utilisateur a rejoint l'événement avec succès !");
            } catch (SQLException e) {
                System.out.println("Erreur lors de l'ajout du participant : " + e.getMessage());
            }
        }



        public boolean estDejaInscrit(int eventId, String userId) {
            String checkQuery = "SELECT COUNT(*) FROM userevenement_event WHERE id_event = ? AND id_user = ?";

            try (PreparedStatement checkStmt = cnx.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, eventId);
                checkStmt.setString(2, userId);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt(1) > 0; // Retourne true si l'utilisateur est déjà inscrit
                }
            } catch (SQLException e) {
                System.out.println("Erreur lors de la vérification d'inscription : " + e.getMessage());
            }
            return false;
        }

        public List<Evenement> getEventsForUser(String userId) {
            List<Evenement> events = new ArrayList<>();
            String sql = "SELECT e.* \n" +
                    "FROM evenement e  \n" +
                    "JOIN userevenement_event ue ON e.idEvent = ue.id_event  \n" +
                    "WHERE ue.id_user = ?;\n";

            try (
                 PreparedStatement stmt = cnx.prepareStatement(sql)) {

                stmt.setString(1, userId); // Set the logged-in user ID
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Evenement event = new Evenement(
                            rs.getInt("idEvent"),
                            rs.getString("nomEvent"),
                            TypeEvenement.valueOf(rs.getString("type")),
                            rs.getString("description"),
                            rs.getTimestamp("dateDebut").toLocalDateTime(),
                            rs.getTimestamp("dateFin").toLocalDateTime()
                    );
                    events.add(event);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return events;
        }


        public List<Evenement> getEventsCreatedByUser(String userId) {
            List<Evenement> events = new ArrayList<>();
            String sql = "SELECT * FROM evenement WHERE id_user = ?"; // ✅ Get only events created by the user

            try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
                stmt.setString(1, userId);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    Evenement event = new Evenement(
                            rs.getInt("idEvent"),
                            rs.getString("nomEvent"),
                            TypeEvenement.valueOf(rs.getString("type")),
                            rs.getString("description"),
                            rs.getTimestamp("dateDebut").toLocalDateTime(),
                            rs.getTimestamp("dateFin").toLocalDateTime(),
                            rs.getString("id_user") // ✅ Get event creator ID
                    );
                    events.add(event);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return events;
        }


        //////PI mailling Notification



        /////evenement cherche skiilll
        public List<Evenement> getEventsMatchingUserSkills(String userId) {
            List<Evenement> matchedEvents = new ArrayList<>();

            String sql = "SELECT DISTINCT e.* FROM evenement e " +
                    "JOIN evenement_skills es ON e.idEvent = es.evenement_id " +
                    "JOIN user_skill us ON es.skill_id = us.skill_id " +
                    "WHERE us.user_id = ?";

            try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
                stmt.setString(1, userId);

                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Evenement event = new Evenement(
                            rs.getInt("idEvent"),
                            rs.getString("nomEvent"),
                            TypeEvenement.valueOf(rs.getString("type")),
                            rs.getString("description"),
                            rs.getTimestamp("dateDebut").toLocalDateTime(),
                            rs.getTimestamp("dateFin").toLocalDateTime()
                    );
                    matchedEvents.add(event);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return matchedEvents;
        }


        public void notifyUsersAboutNewEvent(Evenement event) {
            UserServise userService = new UserServise();
            EmailService emailService = new EmailService();

            List<User> users = userService.getUsersWithMatchingSkills(event.getSkillsRequired());

            if (users.isEmpty()) {
                System.out.println("🚨 No users found with matching skills!");
            } else {
                System.out.println("✅ Users found: " + users.size());
            }

            System.out.println("Users to notify for event: " + event.getNomEvent());
            for (User user : users) {
                System.out.println("Notifying: " + user.getName() + " " + user.getEmail());

                // 📧 Email details
                String subject = "🚀 New Event: " + event.getNomEvent();
                String emailBody = "Dear " + user.getName() + ",\n\n" +
                        "We are excited to inform you that a new event aligning with your skills has just been created on Workaway!\n\n" +
                        "🔹 Event Name: " + event.getNomEvent() + "\n" +
                        "📅 Date: " + event.getDateDebut().toLocalDate() + " - " + event.getDateFin().toLocalDate() + "\n" +
                        "📝 Description: " + event.getDescription() + "\n" +
                        "👥 Max Participants: " + event.getMaxParticipants() + "\n\n" +
                        "This is a great opportunity for you to expand your knowledge, connect with professionals, and showcase your skills.\n\n" +
                        "Seats are limited! Secure your spot now by registering through the platform.\n\n" +
                        "If you have any questions, feel free to reach out to us.\n\n" +
                        "Best regards,\n" +
                        "The Workaway Team\n" +
                        "📩 support@workaway.com | 🌍 www.workaway.com";

                emailService.sendEmail(user.getEmail(), "🚀 Exciting Opportunity! A New Event Matches Your Skills", emailBody);

            }
        }






    }
