package Service;

import java.util.Objects;

public final class Player {
    private final String name;
    private final Disc color;

    public Player(String name, Disc color) {
        this.name = Objects.requireNonNull(name);
        this.color = Objects.requireNonNull(color);
    }

    public String getName() { return name; }
    public Disc getColor() { return color; }
}
