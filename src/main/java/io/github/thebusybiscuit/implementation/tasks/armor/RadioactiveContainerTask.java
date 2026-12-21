package io.github.thebusybiscuit.slimefun4.implementation.tasks.armor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import io.github.bakedlibs.dough.protection.Interaction;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.player.PlayerProfile;
import io.github.thebusybiscuit.slimefun4.core.attributes.ProtectionType;
import io.github.thebusybiscuit.slimefun4.core.attributes.Radioactive;
import io.github.thebusybiscuit.slimefun4.core.services.sounds.SoundEffect;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.implementation.items.blocks.LeadLinedChest;

import me.mrCookieSlime.Slimefun.api.BlockStorage;

/**
 * Regular chests, barrels and shulker boxes holding {@link Radioactive} items slowly hurt nearby players
 * who are not wearing a full radiation suit. It never kills: health stops dropping at a configurable floor.
 * Slimefun blocks, such as the {@link LeadLinedChest}, are always safe.
 */
public class RadioactiveContainerTask implements Runnable {

    private static final long INTERVAL_TICKS = 60L;
    private static final int MAX_RADIUS = 8;

    private static final Set<Material> CONTAINERS = Arrays.stream(Material.values())
        .filter(type -> !type.isLegacy() && type != Material.ENDER_CHEST)
        .filter(type -> type == Material.BARREL || type.name().endsWith("CHEST") || type.name().endsWith("SHULKER_BOX"))
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(Material.class)));

    private static final long REMINDER_MILLIS = 30_000L;

    private final int radius = Math.min(MAX_RADIUS, Slimefun.getCfg().getOrSetDefault("options.radioactive-containers.radius", 4));
    private final double damage = Slimefun.getCfg().getOrSetDefault("options.radioactive-containers.damage", 1.0);
    private final double minimumHealth = Slimefun.getCfg().getOrSetDefault("options.radioactive-containers.minimum-health", 6.0);
    private final long warningMillis = Slimefun.getCfg().getOrSetDefault("options.radioactive-containers.warning-seconds", 10) * 1000L;

    // Only touched from the main thread
    private final Map<UUID, Exposure> exposures = new HashMap<>();

    private static final class Exposure {
        private final long since;
        private long lastMessage;

        private Exposure(long since) {
            this.since = since;
        }
    }

    public void schedule(@Nonnull Slimefun plugin) {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this, INTERVAL_TICKS, INTERVAL_TICKS);
    }

    @Override
    public void run() {
        run(System.currentTimeMillis());
    }

    void run(long now) {
        exposures.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);

        for (Player p : Bukkit.getOnlinePlayers()) {
            Block source = isVulnerable(p) ? findSource(p) : null;

            if (source == null) {
                exposures.remove(p.getUniqueId());
            } else {
                irradiate(p, source, now);
            }
        }
    }

    private boolean isVulnerable(@Nonnull Player p) {
        if (!p.isValid() || p.isDead() || p.isInvulnerable() || p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) {
            return false;
        }

        if (!Slimefun.getWorldSettingsService().isWorldEnabled(p.getWorld()) || RadiationTask.withinGracePeriod(p)) {
            return false;
        }

        PlayerProfile profile = PlayerProfile.find(p).orElse(null);
        return profile != null && !profile.hasFullProtectionAgainst(ProtectionType.RADIATION);
    }

    private void irradiate(@Nonnull Player p, @Nonnull Block source, long now) {
        Exposure exposure = exposures.computeIfAbsent(p.getUniqueId(), id -> new Exposure(now));

        if (exposure.lastMessage == 0 || now - exposure.lastMessage >= REMINDER_MILLIS) {
            exposure.lastMessage = now;
            String position = source.getX() + ", " + source.getY() + ", " + source.getZ();
            Slimefun.getLocalization().sendMessage(p, "messages.radioactive-container", msg -> msg.replace("%location%", position));
            SoundEffect.RADIATION_WARNING_SOUND.playFor(p);
        } else {
            SoundEffect.RADIATION_GEIGER_SOUND.playFor(p);
        }

        // Setting the health directly keeps this non-lethal and does not wear down armor
        if (now - exposure.since >= warningMillis && p.getHealth() > minimumHealth) {
            p.setHealth(Math.max(minimumHealth, p.getHealth() - damage));
            SoundEffect.RADIATION_BURN_SOUND.playFor(p);
        }
    }

    private @Nullable Block findSource(@Nonnull Player p) {
        Block center = p.getLocation().getBlock();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block b = center.getRelative(x, y, z);

                    if (CONTAINERS.contains(b.getType()) && b.getState(false) instanceof Container container && isRadioactive(container) && !BlockStorage.hasBlockInfo(b) && canOpen(p, b)) {
                        return b;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Only players who could empty the container are affected, so it cannot be used to grief visitors.
     */
    boolean canOpen(@Nonnull Player p, @Nonnull Block b) {
        return Slimefun.getProtectionManager().hasPermission(p, b, Interaction.INTERACT_BLOCK);
    }

    private boolean isRadioactive(@Nonnull Container container) {
        Inventory inventory = container instanceof Chest chest ? chest.getBlockInventory() : container.getInventory();

        for (ItemStack item : inventory) {
            if (item != null && item.hasItemMeta() && SlimefunItem.getByItem(item) instanceof Radioactive) {
                return true;
            }
        }

        return false;
    }
}
