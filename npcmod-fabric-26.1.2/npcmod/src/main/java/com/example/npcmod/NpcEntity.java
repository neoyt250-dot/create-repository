package com.example.npcmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * A stationary, killable humanoid NPC.
 * Extends PathfinderMob, so it is a normal living entity: it takes damage, knockback,
 * fall damage, etc. and dies at 0 HP. It is NOT invulnerable.
 */
public class NpcEntity extends PathfinderMob {

    /** Slots a player may fill by right-clicking. */
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    public NpcEntity(EntityType<? extends NpcEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired(); // never despawns
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        // Only "look" behaviour: the NPC stands still and watches nearby players.
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // ---------------------------------------------------------------- right-click

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        // Only the server changes inventories; the client just reports "handled".
        if (!(this.level() instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        // Main hand only, so one click doesn't fire twice (once per hand).
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        // Empty hand + sneak: take back everything the NPC wears/holds.
        if (held.isEmpty()) {
            if (!player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }
            boolean tookAny = false;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack worn = this.getItemBySlot(slot);
                if (!worn.isEmpty()) {
                    this.setItemSlot(slot, ItemStack.EMPTY);
                    giveToPlayer(player, worn); // the stack MOVES, it is never copied
                    tookAny = true;
                }
            }
            return tookAny ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
        }

        EquipmentSlot slot = slotFor(held);

        ItemStack previous = this.getItemBySlot(slot);
        this.setItemSlot(slot, held.copyWithCount(1)); // equip exactly ONE item
        if (!player.getAbilities().instabuild) {
            held.shrink(1);                            // consume it (not in creative)
        }
        if (!previous.isEmpty()) {
            giveToPlayer(player, previous);            // swap: old item goes back to the player
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Armor -> its own slot (via the item's Equippable component), shield -> offhand, everything else -> main hand. */
    private EquipmentSlot slotFor(ItemStack stack) {
        if (stack.is(Items.SHIELD)) {
            return EquipmentSlot.OFFHAND;
        }
        EquipmentSlot slot = this.getEquipmentSlotForItem(stack);
        for (EquipmentSlot allowed : SLOTS) {
            if (allowed == slot) {
                return slot;
            }
        }
        return EquipmentSlot.MAINHAND; // body/saddle/etc. not supported -> hold it instead
    }

    private static void giveToPlayer(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // ---------------------------------------------------------------- death

    /**
     * Vanilla only drops mob equipment with a small random chance (~8.5 %).
     * We want everything back, so drop all gear ourselves and clear the slots
     * before vanilla's death logic runs (clearing the slots prevents duplicates).
     */
    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel serverLevel && !this.isRemoved()) {
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = this.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    this.setItemSlot(slot, ItemStack.EMPTY);
                    serverLevel.addFreshEntity(
                            new ItemEntity(serverLevel, this.getX(), this.getY() + 0.5, this.getZ(), stack));
                }
            }
        }
        super.die(source);
    }
}
