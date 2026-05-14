public class PetStatus {
    private final int id;
    private String petName;
    private int hunger;
    private int happiness;
    private int health;

    public PetStatus(int id, String petName, int hunger, int happiness, int health) {
        this.id = id;
        this.petName = petName;
        this.hunger = hunger;
        this.happiness = happiness;
        this.health = health;
    }

    public int getId() {
        return id;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        String normalizedName = petName.trim();
        if (!normalizedName.isEmpty()) {
            this.petName = normalizedName;
        }
    }

    public int getHunger() {
        return hunger;
    }

    public int getHappiness() {
        return happiness;
    }

    public int getHealth() {
        return health;
    }

    public void feed() {
        hunger = clamp(hunger - 20);
        happiness = clamp(happiness + 5);
    }

    public void play() {
        hunger = clamp(hunger + 15);
        happiness = clamp(happiness + 20);
    }

    public void rest() {
        hunger = clamp(hunger + 5);
        health = clamp(health + 15);
    }

    public void nextTurn() {
        hunger = clamp(hunger + 10);
        happiness = clamp(happiness - 5);

        if (hunger > 80) {
            health = clamp(health - 10);
        }

        if (happiness < 20) {
            health = clamp(health - 5);
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    private int clamp(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > 100) {
            return 100;
        }
        return value;
    }
}
