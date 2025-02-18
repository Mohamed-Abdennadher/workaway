package entities;

public enum Type_contrat {
    CDI("Contrat à Durée Indéterminée"),
    CDD("Contrat à Durée Déterminée"),
    INTERIM("Contrat d'intérim"),
    MISSION("Contrat de mission"),
    APPRENTISSAGE("Contrat d'apprentissage"),
    PROFESSIONNALISATION("Contrat de professionnalisation"),
    SAISONNIER("Contrat saisonnier"),
    ESSAI("Contrat à l’essai"),
    FREELANCE("Contrat de freelance / prestation de services"),
    PORTAGE_SALARIAL("Contrat de portage salarial");

    private final String description;

    Type_contrat(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
