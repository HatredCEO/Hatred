package evil.hatred.api.module;


public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player"),
    OTHER("Other");

    private final String label;
    public String getLabel() {
        return this.label;
    }
    private Category(String label) {
        this.label = label;
    }
}

