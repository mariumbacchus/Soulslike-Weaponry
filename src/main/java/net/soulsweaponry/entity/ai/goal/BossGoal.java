package net.soulsweaponry.entity.ai.goal;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.ai.goal.attacks.BossAttack;
import net.soulsweaponry.entity.mobs.LivingEntityTarget;
import net.soulsweaponry.entity.mobs.boss.BossEntity;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class BossGoal<S extends Enum<S>, B extends BossEntity<S>, G extends BossGoal<S, B, G>> extends MeleeAttackGoal {
    public final B boss;
    public final World world;
    public int attackStatus;
    public int specialCooldown;
    public int attackCooldown;
    public int attackLength;
    /**
     * Map of states and the attack tied to the state, such as Returning Knight's Obliterate attack
     */
    private final Map<S, BossAttack<S, B, G>> attacks = new LinkedHashMap<>();
    @Nullable
    private BossAttack<S, B, G> currentAttack;
    private boolean firstAttackDone;
    // Values for the boss to still finish the current attack even when the target disappears (dies, hides or quits game)
    @Nullable
    private LivingEntity attackTarget;
    @Nullable
    private LivingEntityTarget ghostTarget;
    @Nullable
    private Vec3d lastTargetPos;

    public BossGoal(B boss, double speed, boolean pauseWhenMobIdle) {
        super(boss, speed, pauseWhenMobIdle);
        this.boss = boss;
        this.world = boss.getWorld();
    }

    @Override
    public boolean shouldContinue() {
        // Continue the chosen attack even if target disappeared
        return this.currentAttack != null || super.shouldContinue();
    }

    @Override
    public boolean canStop() {
        // Finish the chosen attack even if target disappeared
        // NOTE: Prevents other goals from taking over, like swimming, so the boss is really committed to this attack
        return this.currentAttack == null || this.boss.shouldNotTickAttack();
    }

    @Override
    public void stop() {
        super.stop();
        this.attackCooldown = 20;
        this.specialCooldown = 20;
        this.attackStatus = 0;
        this.attackLength = 0;
        this.resetAttackVariables();
        this.currentAttack = null;
        this.firstAttackDone = false;
        this.clearAttackTarget();
    }

    @Override
    public void start() {
        super.start();
        if (!this.boss.shouldNotTickAttack()) {
            this.boss.setIdle();
        }
    }

    @Override
    public boolean canStart() {
        if (this.boss.shouldNotTickAttack()) {
            return false;
        }
        return super.canStart();
    }

    @Override
    protected void attack(LivingEntity target) {}

    @Override
    public void tick() {
        if (this.boss.shouldNotTickAttack()) {
            this.cancelCurrentAttack();
            return;
        }
        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        this.specialCooldown = Math.max(this.specialCooldown - 1, 0);
        // Might need to add other forms for travel method with if statement to prio that over super.tick() like in DayStalker or NightProwler cases with flying,
        // that may need to be its own goal instead though
        LivingEntity target = this.boss.getTarget();
        if (target != null && target.isAlive()) {
            super.tick();
            // Stop chasing if the entity is close
            double reach = this.boss.getWidth() * 1.5f + target.getWidth();
            if (this.boss.squaredDistanceTo(target) <= reach * reach) {
                this.boss.getNavigation().stop();
            }
        }
        // Attack logic, will choose a random attack based on weight and perform it
        // Got to have this check twice since the attack would override the event animation after the event was triggered so the event would never happen
        if (target != null && target.isAlive() && this.canIssueAttack()) {
            if (FabricLoader.getInstance().isDevelopmentEnvironment() && this.getDebugState() != null) {
                S state = this.getDebugState();
                BossAttack<S, B, G> attack = this.attacks.get(state);
                if (attack.canTrigger(target)) {
                    SoulsWeaponry.LOGGER.warn("Debug mode enabled for boss {}, state set to {}", this.boss, state);
                    this.prepareAttack(state, attack, target);
                }
            } else {
                this.checkAndSetAttack(target);
            }
        }
        // Fetch the current attack and tick it based on what is set by checkAndSetAttack(target)
        // NB! states that aren't attacks can still be fetched like IDLE and SPAWN
        if (this.currentAttack != null && this.isValidState(this.boss.getState())) {
            LivingEntity attackTarget = this.getAttackTarget();
            if (attackTarget != null) {
                this.currentAttack.tick(attackTarget, this.attackStatus);
            }
        }
    }

    public void cancelCurrentAttack() {
        BossAttack<S, B, G> attack = this.currentAttack;
        this.currentAttack = null;
        this.attackStatus = 0;
        this.attackLength = 0;
        if (attack != null) {
            attack.resetAttackVariables();
        }
        this.boss.getNavigation().stop();
        this.clearAttackTarget();
    }

    public boolean canIssueAttack() {
        return !this.isCoolingDown() && this.boss.isIdle();
    }

    public boolean isValidState(S state) {
        return this.attacks.containsKey(state);
    }

    /**
     * Sets the next attack for the boss, chosen randomly with the weight of the attacks increasing or decreasing the chances
     * for it to happen.
     * <p>
     *     If {@link #getFirstAggroAttack()} returns not null and {@link #firstAttackDone} is false, then
     *     the attack/state in {@link #getFirstAggroAttack()} will trigger if {@link BossAttack#canTrigger(LivingEntity)}
     *     returns true.
     * </p>
     * <p>
     *     {@link BossAttack#canTrigger(LivingEntity)} will be called once the attack is chosen along with checking
     *     whether the attack is a special attack and the special attack cooldown is still ticking down, if it returns false
     *     then the attack is canceled and the method tries to pick a new attack again. If attempts go past the
     *     <b>attempts</b> variable then the method gives up and tries again next tick.
     * </p>
     */
    public void checkAndSetAttack(LivingEntity target) {
        Map<S, BossAttack<S, B, G>> available = this.collectAttacks(target);
        if (this.shouldPrintStateChances()) {
            SoulsWeaponry.LOGGER.info("\n{}", this.getAttackWeightChances(available));
        }
        // Initial attack might not be in the available map at the start so use original one
        if (!this.firstAttackDone && this.getFirstAggroAttack() != null) {
            this.firstAttackDone = true;
            S state = this.getFirstAggroAttack();
            BossAttack<S, B, G> attack = this.attacks.get(state);
            if (attack.isAvailable() && attack.canTrigger(target)) {
                this.prepareAttack(this.getFirstAggroAttack(), this.attacks.get(this.getFirstAggroAttack()), target);
                return;
            }
        }
        int totalWeight = this.getTotalAttackWeight(available);
        if (totalWeight <= 0) {
            return;
        }
        int attempts = available.size();
        for (int i = 0; i < attempts; i++) {
            int randomWeight = this.boss.getRandom().nextInt(totalWeight);
            for (Map.Entry<S, BossAttack<S, B, G>> entry : available.entrySet()) {
                BossAttack<S, B, G> attack = entry.getValue();
                randomWeight -= attack.getWeight();
                if (randomWeight < 0) {
                    this.prepareAttack(entry.getKey(), attack, target);
                    return;
                }
            }
        }
    }

    /**
     * Collects attacks that can currently be selected instead of considering ones out of reach.
     * Will now properly ignore attacks that shouldn't be able to be selected if one is for example
     * only for phase 2.
     */
    private Map<S, BossAttack<S, B, G>> collectAttacks(LivingEntity target) {
        Map<S, BossAttack<S, B, G>> available = new LinkedHashMap<>();
        for (Map.Entry<S, BossAttack<S, B, G>> entry : this.attacks.entrySet()) {
            BossAttack<S, B, G> attack = entry.getValue();
            if (attack.getWeight() > 0
                    && attack.isAvailable()
                    && !(attack.isSpecialAttack() && this.isSpecialCoolingDown())
                    && attack.canTrigger(target)) {
                available.put(entry.getKey(), attack);
            }
        }
        return available;
    }

    public void prepareAttack(S state, BossAttack<S, B, G> attack, LivingEntity target) {
        this.attackStatus = 0;
        this.attackLength = attack.getAttackLength();
        attack.initiateAttackVariables(target);
        this.boss.setState(state);
        this.currentAttack = attack;
        this.attackTarget = target;
        this.lastTargetPos = target.getPos();
    }

    public void checkAndReset(BossAttack<S, B, G> attack, int attackCooldown, int specialCooldown) {
        if (this.attackStatus > this.getScaledAttackLength()) {
            this.attackStatus = 0;
            this.attackLength = 0;
            this.currentAttack = null;
            this.boss.setIdle();
            this.attackCooldown = this.getModifiedCooldown(attackCooldown);
            this.specialCooldown = this.getModifiedSpecialCooldown(specialCooldown);
            attack.resetAttackVariables();
            this.clearAttackTarget();
        }
    }

    public int getScaledAttackLength() {
        return (int) Math.ceil(this.attackLength / this.boss.getAnimationSpeed());
    }

    public void resetAttackVariables() {
        for (BossAttack<S, B, G> attack : this.attacks.values()) {
            attack.resetAttackVariables();
        }
    }

    /**
     * Returns true if the target is currently eating or drinking to restore health,
     * basically input reading.
     */
    public boolean isTargetHealing(LivingEntity target) {
        for (Hand hand : Hand.values()) {
            ItemStack stack = target.getStackInHand(hand);
            if (target.isUsingItem()) {
                switch (stack.getUseAction()) {
                    case EAT, DRINK -> {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Returns a string of all attacks along with the weight and chance for them to happen.
     * <p>
     *     Example usage: {@code SoulsWeaponry.LOGGER.info("\n{}", this.getAttackWeightChances());}
     * </p>
     */
    public String getAttackWeightChances(Map<S, BossAttack<S, B, G>> attacks) {
        int totalWeight = this.getTotalAttackWeight(attacks);
        if (totalWeight <= 0) {
            return "No eligible attacks";
        }
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<S, BossAttack<S, B, G>> entry : attacks.entrySet()) {
            BossAttack<S, B, G> attack = entry.getValue();
            double chance = attack.getWeight() / (double) totalWeight * 100.0D;
            builder.append(entry.getKey())
                    .append(": ")
                    .append(String.format(java.util.Locale.ROOT, "%.2f", chance))
                    .append("% weight=")
                    .append(attack.getWeight())
                    .append("\n");
        }
        return builder.toString();
    }

    public abstract int getModifiedCooldown(int cooldown);
    public abstract int getModifiedSpecialCooldown(int specialCooldown);

    public void addAttack(S state, BossAttack<S, B, G> attack) {
        this.attacks.put(state, attack);
    }

    public boolean isSpecialCoolingDown() {
        return this.specialCooldown > 0;
    }

    public boolean isCoolingDown() {
        return this.attackCooldown > 0;
    }

    public void increaseAttackStatus() {
        this.attackStatus++;
    }

    @SuppressWarnings("unchecked")
    protected G self() {
        return (G) this;
    }

    public World getWorld() {
        return world;
    }

    public B getBoss() {
        return boss;
    }

    public int getTotalAttackWeight(Map<S, BossAttack<S, B, G>> attacks) {
        return attacks.values().stream()
                .mapToInt(BossAttack::getWeight)
                .sum();
    }


    @Nullable
    public BossAttack<S, B, G> getCurrentAttack() {
        return currentAttack;
    }

    /**
     * Returns null by default, if not null then this will override any other attack so the boss
     * will only do this state/attack. Meant for debugging specific states/attacks.
     */
    @Nullable
    public S getDebugState() {
        return null;
    }

    /**
     * Returns true if the first aggro attack has been performed. When the boss stops the goal,
     * the variable returns to false so the first attack can be performed again.
     */
    public boolean isFirstAttackDone() {
        return firstAttackDone;
    }

    /**
     * Returns null by default, if not null then the boss will always perform this attack first
     * when aggroing a new target.
     */
    @Nullable
    public S getFirstAggroAttack() {
        return null;
    }

    /**
     * Return true to print chances for each attack to trigger each call for {@link #checkAndSetAttack(LivingEntity)}.
     */
    public boolean shouldPrintStateChances() {
        return false;
    }

    /**
     * Returns the original attack target, even if the boss loses aggro.
     * If the target dies or disappears, creates a temporary ghost at its
     * last known position so the current attack can finish normally.
     */
    @Nullable
    private LivingEntity getAttackTarget() {
        if (this.attackTarget == null) {
            return null;
        }
        if (this.ghostTarget != null) {
            return this.ghostTarget;
        }
        boolean invalid = !this.attackTarget.isAlive()
                || this.attackTarget.isRemoved()
                || this.attackTarget.getWorld() != this.boss.getWorld()
                || (this.attackTarget instanceof PlayerEntity player && (player.isCreative() || player.isSpectator()));
        if (invalid) {
            if (this.lastTargetPos == null) {
                return null;
            }
            this.ghostTarget = new LivingEntityTarget(
                    this.world,
                    Math.max(10, this.getScaledAttackLength() - this.attackStatus + 10)
            );
            this.ghostTarget.setPosition(this.lastTargetPos);
            this.world.spawnEntity(this.ghostTarget);
            return this.ghostTarget;
        }
        this.lastTargetPos = this.attackTarget.getPos();
        return this.attackTarget;
    }

    private void clearAttackTarget() {
        if (this.ghostTarget != null) {
            this.ghostTarget.discard();
            this.ghostTarget = null;
        }
        this.attackTarget = null;
        this.lastTargetPos = null;
    }
}
