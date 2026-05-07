package fun.cblf.happyGhastAirport.model;

public final class Airport {
    private final String id;
    private String world;
    private Cuboid region;
    private BlockPos console;
    private SerializedLocation spawn;

    public Airport(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String world() {
        return world;
    }

    public void world(String world) {
        this.world = world;
    }

    public Cuboid region() {
        return region;
    }

    public void region(Cuboid region) {
        this.region = region;
    }

    public BlockPos console() {
        return console;
    }

    public void console(BlockPos console) {
        this.console = console;
    }

    public SerializedLocation spawn() {
        return spawn;
    }

    public void spawn(SerializedLocation spawn) {
        this.spawn = spawn;
    }
}

