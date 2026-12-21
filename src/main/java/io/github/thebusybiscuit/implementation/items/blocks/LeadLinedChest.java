package io.github.thebusybiscuit.slimefun4.implementation.items.blocks;

import javax.annotation.ParametersAreNonnullByDefault;

import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.handlers.BlockUseHandler;
import io.github.thebusybiscuit.slimefun4.core.services.sounds.SoundEffect;
import io.github.thebusybiscuit.slimefun4.implementation.handlers.VanillaInventoryDropHandler;
import io.github.thebusybiscuit.slimefun4.implementation.tasks.armor.RadioactiveContainerTask;

/**
 * A container that shields its surroundings from the radioactive items stored inside.
 * It keeps the vanilla {@link Barrel} inventory, so hoppers and cargo networks work as usual.
 * 
 * @see RadioactiveContainerTask
 */
public class LeadLinedChest extends SlimefunItem {

    @ParametersAreNonnullByDefault
    public LeadLinedChest(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);

        addItemHandler(new VanillaInventoryDropHandler<>(Barrel.class) {

            @Override
            public boolean isExplosionAllowed(Block b) {
                // Explosions would delete the contents
                return false;
            }
        });

        addItemHandler((BlockUseHandler) e -> SoundEffect.LEAD_LINED_CHEST_OPEN_SOUND.playFor(e.getPlayer()));
    }

}
