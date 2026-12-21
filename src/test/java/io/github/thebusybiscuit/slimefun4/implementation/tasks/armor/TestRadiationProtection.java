package io.github.thebusybiscuit.slimefun4.implementation.tasks.armor;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.player.PlayerProfile;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.ProtectionType;
import io.github.thebusybiscuit.slimefun4.core.attributes.ProtectiveArmor;
import io.github.thebusybiscuit.slimefun4.core.attributes.Radioactivity;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.implementation.items.RadioactiveItem;
import io.github.thebusybiscuit.slimefun4.implementation.items.armor.SlimefunArmorPiece;
import io.github.thebusybiscuit.slimefun4.test.TestUtilities;
import io.github.thebusybiscuit.slimefun4.utils.RadiationUtils;

import me.mrCookieSlime.Slimefun.api.BlockStorage;

class TestRadiationProtection {

    private static final Material[] SUIT = { Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS, Material.LEATHER_CHESTPLATE, Material.LEATHER_HELMET };

    private ServerMock server;
    private Slimefun plugin;
    private ItemStack uranium;
    private ItemStack[] suit;
    private Player player;
    private PlayerProfile profile;

    private static class SuitPiece extends SlimefunArmorPiece implements ProtectiveArmor {

        SuitPiece(ItemGroup group, SlimefunItemStack item) {
            super(group, item, RecipeType.NULL, new ItemStack[9], null);
        }

        @Override
        public ProtectionType[] getProtectionTypes() {
            return new ProtectionType[] { ProtectionType.RADIATION };
        }

        @Override
        public boolean isFullSetRequired() {
            return true;
        }

        @Override
        public NamespacedKey getArmorSetId() {
            return new NamespacedKey("test", "suit");
        }
    }

    @BeforeEach
    void load() throws InterruptedException {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(Slimefun.class);
        ItemGroup group = TestUtilities.getItemGroup(plugin, "radiation_test");

        SlimefunItemStack item = new SlimefunItemStack("TEST_URANIUM", Material.EMERALD, "&aUranium");
        new RadioactiveItem(group, Radioactivity.HIGH, item, RecipeType.NULL, new ItemStack[9]).register(plugin);
        uranium = item.clone();
        uranium.setAmount(64);

        suit = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            SlimefunItemStack piece = new SlimefunItemStack("TEST_SUIT_" + i, SUIT[i], "&aSuit " + i);
            new SuitPiece(group, piece).register(plugin);
            suit[i] = piece.clone();
        }

        player = server.addPlayer();
        profile = TestUtilities.awaitProfile(player);
    }

    @AfterEach
    void unload() {
        MockBukkit.unmock();
    }

    /**
     * Protection plugins are not loaded in a Unit Test environment.
     */
    private RadioactiveContainerTask createTask(boolean canOpen) {
        return new RadioactiveContainerTask() {

            @Override
            boolean canOpen(Player p, Block b) {
                return canOpen;
            }
        };
    }

    private Block storeUranium() {
        Block b = player.getLocation().add(2, 0, 0).getBlock();
        b.setType(Material.BARREL);
        ((Barrel) b.getState(false)).getInventory().addItem(uranium.clone());
        return b;
    }

    @Test
    @DisplayName("A suit protects as soon as it is equipped")
    void testFreshSuit() {
        player.getInventory().setItem(0, uranium);
        player.getInventory().setArmorContents(suit);
        new RadiationTask().onPlayerTick(player, profile);
        Assertions.assertEquals(0, RadiationUtils.getExposure(player));
    }

    @Test
    @DisplayName("Protection is lost as soon as a piece is removed")
    void testRemovedPiece() {
        player.getInventory().setItem(0, uranium);
        player.getInventory().setArmorContents(suit);
        Assertions.assertTrue(profile.hasFullProtectionAgainst(ProtectionType.RADIATION));
        player.getInventory().setHelmet(null);
        new RadiationTask().onPlayerTick(player, profile);
        Assertions.assertEquals(100, RadiationUtils.getExposure(player));
    }

    @Test
    @DisplayName("Regular containers warn first, then hurt but never kill")
    void testContainer() {
        storeUranium();
        RadioactiveContainerTask task = createTask(true);
        task.run(1_000);
        Assertions.assertEquals(20, player.getHealth());
        task.run(11_000);
        Assertions.assertEquals(19, player.getHealth());

        for (int i = 0; i < 100; i++) {
            task.run(12_000 + i * 3_000L);
        }

        Assertions.assertEquals(6, player.getHealth());
        Assertions.assertEquals(0, RadiationUtils.getExposure(player));

        // Already weaker than the floor: must not be healed
        player.setHealth(3);
        task.run(400_000);
        Assertions.assertEquals(3, player.getHealth());
    }

    private void assertSafe() {
        assertSafe(true);
    }

    private void assertSafe(boolean canOpen) {
        RadioactiveContainerTask task = createTask(canOpen);
        task.run(1_000);
        task.run(60_000);
        Assertions.assertEquals(20, player.getHealth());
    }

    @Test
    @DisplayName("Slimefun blocks such as the Lead-Lined Chest are safe")
    void testLeadLinedChest() {
        BlockStorage.getOrCreate(player.getWorld());
        BlockStorage.addBlockInfo(storeUranium(), "id", "LEAD_LINED_CHEST", true);
        assertSafe();
    }

    @Test
    @DisplayName("Suits and distance protect from containers")
    void testSuitAndDistance() {
        Location origin = player.getLocation();
        storeUranium();
        player.getInventory().setArmorContents(suit);
        assertSafe();
        player.getInventory().setArmorContents(new ItemStack[4]);
        player.teleport(origin.clone().add(-10, 0, 0));
        assertSafe();
    }

    @Test
    @DisplayName("Players who cannot open the container are not hurt")
    void testForeignContainer() {
        storeUranium();
        assertSafe(false);
    }
}
