package pl.skrzynki;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CaseScreen extends Screen {
    private static final int COST = 100;
    private static final int W = 420;
    private static final int H = 232;
    private static final int SLOT = 40;
    private static final int WIN = 40;          // pozycja wygranej na pasku
    private static final long DURATION = 6000;  // ms
    private static final int PER_PAGE = 15;
    private static final String[] TABS = {"Skrzynki", "Ekwipunek", "Wyposażenie", "Ustawienia"};
    private static final String[] SETTINGS = {"Skiny przedmiotów", "Hełm na postaci", "Klata na postaci",
            "Spodnie na postaci", "Buty na postaci", "Punkty na ekranie"};

    /** Klikalny obszar rysowany recznie */
    private record Area(int x, int y, int w, int h) {
        boolean over(int mx, int my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final Catalog.Skin[] strip = new Catalog.Skin[WIN + 8];
    private int tab = 0;
    private int crate = 0;
    private int page = 0;
    private long start = 0;
    private boolean spinning = false;
    private int lastTick = 0;
    private Data.Drop won = null;
    private int left;
    private int top;

    public CaseScreen() {
        super(Component.literal("Skrzynki"));
        fillStrip();
    }

    private void fillStrip() {
        for (int i = 0; i < strip.length; i++) strip[i] = Skins.roll(crate);
    }

    // niewidzialny przycisk: rysujemy go sami w render()
    private void click(Area a, Runnable action) {
        addWidget(Button.builder(Component.empty(), b -> action.run()).bounds(a.x(), a.y(), a.w(), a.h()).build());
    }

    private Area tabArea(int i) { return new Area(left + 6 + i * 102, top + 6, 100, 18); }
    private Area crateArea(int i) { return new Area(left + 12 + i * 134, top + 44, 128, 24); }
    private Area openArea() { return new Area(left + W / 2 - 80, top + 134, 160, 20); }
    private Area cardArea(int i) { return new Area(left + 12 + (i % 5) * 80, top + 46 + (i / 5) * 52, 76, 48); }
    private Area prevArea() { return new Area(left + 12, top + 206, 40, 18); }
    private Area nextArea() { return new Area(left + W - 52, top + 206, 40, 18); }
    private Area clearArea() { return new Area(left + W / 2 - 70, top + 206, 140, 18); }
    private Area settingArea(int i) { return new Area(left + 20, top + 46 + i * 24, 220, 20); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            click(tabArea(i), () -> {
                if (spinning) return;
                tab = index;
                page = 0;
                rebuildWidgets();
            });
        }
        if (tab == 0) {
            for (int i = 0; i < Catalog.CRATES.length; i++) {
                int index = i;
                click(crateArea(i), () -> {
                    if (spinning) return;
                    crate = index;
                    start = 0;
                    won = null;
                    fillStrip();
                });
            }
            click(openArea(), this::open);
        } else if (tab == 1 || tab == 2) {
            List<Data.Drop> list = visible();
            int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
            page = Math.min(page, pages - 1);
            for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < list.size(); i++) {
                Data.Drop drop = list.get(page * PER_PAGE + i);
                click(cardArea(i), () -> toggle(drop));
            }
            click(prevArea(), () -> { if (page > 0) { page--; rebuildWidgets(); } });
            click(nextArea(), () -> { if (page < pages - 1) { page++; rebuildWidgets(); } });
            if (tab == 2) click(clearArea(), () -> {
                Data.INSTANCE.equipped.clear();
                Data.INSTANCE.save();
                rebuildWidgets();
            });
        } else {
            for (int i = 0; i < SETTINGS.length; i++) {
                int index = i;
                click(settingArea(i), () -> flip(index));
            }
        }
    }

    private List<Data.Drop> visible() {
        List<Data.Drop> list = new ArrayList<>();
        for (Data.Drop d : Data.INSTANCE.drops) {
            if (Catalog.byId(d.skin) == null) continue;
            if (tab == 1 || (tab == 2 && isEquipped(d))) list.add(d);
        }
        list.sort((a, b) -> Catalog.byId(b.skin).rarity() - Catalog.byId(a.skin).rarity());
        return list;
    }

    private boolean isEquipped(Data.Drop d) {
        return d.uid.equals(Data.INSTANCE.equipped.get(Catalog.byId(d.skin).item()));
    }

    private void toggle(Data.Drop d) {
        String item = Catalog.byId(d.skin).item();
        if (isEquipped(d)) Data.INSTANCE.equipped.remove(item);
        else Data.INSTANCE.equipped.put(item, d.uid);
        Data.INSTANCE.save();
        rebuildWidgets();
    }

    private boolean setting(int i) {
        Data d = Data.INSTANCE;
        return switch (i) {
            case 0 -> d.showItems;
            case 1 -> d.showHelmet;
            case 2 -> d.showChestplate;
            case 3 -> d.showLeggings;
            case 4 -> d.showBoots;
            default -> d.showHud;
        };
    }

    private void flip(int i) {
        Data d = Data.INSTANCE;
        switch (i) {
            case 0 -> d.showItems = !d.showItems;
            case 1 -> d.showHelmet = !d.showHelmet;
            case 2 -> d.showChestplate = !d.showChestplate;
            case 3 -> d.showLeggings = !d.showLeggings;
            case 4 -> d.showBoots = !d.showBoots;
            default -> d.showHud = !d.showHud;
        }
        d.save();
    }

    private void open() {
        Data data = Data.INSTANCE;
        if (spinning || data.points < COST) return;
        data.points -= COST;
        fillStrip();
        // nagroda zapisuje sie od razu, animacja tylko ja pokazuje
        won = Data.Drop.create(strip[WIN].id());
        data.drops.add(won);
        data.save();
        start = System.currentTimeMillis();
        spinning = true;
        lastTick = 0;
    }

    private void box(GuiGraphics g, Area a, int fill, int border) {
        g.fill(a.x(), a.y(), a.x() + a.w(), a.y() + a.h(), border);
        g.fill(a.x() + 1, a.y() + 1, a.x() + a.w() - 1, a.y() + a.h() - 1, fill);
    }

    private void button(GuiGraphics g, Area a, String text, boolean active, boolean selected, int mx, int my) {
        boolean hover = active && a.over(mx, my);
        box(g, a, selected ? 0xFF3A4260 : hover ? 0xFF2E3348 : 0xFF202432, selected || hover ? 0xFFFFCC33 : 0xFF454B63);
        g.drawCenteredString(font, text, a.x() + a.w() / 2, a.y() + (a.h() - 8) / 2, active ? 0xFFFFFFFF : 0xFF777777);
    }

    private void bigItem(GuiGraphics g, ItemStack stack, int x, int y) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(2.0F, 2.0F);
        g.renderItem(stack, 0, 0);
        g.pose().popMatrix();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        box(g, new Area(left, top, W, H), 0xF0141722, 0xFF454B63);
        for (int i = 0; i < TABS.length; i++) button(g, tabArea(i), TABS[i], true, tab == i, mx, my);
        g.drawCenteredString(font, "Punkty: " + Data.INSTANCE.points, left + W / 2, top + 30, 0xFFFFCC33);

        if (tab == 0) renderCases(g, mx, my);
        else if (tab == 1 || tab == 2) renderCards(g, mx, my);
        else renderSettings(g, mx, my);
    }

    private void renderCases(GuiGraphics g, int mx, int my) {
        float t = start == 0 ? 0 : Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION);
        float eased = 1 - (float) Math.pow(1 - t, 4);
        float offset = start == 0 ? 4 * SLOT : eased * WIN * SLOT;

        if (spinning) {
            int now = (int) ((offset + SLOT / 2f) / SLOT);
            if (now != lastTick) {
                lastTick = now;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.6F));
            }
            if (t >= 1f) {
                spinning = false;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.0F));
            }
        }

        for (int i = 0; i < Catalog.CRATES.length; i++) {
            button(g, crateArea(i), Catalog.CRATES[i], !spinning, crate == i, mx, my);
        }

        int x0 = left + 12;
        int x1 = left + W - 12;
        g.fill(x0, top + 74, x1, top + 126, 0xFF0A0C12);
        g.enableScissor(x0, top + 74, x1, top + 126);
        for (int i = 0; i < strip.length; i++) {
            int x = Math.round(left + W / 2f - SLOT / 2f + i * SLOT - offset);
            if (x > x1 || x + SLOT < x0) continue;
            int color = Skins.COLORS[strip[i].rarity()];
            g.fillGradient(x + 1, top + 76, x + SLOT - 1, top + 124, 0x00000000, color & 0x99FFFFFF);
            g.fill(x + 1, top + 120, x + SLOT - 1, top + 124, color);
            bigItem(g, i == WIN && won != null ? Skins.icon(won) : Skins.icon(strip[i]), x + 4, top + 82);
        }
        g.disableScissor();
        g.fill(left + W / 2, top + 72, left + W / 2 + 1, top + 128, 0xFFFFCC33);

        boolean canOpen = !spinning && Data.INSTANCE.points >= COST;
        button(g, openArea(), "Otwórz (" + COST + " pkt)", canOpen, false, mx, my);

        if (won != null && !spinning) {
            Catalog.Skin s = Catalog.byId(won.skin);
            g.drawCenteredString(font, s.label(), left + W / 2, top + 153, Skins.COLORS[s.rarity()]);
            g.drawCenteredString(font, won.details(), left + W / 2, top + 164, 0xFFFFFFFF);
        }

        // zawartosc skrzynki
        g.drawCenteredString(font, "Zawartość skrzynki", left + W / 2, top + 176, 0xFF9AA0B8);
        List<Catalog.Skin> list = Skins.inCrate(crate);
        Catalog.Skin hovered = null;
        for (int i = 0; i < list.size(); i++) {
            Catalog.Skin s = list.get(i);
            Area a = new Area(left + 18 + i * 24, top + 190, 22, 24);
            box(g, a, 0xFF202432, a.over(mx, my) ? 0xFFFFFFFF : 0xFF454B63);
            g.renderItem(Skins.icon(s), a.x() + 3, a.y() + 2);
            g.fill(a.x() + 1, a.y() + 20, a.x() + 21, a.y() + 23, Skins.COLORS[s.rarity()]);
            if (a.over(mx, my)) hovered = s;
        }
        if (hovered != null) {
            g.drawCenteredString(font, hovered.label(), left + W / 2, top + 219, Skins.COLORS[hovered.rarity()]);
        }
    }

    private void renderCards(GuiGraphics g, int mx, int my) {
        List<Data.Drop> list = visible();
        int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
        Data.Drop hovered = null;
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < list.size(); i++) {
            Data.Drop d = list.get(page * PER_PAGE + i);
            Catalog.Skin s = Catalog.byId(d.skin);
            Area a = cardArea(i);
            int color = Skins.COLORS[s.rarity()];
            box(g, a, 0xFF202432, a.over(mx, my) ? 0xFFFFFFFF : isEquipped(d) ? 0xFF55DD66 : 0xFF454B63);
            g.fillGradient(a.x() + 1, a.y() + 20, a.x() + a.w() - 1, a.y() + a.h() - 1, 0x00000000, color & 0x66FFFFFF);
            g.fill(a.x() + 1, a.y() + a.h() - 4, a.x() + a.w() - 1, a.y() + a.h() - 1, color);
            bigItem(g, Skins.icon(d), a.x() + 22, a.y() + 6);
            g.drawString(font, Data.WEAR_SHORT[d.wearLevel()], a.x() + a.w() - 16, a.y() + 4, 0xFF9AA0B8);
            if (tab == 1 && isEquipped(d)) g.drawString(font, "✔", a.x() + 4, a.y() + 4, 0xFF55DD66);
            if (a.over(mx, my)) hovered = d;
        }
        if (list.isEmpty()) {
            String text = tab == 1 ? "Nie masz jeszcze skinów. Otwórz skrzynkę!" : "Nic nie masz założone.";
            g.drawCenteredString(font, text, left + W / 2, top + 110, 0xFF9AA0B8);
        }

        if (tab == 2 && minecraft.player != null && hovered == null) {
            // podglad postaci, gdy jest na niego miejsce obok panelu
            if (left >= 74) {
                box(g, new Area(left - 72, top + 40, 68, 120), 0xF0141722, 0xFF454B63);
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                        g, left - 70, top + 42, left - 6, top + 158, 48, 0.0625F, mx, my, minecraft.player);
            }
        }

        button(g, prevArea(), "<", page > 0, false, mx, my);
        button(g, nextArea(), ">", page < pages - 1, false, mx, my);
        if (tab == 2) button(g, clearArea(), "Zdejmij wszystko", true, false, mx, my);
        else g.drawCenteredString(font, (page + 1) + " / " + pages, left + W / 2, top + 212, 0xFFFFFFFF);

        if (hovered != null) {
            Catalog.Skin s = Catalog.byId(hovered.skin);
            String text = s.label() + " (" + Skins.RARITY_NAMES[s.rarity()] + ")";
            g.fill(left + 54, top + 203, left + W - 54, top + 229, 0xFF141722);
            g.drawCenteredString(font, text, left + W / 2, top + 206, Skins.COLORS[s.rarity()]);
            g.drawCenteredString(font, hovered.details(), left + W / 2, top + 218, 0xFFFFFFFF);
        }
    }

    private void renderSettings(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < SETTINGS.length; i++) {
            Area a = settingArea(i);
            button(g, a, SETTINGS[i] + ": " + (setting(i) ? "TAK" : "NIE"), true, setting(i), mx, my);
        }
        g.drawString(font, "Skiny widzisz tylko Ty.", left + 20, top + 196, 0xFF9AA0B8);
        if (minecraft.player != null) {
            box(g, new Area(left + 270, top + 46, 130, 160), 0xFF202432, 0xFF454B63);
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g, left + 272, top + 48, left + 398, top + 204, 64, 0.0625F, mx, my, minecraft.player);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
