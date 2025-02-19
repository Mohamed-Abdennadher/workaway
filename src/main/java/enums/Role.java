package enums;

public enum Role {



    ADMIN(1,"Admin"),
    REPRESENTATIVE(2,"Representative"),
    USER(3,"User");

    private final int id;        // Key
    private final String roleName;

    Role(int id, String roleName) {
        this.id = id;
        this.roleName = roleName;
    }

    public int getId() {
        return id;
    }

    public String getRoleName() {
        return roleName;
    }
}
