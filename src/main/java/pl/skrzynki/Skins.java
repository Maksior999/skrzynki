package pl.skrzynki;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

public class Skins {
    public static final String[] TYPES = {"sword", "pickaxe", "axe", "helmet", "chestplate"};
    public static final String[] TYPE_NAMES = {"Miecz", "Kilof", "Siekiera", "Helm", "Klata"};
    public static final String[] RARITIES = {"blue", "purple", "pink", "red", "gold"};
    public static final String[] SKIN_NAMES = {"Lodowy", "Ametyst", "Neon", "Krwawy", "Zloty"};
    public static final int[] COLORS = {0xFF5B8CFF, 0xFFA060FF, 0xFFFF55CC, 0xFFE03030, 0xFFFFCC33};
    // szanse jak w CS2 (na 10000)
    private static final int[] WEIGHTS = {7992, 1598, 320, 64, 26};
    private static final Random RANDOM = new Random();

    public record Skin(int type, int rarity) {
        public String id() { return TYPES[type] + "_" + RARITIES[rarity]; }
        public String label() { return TYPE_NAMES[type] + " " + SKIN_NAMES[rarity]; }
    }

    public static Skin roll() {
        int n = RANDOM.nextInt(10000);
        int rarity = 0;
        while (n >= WEIGHTS[rarity]) {
            n -= WEIGHTS[rarity];
            rarity++;
        }
        return new Skin(RANDOM.nextInt(TYPES.length), rarity);
    }

    private static ItemStack withModel(ItemStack stack, String id) {
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("skrzynki", id));
        return copy;
    }

    /** Ikona skina do GUI */
    public static ItemStack icon(Skin s) {
        ItemStack base = new ItemStack(switch (s.type()) {
            case 0 -> Items.IRON_SWORD;
            case 1 -> Items.IRON_PICKAXE;
            case 2 -> Items.IRON_AXE;
            case 3 -> Items.IRON_HELMET;
            default -> Items.IRON_CHESTPLATE;
        });
        return withModel(base, s.id());
    }

    /** Podmienia wyglad przedmiotu (tylko na Twoim ekranie) */
    public static ItemStack apply(ItemStack stack) {
        if (stack.isEmpty()) return stack;
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        if (model != null && model.getNamespace().equals("skrzynki")) return stack;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        for (String type : TYPES) {
            if (path.endsWith("_" + type)) {
                String rarity = Data.INSTANCE.equipped.get(type);
                return rarity == null ? stack : withModel(stack, type + "_" + rarity);
            }
        }
        return stack;
    }
}
