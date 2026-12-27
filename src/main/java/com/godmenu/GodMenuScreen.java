package com.godmenu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class GodMenuScreen extends Screen {
    private int page = 0;
    private static final int PAGE_SIZE = 5;
    private String selectedPlayer = "";
    private TextFieldWidget searchBox;
    private TextFieldWidget amountBox;
    private List<Item> itemResults = new ArrayList<>();
    private int itemPage = 0;
    private boolean itemMenu = false;
    private boolean amountMode = false;
    private Item selectedItem;

    private static final String[][] POWERS = {
        {"God Mode", "Invisibility", "One Shot", "Chunk Nuke", "Size Changer"},
        {"Knockback 1000", "Tree Miner", "Evil Veinminer", "Super Arrow", "Time Changer"},
        {"Flight", "Speed Boost", "Night Vision", "Instant Mining", "DRDONUTT OP Kit"},
        {"Clear Effects", "Heal", "Feed", "Weather Control", "Set Spawn"},
        {"Player Selector", "Item Menu", "XP Boost", "Fire Resistance", "Return to Survival"}
    };

    public GodMenuScreen() {
        super(Text.literal("GOD MENU 1.21.1"));
    }

    private boolean allowed() {
        return client != null && client.player != null && client.world != null && client.isInSingleplayer();
    }

    private void run(String command) {
        if (allowed()) client.player.networkHandler.sendChatCommand(command);
    }

    private String target() {
        return selectedPlayer.isBlank() ? "@s" : selectedPlayer;
    }

    @Override
    protected void init() {
        clearChildren();
        if (!allowed()) return;

        if (itemMenu) {
            initItems();
            return;
        }

        int center = width / 2;
        int top = Math.max(38, height / 2 - 112);

        for (int i = 0; i < PAGE_SIZE; i++) {
            final String power = POWERS[page][i];
            int y = top + i * 31;
            addDrawableChild(ButtonWidget.builder(Text.literal(power), b -> activate(power))
                    .dimensions(center - 105, y, 210, 25).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("< Previous"), b -> {
            page = Math.max(0, page - 1); clearAndInit();
        }).dimensions(center - 105, top + 160, 100, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), b -> {
            page = Math.min(POWERS.length - 1, page + 1); clearAndInit();
        }).dimensions(center + 5, top + 160, 100, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Select Player: " + (selectedPlayer.isBlank() ? "Self" : selectedPlayer)), b -> {
            List<String> names = client.world.getPlayers().stream()
                    .map(p -> p.getGameProfile().getName()).toList();
            if (names.isEmpty()) selectedPlayer = "";
            else {
                int idx = names.indexOf(selectedPlayer);
                selectedPlayer = names.get((idx + 1) % names.size());
            }
            clearAndInit();
        }).dimensions(center - 105, top + 190, 210, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Open Item Menu"), b -> {
            itemMenu = true; itemPage = 0; clearAndInit();
        }).dimensions(center - 105, top + 218, 210, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(center - 45, top + 246, 90, 20).build());
    }

    private void activate(String p) {
        String t = target();
        switch (p) {
            case "God Mode" -> run("effect give " + t + " minecraft:resistance 999999 4 true");
            case "Invisibility" -> run("effect give " + t + " minecraft:invisibility 999999 0 true");
            case "One Shot" -> run("effect give " + t + " minecraft:strength 999999 255 true");
            case "Chunk Nuke" -> {
                var pos = client.player.getBlockPos();
                int x = (pos.getX() >> 4) << 4, z = (pos.getZ() >> 4) << 4;
                run("fill " + x + " -64 " + z + " " + (x + 15) + " 0 " + (z + 15) + " air");
            }
            case "Size Changer" -> run("attribute " + t + " minecraft:generic.scale base set 2");
            case "Knockback 1000" -> run("effect give " + t + " minecraft:jump_boost 30 10 true");
            case "Tree Miner" -> run("give @s minecraft:diamond_axe");
            case "Evil Veinminer" -> run("effect give " + t + " minecraft:haste 999999 4 true");
            case "Super Arrow" -> run("give @s minecraft:arrow 64");
            case "Time Changer" -> run("time set day");
            case "Flight" -> run("gamemode creative " + t);
            case "Speed Boost" -> run("effect give " + t + " minecraft:speed 999999 4 true");
            case "Night Vision" -> run("effect give " + t + " minecraft:night_vision 999999 0 true");
            case "Instant Mining" -> run("effect give " + t + " minecraft:haste 999999 255 true");
            case "DRDONUTT OP Kit" -> giveKit();
            case "Clear Effects" -> run("effect clear " + t);
            case "Heal" -> run("effect give " + t + " minecraft:instant_health 1 10 true");
            case "Feed" -> run("effect give " + t + " minecraft:saturation 5 10 true");
            case "Weather Control" -> run("weather clear");
            case "Set Spawn" -> run("spawnpoint " + t);
            case "Player Selector" -> cyclePlayer();
            case "Item Menu" -> { itemMenu = true; itemPage = 0; }
            case "XP Boost" -> run("experience add " + t + " 100 levels");
            case "Fire Resistance" -> run("effect give " + t + " minecraft:fire_resistance 999999 0 true");
            case "Return to Survival" -> run("gamemode survival " + t);
        }
        if (p.equals("Item Menu")) { clearAndInit(); }
    }

    private void cyclePlayer() {
        List<String> names = client.world.getPlayers().stream().map(p -> p.getGameProfile().getName()).toList();
        if (names.isEmpty()) selectedPlayer = "";
        else {
            int idx = names.indexOf(selectedPlayer);
            selectedPlayer = names.get((idx + 1) % names.size());
        }
        clearAndInit();
    }

    private void giveKit() {
        run("give @s minecraft:netherite_helmet[enchantments={levels:{protection:4,unbreaking:3,mending:1,respiration:3,aqua_affinity:1}}]");
        run("give @s minecraft:netherite_chestplate[enchantments={levels:{protection:4,unbreaking:3,mending:1,thorns:3}}]");
        run("give @s minecraft:netherite_leggings[enchantments={levels:{protection:4,unbreaking:3,mending:1,swift_sneak:3}}]");
        run("give @s minecraft:netherite_boots[enchantments={levels:{protection:4,unbreaking:3,mending:1,feather_falling:4,depth_strider:3,soul_speed:3}}]");
        run("give @s minecraft:netherite_sword[enchantments={levels:{sharpness:5,unbreaking:3,mending:1,looting:3,sweeping_edge:3,fire_aspect:2,knockback:2}}]");
        run("give @s minecraft:netherite_pickaxe[enchantments={levels:{efficiency:5,unbreaking:3,mending:1,fortune:3}}]");
        run("give @s minecraft:obsidian 64");
        run("give @s minecraft:end_crystal 64");
        run("give @s minecraft:respawn_anchor 64");
        run("give @s minecraft:glowstone 64");
        run("give @s minecraft:experience_bottle 64");
        run("give @s minecraft:ender_pearl 16");
        run("give @s minecraft:totem_of_undying 64");
    }

    private void initItems() {
        int center = width / 2;
        if (searchBox == null) searchBox = new TextFieldWidget(textRenderer, center - 110, 35, 220, 20, Text.literal("Search items"));
        searchBox.setChangedListener(s -> { itemPage = 0; refreshItemResults(); });
        addDrawableChild(searchBox);
        if (amountMode) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Give selected item"), b -> {
                int amount = 1;
                try { amount = Integer.parseInt(amountBox.getText()); } catch (Exception ignored) {}
                amount = Math.max(1, Math.min(100000, amount));
                if (selectedItem != null) {
                    String id = Registries.ITEM.getId(selectedItem).toString();
                    int left = amount;
                    while (left > 0) {
                        int stack = Math.min(left, selectedItem.getMaxCount());
                        run("give @s " + id + " " + stack);
                        left -= stack;
                    }
                }
                amountMode = false; clearAndInit();
            }).dimensions(center - 100, 95, 200, 22).build());
            amountBox = new TextFieldWidget(textRenderer, center - 100, 65, 200, 20, Text.literal("Amount (max 100000)"));
            amountBox.setText("64"); addDrawableChild(amountBox);
        } else {
            refreshItemResults();
            int start = itemPage * 10;
            for (int i = 0; i < 10 && start + i < itemResults.size(); i++) {
                Item item = itemResults.get(start + i);
                int x = center - 210 + (i % 2) * 215;
                int y = 65 + (i / 2) * 31;
                addDrawableChild(ButtonWidget.builder(Text.literal(Registries.ITEM.getId(item).toString()), b -> {
                    selectedItem = item; amountMode = true; clearAndInit();
                }).dimensions(x, y, 205, 25).build());
            }
            addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { itemPage = Math.max(0, itemPage - 1); clearAndInit(); })
                    .dimensions(center - 90, height - 38, 40, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { itemPage++; clearAndInit(); })
                    .dimensions(center + 50, height - 38, 40, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back to God Menu"), b -> {
            itemMenu = false; amountMode = false; searchBox = null; clearAndInit();
        }).dimensions(center - 90, height - 65, 180, 20).build());
    }

    private void refreshItemResults() {
        String q = searchBox == null ? "" : searchBox.getText().toLowerCase();
        itemResults = new ArrayList<>();
        for (Item item : Registries.ITEM) {
            Identifier id = Registries.ITEM.getId(item);
            if (q.isBlank() || id.toString().contains(q) || item.getName().getString().toLowerCase().contains(q)) {
                itemResults.add(item);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(width / 2 - 125, 12, width / 2 + 125, height - 10, 0xE8202230);
        context.drawCenteredTextWithShadow(textRenderer, "GOD MENU 1.21.1", width / 2, 18, 0xFFFF4444);
        if (!allowed()) context.drawCenteredTextWithShadow(textRenderer, "SINGLEPLAYER ONLY", width / 2, height / 2, 0xFFFF5555);
        else if (itemMenu) context.drawCenteredTextWithShadow(textRenderer, amountMode ? "CHOOSE AMOUNT (MAX 100,000)" : "ITEM MENU", width / 2, 22, 0xFFFFFFFF);
        else context.drawCenteredTextWithShadow(textRenderer, "PAGE " + (page + 1) + " / " + POWERS.length + "  •  5 POWERS PER PAGE", width / 2, 28, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
