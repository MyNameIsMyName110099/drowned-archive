package drownedarchive.character;

/*
 * Anything that can fight: the player and every creature. Health always stays between
 * 0 and the maximum, so no other class has to check that.
 * (Not called Character, so it can't be confused with java.lang.Character.)
 */
public abstract class Combatant {
    private final String name;
    private final int maxHealth;
    private int health;

    protected Combatant(String name, int maxHealth) {
        if (maxHealth <= 0) {
            throw new IllegalArgumentException(name + " needs positive health, got " + maxHealth);
        }
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /* How much damage one hit from this fighter does. */
    public abstract int attackDamage();

    public void attack(Combatant target) {
        target.takeDamage(attackDamage());
    }

    public void takeDamage(int amount) {
        requireNotNegative(amount, "damage");
        health = Math.max(0, health - amount);
    }

    /* Returns how much health was actually restored, which is less when nearly full. */
    public int heal(int amount) {
        requireNotNegative(amount, "healing");
        int before = health;
        health = Math.min(maxHealth, health + amount);
        return health - before;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    private static void requireNotNegative(int amount, String what) {
        if (amount < 0) {
            throw new IllegalArgumentException("Negative " + what + ": " + amount);
        }
    }
}
