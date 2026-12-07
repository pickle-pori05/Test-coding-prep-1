// The 3 fixed meeting rooms (Note.md: Assumptions 2, Data → Room)
public enum Room {
    ALPHA("01", "Alpha"),
    BETA("02", "Beta"),
    GAMMA("03", "Gamma");

    private final String id;
    private final String name;

    Room(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    // Find a room by its id ("01", "02", "03"). Returns null if unknown.
    public static Room fromId(String id) {
        for (Room room : values()) {
            if (room.id.equals(id)) {
                return room;
            }
        }
        return null;
    }
}