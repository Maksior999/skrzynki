package pl.skrzynki;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class CaseScreen extends Screen {
    private static final int COST = 100;
    private static final int SLOT = 32;
    private static final int WIN = 40;          // pozycja wygranej na pasku
    private static final long DURATION = 5000;  // ms

    private static final String[] TABS = {"Skrzynki", "Ekwipunek", "Wyposażenie"};

    private final Skins.Skin[] strip = new Skins.Skin[WIN + 8];
    private int tab = 0;
    private long start = 0;
    private boolean spinning = false;
    private String message = "";

    public CaseScreen() {
        super(Component.literal("Skrzynki"));
        for (int i = 0; i < strip.length; i++) strip[i] = Skins.roll();
    }

    @Override
    protected void init() {
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            Button button = Button.builder(Component.literal(TABS[i]), b -> {
                tab = index;
                rebuildWidgets();
            }).bounds(width / 2 - 151 + i * 101, 8, 100, 20).build();
            button.active = tab != i && !spinning;
            addRenderableWidget(button);
        }

        if (tab == 0) initCases();
        else if (tab == 1) initInventory();
        else initEquipment();
    }

    private void initCases() {
        Button openButton = Button.builder(Component.literal("Otwórz skrzynkę (" + COST + " pkt)"), b -> open())
                .bounds(width / 2 - 80, 116, 160, 20).build();
        openButton.active = !spinning && Data.INSTANCE.points >= COST;
        addRenderableWidget(openButton);
    }

    // ekwipunek: kolumna = typ, wiersz = rzadkość
    private void initInventory() {
        for (int t = 0; t < Skins.TYPES.length; t++) {
            for (int r = 0; r < Skins.RARITIES.length; r++) {
                Skins.Skin skin = new Skins.Skin(t, r);
                if (!Data.INSTANCE.owned.contains(skin.id())) continue;
                String text = (isEquipped(skin) ? "> " : "") + Skins.SKIN_NAMES[r];
                addRenderableWidget(Button.builder(Component.literal("    " + text), b -> {
                    if (isEquipped(skin)) Data.INSTANCE.equipped.remove(Skins.TYPES[skin.type()]);
                    else Data.INSTANCE.equipped.put(Skins.TYPES[skin.type()], Skins.RARITIES[skin.rarity()]);
                    Data.INSTANCE.save();
                    rebuildWidgets();
                }).bounds(cellX(t), cellY(r), 86, 20).build());
            }
        }
    }

    // wyposażenie: kliknięcie przełącza na następny posiadany skin
    private void initEquipment() {
        for (int t = 0; t < Skins.TYPES.length; t++) {
            int type = t;
            int rarity = equippedRarity(t);
            String text = Skins.TYPE_NAMES[t] + ": " + (rarity < 0 ? "brak" : Skins.SKIN_NAMES[rarity]);
            addRenderableWidget(Button.builder(Component.literal(text), b -> next(type))
                    .bounds(width / 2 - 75, slotY(t), 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zdejmij wszystko"), b -> {
            Data.INSTANCE.equipped.clear();
            Data.INSTANCE.save();
            rebuildWidgets();
        }).bounds(width / 2 - 75, slotY(Skins.TYPES.length) + 6, 150, 20).build());
    }

    private int cellX(int type) {
        return width / 2 - 219 + type * 88;
    }

    private int cellY(int rarity) {
        return 62 + rarity * 22;
    }

    private int slotY(int type) {
        return 44 + type * 24;
    }

    private boolean isEquipped(Skins.Skin skin) {
        return Skins.RARITIES[skin.rarity()].equals(Data.INSTANCE.equipped.get(Skins.TYPES[skin.type()]));
    }

    private int equippedRarity(int type) {
        String name = Data.INSTANCE.equipped.get(Skins.TYPES[type]);
        for (int r = 0; r < Skins.RARITIES.length; r++) {
            if (Skins.RARITIES[r].equals(name)) return r;
        }
        return -1;
    }

    private void next(int type) {
        List<Integer> options = new ArrayList<>();
        options.add(-1); // brak
        for (int r = 0; r < Skins.RARITIES.length; r++) {
            if (Data.INSTANCE.owned.contains(new Skins.Skin(type, r).id())) options.add(r);
        }
        int rarity = options.get((options.indexOf(equippedRarity(type)) + 1) % options.size());
        if (rarity < 0) Data.INSTANCE.equipped.remove(Skins.TYPES[type]);
        else Data.INSTANCE.equipped.put(Skins.TYPES[type], Skins.RARITIES[rarity]);
        Data.INSTANCE.save();
        rebuildWidgets();
    }

    private void open() {
        Data data = Data.INSTANCE;
        if (spinning || data.points < COST) return;
        data.points -= COST;
        for (int i = 0; i < strip.length; i++) strip[i] = Skins.roll();
        // nagroda zapisuje się od razu, animacja tylko ją pokazuje
        boolean isNew = data.owned.add(strip[WIN].id());
        data.save();
        message = (isNew ? "Nowy skin: " : "Duplikat: ") + strip[WIN].label();
        start = System.currentTimeMillis();
        spinning = true;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        float t = start == 0 ? 0 : Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION);
        if (spinning && t >= 1f) {
            spinning = false;
            rebuildWidgets();
        }

        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "Punkty: " + Data.INSTANCE.points, width / 2, 32, 0xFFFFCC33);

        if (tab == 0) renderCases(graphics, t);
        else if (tab == 1) renderInventory(graphics);
        else renderEquipment(graphics);
    }

    private void renderCases(GuiGraphics graphics, float t) {
        float eased = 1 - (float) Math.pow(1 - t, 4);
        float offset = start == 0 ? 3 * SLOT : eased * WIN * SLOT;

        int left = width / 2 - 112;
        int right = width / 2 + 112;
        graphics.fill(left, 52, right, 90, 0xC0000000);
        graphics.enableScissor(left, 52, right, 90);
        for (int i = 0; i < strip.length; i++) {
            int x = Math.round(width / 2f - SLOT / 2f + i * SLOT - offset);
            if (x > right || x + SLOT < left) continue;
            graphics.fill(x + 1, 84, x + SLOT - 1, 89, Skins.COLORS[strip[i].rarity()]);
            graphics.renderItem(Skins.icon(strip[i]), x + 8, 60);
        }
        graphics.disableScissor();
        graphics.fill(width / 2, 50, width / 2 + 1, 92, 0xFFFFFFFF);

        if (start != 0 && !spinning) {
            graphics.drawCenteredString(font, message, width / 2, 100, Skins.COLORS[strip[WIN].rarity()]);
        }
    }

    private void renderInventory(GuiGraphics graphics) {
        if (Data.INSTANCE.owned.isEmpty()) {
            graphics.drawCenteredString(font, "Nie masz jeszcze skinów. Otwórz skrzynkę!", width / 2, 80, 0xFFAAAAAA);
            return;
        }
        for (int t = 0; t < Skins.TYPES.length; t++) {
            graphics.drawCenteredString(font, Skins.TYPE_NAMES[t], cellX(t) + 43, 48, 0xFFFFFFFF);
            for (int r = 0; r < Skins.RARITIES.length; r++) {
                Skins.Skin skin = new Skins.Skin(t, r);
                if (!Data.INSTANCE.owned.contains(skin.id())) continue;
                graphics.renderItem(Skins.icon(skin), cellX(t) + 4, cellY(r) + 2);
                graphics.fill(cellX(t), cellY(r), cellX(t) + 3, cellY(r) + 20, Skins.COLORS[r]);
            }
        }
    }

    private void renderEquipment(GuiGraphics graphics) {
        for (int t = 0; t < Skins.TYPES.length; t++) {
            int rarity = equippedRarity(t);
            int x = width / 2 - 99;
            int y = slotY(t);
            graphics.fill(x, y, x + 20, y + 20, rarity < 0 ? 0xC0000000 : Skins.COLORS[rarity]);
            graphics.fill(x + 1, y + 1, x + 19, y + 19, 0xFF202020);
            if (rarity >= 0) graphics.renderItem(Skins.icon(new Skins.Skin(t, rarity)), x + 2, y + 2);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
