package io.github.wkeremtech.gravemark;

/** One death. Plain data and maths, so it can be tested without the game. */
public final class Grave {
    /** Dropped items vanish after five minutes of being loaded. */
    public static final int ITEM_LIFE = 6000;
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    public String dimension = "";
    public int x;
    public int y;
    public int z;
    public long when;
    public String cause = "";
    public int ticksLeft = ITEM_LIFE;
    public boolean inVoid;
    public boolean closed;

    /** Counts down one tick, but only while the player keeps the items' chunk ticking. */
    public void age(String playerDimension, double playerX, double playerZ, int simulationDistance) {
        if (ticksLeft <= 0 || !dimension.equals(playerDimension)) return;
        int dx = Math.abs((x >> 4) - ((int) Math.floor(playerX) >> 4));
        int dz = Math.abs((z >> 4) - ((int) Math.floor(playerZ) >> 4));
        if (Math.max(dx, dz) <= simulationDistance) ticksLeft--;
    }

    public double distance(double px, double py, double pz) {
        double dx = x + 0.5 - px;
        double dy = y - py;
        double dz = z + 0.5 - pz;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Arrow from the player's point of view. {@code yaw} is the game's own: 0 looks south, 90 looks west. */
    public String arrow(double px, double pz, float yaw) {
        double target = Math.toDegrees(Math.atan2(-(x + 0.5 - px), z + 0.5 - pz));
        double turn = ((target - yaw) % 360 + 360) % 360;
        return ARROWS[(int) Math.round(turn / 45) % 8];
    }

    public String clock() {
        int seconds = (ticksLeft + 19) / 20;
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    public String coordinates() {
        return x + " " + y + " " + z;
    }
}
