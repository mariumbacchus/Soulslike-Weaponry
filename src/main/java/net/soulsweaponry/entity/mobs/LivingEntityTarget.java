package net.soulsweaponry.entity.mobs;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Arm;
import net.minecraft.world.World;
import net.soulsweaponry.registry.EntityRegistry;

import java.util.List;

public class LivingEntityTarget extends LivingEntity {

    public int maxAge = 200;

    /**
     * "Ghost" entity for bosses to target for a limited time to finish their attack
     * if the original target died or disappeared.
     */
    public LivingEntityTarget(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.setInvisible(true);
        this.setInvulnerable(true);
        this.setNoGravity(true);
        this.setSilent(true);
    }

    /**
     * "Ghost" entity for bosses to target for a limited time to finish their attack
     * if the original target died or disappeared.
     */
    public LivingEntityTarget(World world, int maxAge) {
        this(EntityRegistry.LIVING_ENTITY_TARGET, world);
        this.maxAge = maxAge;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age >= this.maxAge && !this.getWorld().isClient) {
            this.discard();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("MaxAge", this.maxAge);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("MaxAge")) {
            this.maxAge = nbt.getInt("MaxAge");
        }
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public Iterable<ItemStack> getArmorItems() {
        return List.of();
    }

    @Override
    public ItemStack getEquippedStack(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void equipStack(EquipmentSlot slot, ItemStack stack) {}

    @Override
    public Arm getMainArm() {
        return Arm.LEFT;
    }
}
