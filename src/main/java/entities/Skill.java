package entities;

public class Skill {
    private int id;
    private String name;

    // Constructeur avec ID et nom de la compétence
    public Skill(int id, String name) {
        this.id = id;  // Assigner l'ID à l'attribut id
        this.name = name;
    }

    // Constructeur avec nom de la compétence uniquement (ID doit être assigné séparément)
    public Skill(String name) {
        this.name = name;
    }

    public Skill() {

    }


    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }
}
