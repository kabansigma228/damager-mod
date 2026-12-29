package dev.example.damager;

import net.fabricmc.api.ModInitializer;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class DamagerMod implements ModInitializer {
    public static final String MOD_ID = "damager";

    public static final Block DAMAGER_BLOCK = Registry.register(
        Registries.BLOCK,
        Identifier.of(MOD_ID, "damager"),
        new DamagerBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(3.5f))
    );

    public static final Item DAMAGER_ITEM = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "damager"),
        new BlockItem(DAMAGER_BLOCK, new Item.Settings())
    );

    public static BlockEntityType<DamagerBlockEntity> DAMAGER_BLOCK_ENTITY;

    @Override
    public void onInitialize() {
        DAMAGER_BLOCK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(MOD_ID, "damager"),
            BlockEntityType.Builder.create(DamagerBlockEntity::new, DAMAGER_BLOCK).build()
        );
    }
}
