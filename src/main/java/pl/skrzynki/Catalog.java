package pl.skrzynki;

/** Lista wszystkich skinów */
public class Catalog {
    public static final String[] CRATES = {"Bojowa", "Pancerna", "Narzędziowa"};

    public record Skin(String id, String item, String itemName, String name, int rarity, int crate) {
        public String label() { return itemName + " | " + name; }
    }

    public static final Skin[] SKINS = {
        new Skin("s00", "iron_sword", "Żelazny miecz", "Las", 0, 0),
        new Skin("s01", "diamond_sword", "Diamentowy miecz", "Arktyka", 0, 0),
        new Skin("s02", "bow", "Łuk", "Pustynia", 0, 0),
        new Skin("s03", "iron_axe", "Żelazna siekiera", "Stal", 0, 0),
        new Skin("s04", "netherite_sword", "Netherytowy miecz", "Ocean", 0, 0),
        new Skin("s05", "diamond_sword", "Diamentowy miecz", "Obwody", 1, 0),
        new Skin("s06", "bow", "Łuk", "Ametyst", 1, 0),
        new Skin("s07", "mace", "Buzdygan", "Zmierzch", 1, 0),
        new Skin("s08", "netherite_axe", "Netherytowa siekiera", "Ametyst", 1, 0),
        new Skin("s09", "netherite_sword", "Netherytowy miecz", "Neon", 2, 0),
        new Skin("s10", "diamond_axe", "Diamentowa siekiera", "Neon", 2, 0),
        new Skin("s11", "bow", "Łuk", "Tęczowy fade", 2, 0),
        new Skin("s12", "diamond_sword", "Diamentowy miecz", "Tygrys", 3, 0),
        new Skin("s13", "mace", "Buzdygan", "Smok", 3, 0),
        new Skin("s14", "netherite_sword", "Netherytowy miecz", "Doppler", 4, 0),
        new Skin("s15", "diamond_sword", "Diamentowy miecz", "Tęczowy fade", 4, 0),
        new Skin("s16", "leather_chestplate", "Skórzana klata", "Las", 0, 1),
        new Skin("s17", "leather_helmet", "Skórzany hełm", "Pustynia", 0, 1),
        new Skin("s18", "iron_leggings", "Żelazne spodnie", "Stal", 0, 1),
        new Skin("s19", "iron_boots", "Żelazne buty", "Arktyka", 0, 1),
        new Skin("s20", "leather_leggings", "Skórzane spodnie", "Ocean", 0, 1),
        new Skin("s21", "iron_chestplate", "Żelazna klata", "Obwody", 1, 1),
        new Skin("s22", "diamond_helmet", "Diamentowy hełm", "Ametyst", 1, 1),
        new Skin("s23", "diamond_boots", "Diamentowe buty", "Zmierzch", 1, 1),
        new Skin("s24", "iron_helmet", "Żelazny hełm", "Ametyst", 1, 1),
        new Skin("s25", "leather_chestplate", "Skórzana klata", "Neon", 2, 1),
        new Skin("s26", "diamond_leggings", "Diamentowe spodnie", "Neon", 2, 1),
        new Skin("s27", "netherite_boots", "Netherytowe buty", "Doppler", 2, 1),
        new Skin("s28", "diamond_chestplate", "Diamentowa klata", "Krwawa sieć", 3, 1),
        new Skin("s29", "netherite_helmet", "Netherytowy hełm", "Smok", 3, 1),
        new Skin("s30", "netherite_chestplate", "Netherytowa klata", "Galaktyka", 4, 1),
        new Skin("s31", "diamond_chestplate", "Diamentowa klata", "Złoto", 4, 1),
        new Skin("s32", "iron_pickaxe", "Żelazny kilof", "Las", 0, 2),
        new Skin("s33", "diamond_shovel", "Diamentowa łopata", "Arktyka", 0, 2),
        new Skin("s34", "diamond_hoe", "Diamentowa motyka", "Pustynia", 0, 2),
        new Skin("s35", "shears", "Nożyce", "Stal", 0, 2),
        new Skin("s36", "flint_and_steel", "Krzesiwo", "Ocean", 0, 2),
        new Skin("s37", "fishing_rod", "Wędka", "Obwody", 1, 2),
        new Skin("s38", "diamond_pickaxe", "Diamentowy kilof", "Ametyst", 1, 2),
        new Skin("s39", "netherite_shovel", "Netherytowa łopata", "Zmierzch", 1, 2),
        new Skin("s40", "netherite_hoe", "Netherytowa motyka", "Obwody", 1, 2),
        new Skin("s41", "fishing_rod", "Wędka", "Neon", 2, 2),
        new Skin("s42", "diamond_pickaxe", "Diamentowy kilof", "Tygrys", 2, 2),
        new Skin("s43", "totem_of_undying", "Totem", "Ocean", 2, 2),
        new Skin("s44", "netherite_pickaxe", "Netherytowy kilof", "Krwawa sieć", 3, 2),
        new Skin("s45", "totem_of_undying", "Totem", "Kosmos", 3, 2),
        new Skin("s46", "totem_of_undying", "Totem", "Galaktyka", 4, 2),
        new Skin("s47", "netherite_pickaxe", "Netherytowy kilof", "Złoto", 4, 2),
    };

    public static Skin byId(String id) {
        for (Skin s : SKINS) {
            if (s.id().equals(id)) return s;
        }
        return null;
    }
}
