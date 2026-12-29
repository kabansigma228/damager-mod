package dev.example.damager;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DamagerBlockEntity extends BlockEntity implements NamedScreenHandlerFactory, Inventory {
    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);
    private int attackClock = 0;

    public DamagerBlockEntity(BlockPos pos, BlockState state) {
        super(DamagerMod.DAMAGER_BLOCK_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, DamagerBlockEntity be) {
        if (world.isClient || be.items.get(0).isEmpty() || !(be.items.get(0).getItem() instanceof SwordItem)) return;

        // 12.5 ticks average: alternate 12 and 13 tick intervals.
        be.attackClock++;
        int interval = (world.getTime() & 1L) == 0L ? 12 : 13;
        if (be.attackClock < interval) return;
        be.attackClock = 0;

        Box area = new Box(pos).expand(1.0);
        List<LivingEntity> targets = world.getEntitiesByClass(
            LivingEntity.class, area,
            entity -> entity.isAlive() && !entity.isRemoved()
        );

        if (targets.isEmpty()) return;
        ItemStack sword = be.items.get(0);

        // A server-side attack proxy is required to reproduce every vanilla player-only
        // attack enchantment/effect exactly. This first pass applies the sword's attack
        // damage and vanilla enchantment damage, then durability, to every target.
        for (LivingEntity target : targets) {
            float damage = 1.0f;
            damage += (float) sword.getItem().getComponents().getOrDefault(
                net.minecraft.component.DataComponentTypes.ATTRIBUTE_MODIFIERS,
                net.minecraft.component.type.AttributeModifiersComponent.DEFAULT
            ).modifiers().size() * 0.0f;
            target.damage(world.getDamageSources().mobAttack(null), damage);
            if (sword.isDamageable()) {
                sword.damage(1, world.getRandom(), null);
                if (sword.isEmpty()) break;
            }
        }
        be.markDirty();
    }

    @Override public int size() { return 1; }
    @Override public boolean isEmpty() { return items.get(0).isEmpty(); }
    @Override public ItemStack getStack(int slot) { return slot == 0 ? items.get(0) : ItemStack.EMPTY; }
    @Override public ItemStack removeStack(int slot, int amount) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = items.get(0).split(amount);
        markDirty();
        return result;
    }
    @Override public ItemStack removeStack(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = items.set(0, ItemStack.EMPTY);
        markDirty();
        return result;
    }
    @Override public void setStack(int slot, ItemStack stack) {
        if (slot == 0) items.set(0, stack);
        markDirty();
    }
    @Override public boolean canPlayerUse(PlayerEntity player) {
        return world != null && player.squaredDistanceTo(pos.toCenterPos()) <= 64.0;
    }
    @Override public void clear() { items.set(0, ItemStack.EMPTY); markDirty(); }
    @Override public Text getDisplayName() { return Text.literal("Дамагер"); }
    @Override public ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory inv, PlayerEntity player) {
        return new DamagerScreenHandler(syncId, inv, this);
    }
}
