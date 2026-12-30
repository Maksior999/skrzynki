package pl.skrzynki;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CaseScreen extends Screen {
    private static final int COST = 100;
    private static final int SLOT = 32;
    private static final int WIN = 40;          // pozycja wygranej na pasku
    private static final long DURATION = 5000;  // ms

    private final Skins.Skin[] strip = new Skins.Skin[WIN + 8];
    private long start = 0;
    private boolean spinning = false;
    private String message = "";

    public CaseScreen() {
        super(Component.literal("Skrzynki"));
        for (int i = 0; i < strip.length; i++) strip[i] = Skins.roll();
    }

    @Override
    protected void init() {
        Button openButton = Button.builder(Component.literal("Otworz skrzynke (" + COST + " pkt)"), b -> open())
                .bounds(width / 2 - 80, 76, 160, 20).build();
        openButton.active = !spinning && Data.INSTANCE.points >= COST;
        addRenderableWidget(openButton);

        // ekwipunek: kolumna = typ, wiersz = rzadkosc
        for (int t = 0; t < Skins.TYPES.length; t++) {
            for (int r = 0; r < Skins.RARITIES.length; r++) {
                Skins.Skin skin = new Skins.Skin(t, r);
                if (spinning || !Data.INSTANCE.owned.contains(skin.id())) continue;
                boolean on = Skins.RARITIES[r].equals(Data.INSTANCE.equipped.get(Skins.TYPES[t]));
                String text = (on ? "> " : "") + skin.label();
                addRenderableWidget(Button.builder(Component.literal(text), b -> toggle(skin))
                        .bounds(width / 2 - 230 + t * 92, 112 + r * 22, 90, 20).build());
            }
        }
    }

    private void toggle(Skins.Skin skin) {
        String type = Skins.TYPES[skin.type()];
        String rarity = Skins.RARITIES[skin.rarity()];
        if (rarity.equals(Data.INSTANCE.equipped.get(type))) Data.INSTANCE.equipped.remove(type);
        else Data.INSTANCE.equipped.put(type, rarity);
        Data.INSTANCE.save();
        rebuildWidgets();
    }

    private void open() {
        Data data = Data.INSTANCE;
        if (spinning || data.points < COST) return;
        data.points -= COST;
        for (int i = 0; i < strip.length; i++) strip[i] = Skins.roll();
        // nagroda zapisuje sie od razu, animacja tylko ja pokazuje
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
        float eased = 1 - (float) Math.pow(1 - t, 4);
        float offset = start == 0 ? 3 * SLOT : eased * WIN * SLOT;

        graphics.drawCenteredString(font, "Punkty: " + Data.INSTANCE.points, width / 2, 12, 0xFFFFCC33);

        int left = width / 2 - 112;
        int right = width / 2 + 112;
        graphics.fill(left, 28, right, 66, 0xC0000000);
        graphics.enableScissor(left, 28, right, 66);
        for (int i = 0; i < strip.length; i++) {
            int x = Math.round(width / 2f - SLOT / 2f + i * SLOT - offset);
            if (x > right || x + SLOT < left) continue;
            graphics.fill(x + 1, 60, x + SLOT - 1, 65, Skins.COLORS[strip[i].rarity()]);
            graphics.renderItem(Skins.icon(strip[i]), x + 8, 36);
        }
        graphics.disableScissor();
        graphics.fill(width / 2, 26, width / 2 + 1, 68, 0xFFFFFFFF);

        if (start != 0 && !spinning) {
            graphics.drawCenteredString(font, message, width / 2, 100, Skins.COLORS[strip[WIN].rarity()]);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
