package pl.skrzynki;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Skins {
    public static final int[] COLORS = {0xFF5B8CFF, 0xFFA060FF, 0xFFFF55CC, 0xFFE03030, 0xFFFFCC33};
    public static final String[] RARITY_NAMES = {"Zwykły", "Rzadki", "Epicki", "Tajny", "Złoty"};
    // szanse jak w CS2 (na 10000)
    private static final int[] WEIGHTS = {7992, 1598, 320, 64, 26};
    private static final Random RANDOM = new Random();

    public static List<Catalog.Skin> inCrate(int crate) {
        List<Catalog.Skin> list = new ArrayList<>();
        for (Catalog.Skin s : Catalog.SKINS) {
            if (s.crate() == crate) list.add(s);
        }
        return list;
    }

    public static Catalog.Skin roll(int crate) {
        int n = RANDOM.nextInt(10000);
        int rarity = 0;
        while (n >= WEIGHTS[rarity]) {
            n -= WEIGHTS[rarity];
            rarity++;
        }
        int wanted = rarity;
        List<Catalog.Skin> pool = inCrate(crate).stream().filter(s -> s.rarity() == wanted).toList();
        return pool.get(RANDOM.nextInt(pool.size()));
    }

    /** Model przedmiotu do podmiany albo null */
    public static Identifier modelFor(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !Data.INSTANCE.showItems) return null;
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        Data.Drop drop = Data.INSTANCE.equippedOn(item);
        if (drop == null || Catalog.byId(drop.skin) == null) return null;
        return Identifier.fromNamespaceAndPath("skrzynki", drop.modelId());
    }

    /** Ikona skina do GUI */
    public static ItemStack icon(Catalog.Skin skin) {
        return icon(skin, skin.id() + "_p0_w0");
    }

    public static ItemStack icon(Data.Drop drop) {
        return icon(Catalog.byId(drop.skin), drop.modelId());
    }

    private static ItemStack icon(Catalog.Skin skin, String model) {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(skin.item()));
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("skrzynki", model));
        return stack;
    }

    /** Zbroja widoczna na postaci (tylko na Twoim ekranie) */
    public static ItemStack worn(ItemStack stack, boolean show) {
        if (!show || stack == null || stack.isEmpty()) return stack;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        Data.Drop drop = Data.INSTANCE.equippedOn(item);
        if (equippable == null || drop == null || Catalog.byId(drop.skin) == null) return stack;
        ItemStack copy = stack.copy();
        copy.set(DataComponents.EQUIPPABLE, Equippable.builder(equippable.slot())
                .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("skrzynki", drop.modelId())))
                .build());
        return copy;
    }
}
