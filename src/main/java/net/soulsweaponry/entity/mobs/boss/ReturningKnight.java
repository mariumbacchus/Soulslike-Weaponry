package net.soulsweaponry.entity.mobs.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.soulsweaponry.collision.RotatableHitbox;
import net.soulsweaponry.collision.RotatableHitboxDebugRegistry;
import net.soulsweaponry.config.ReturningKnightConfig;
import net.soulsweaponry.entity.ai.goal.ReturningKnightGoal;
import net.soulsweaponry.entity.ai.goal.events.BulletHell;
import net.soulsweaponry.entity.ai.goal.events.Unbreakable;
import net.soulsweaponry.entity.ai.goal.hitboxes.BossHitboxHelper;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.ObliterateFakeoutHitbox;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.ObliterateHitbox;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.ObliterateShadowHitbox;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.SeismicWaveHitbox;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.maceofspades.MaceOfSpadesHitbox;
import net.soulsweaponry.entity.ai.goal.hitboxes.returningknight.maceofspades.shadow.MaceOfSpadesShadowHitbox;
import net.soulsweaponry.entity.projectile.ReturningProjectile;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;

public class ReturningKnight extends BossEntity<ReturningKnight.States> implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int spawnTicks;

    private final List<UUID> specialSummons = new ArrayList<>();
    private int summonCooldownTicks;
    private boolean hadSpecialSummons;
    private static final int SUMMON_COOLDOWN_TICKS = (int) ReturningKnightConfig.children_of_the_grave_eruption_phase_2_cooldown_until_next_summon_after_last_kill;

    private final RotatableHitbox debugMaceHitbox = BossHitboxHelper.createPlaceholder(new Vec3d(7, 5, 6));
    private final RotatableHitbox debugShadowMaceHitbox = BossHitboxHelper.createPlaceholder(new Vec3d(7, 5, 6));

    private static final Set<States> IGNORE_IDLE = Set.of(States.SPAWN, States.UNBREAKABLE, States.SUMMON, States.OBLITERATE, States.BLIND, States.RUPTURE, States.MACE_OF_SPADES_1);
    private static final Set<States> IGNORE_ANIMATION_SPEED = Set.of(States.SPAWN, States.INITIATE_PHASE_2);
    private static final Set<States> IGNORE_DAMAGE = Set.of(States.SPAWN, States.INITIATE_PHASE_2, States.BULLET_HELL_START, States.BULLET_HELL_TICK, States.BULLET_HELL_END);

    private static final TrackedData<BlockPos> OBLITERATE_TARGET = DataTracker.registerData(ReturningKnight.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<Long> ATTACK_START_WORLD_TIME = DataTracker.registerData(ReturningKnight.class, TrackedDataHandlerRegistry.LONG);

    public ReturningKnight(EntityType<? extends ReturningKnight> entityType, World world) {
        super(entityType, world, BossBar.Color.BLUE, ReturningKnight.States.class);
        this.registerEvent(States.UNBREAKABLE, new Unbreakable(this, 76));
        this.registerEvent(States.BULLET_HELL_START, new BulletHell(this, (int) ReturningKnightConfig.bullet_hell_duration_ticks));
    }

    @Override
    public float getModifiedDamage(float damage) {
        return damage * ReturningKnightConfig.damage_modifier;
    }

    @Override
    protected boolean canRunBossEvents() {
        return super.canRunBossEvents() && !this.isState(States.INITIATE_PHASE_2);
    }

    @Override
    protected boolean shouldPersistState(States state) {
        return state == States.INITIATE_PHASE_2;
    }

    @Override
    protected void onPersistentStateLoaded(States state) {
        if (state == States.INITIATE_PHASE_2) {
            this.phaseTransitionTicks = 0;
            this.setPhaseTwo(false);
        }
    }

    @Override
    protected PassiveHealingConfig getPassiveHealingConfig() {
        return new PassiveHealingConfig(
                ReturningKnightConfig.can_passively_heal_when_idle_and_no_players_around,
                (int) ReturningKnightConfig.delay_until_healing_when_idle_and_no_players_around,
                ReturningKnightConfig.range_in_blocks_players_must_be_within_to_stop_healing_when_idle,
                ReturningKnightConfig.percent_max_health_to_heal_when_idle_and_no_players_around
        );
    }

    @Override
    public double getAnimationSpeed() {
        if (IGNORE_ANIMATION_SPEED.contains(this.getState()) || this.isDead()) {
            return 1D;
        }
        return ReturningKnightConfig.animation_speed;
    }

    private PlayState idle(AnimationState<?> state) {
        // Some animations have idle animations baked into them due to them being made with old geckolib rules
        // Just ignore them so one idle doesn't mess with the other baked-in idle
        if (this.isDead() || IGNORE_IDLE.contains(this.getState())) {
            return PlayState.STOP;
        }
        state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
        return PlayState.CONTINUE;
    }

    private PlayState phase(AnimationState<?> state) {
        if (this.isPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("phase_2"));
        } else {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("phase_1"));
        }
        return PlayState.CONTINUE;
    }

    private PlayState predicate(AnimationState<?> state) {
        state.getController().setAnimationSpeed(this.getAnimationSpeed());
        if (this.isDead()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death_phase_2"));
        } else if (this.isState(States.INITIATE_PHASE_2)) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death_phase_2_transition"));
        } else {
            switch (this.getState()) {
                case SPAWN -> state.getController().setAnimation(RawAnimation.begin().thenPlay("spawn"));

                case UNBREAKABLE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("unbreakable"));
                case SUMMON -> state.getController().setAnimation(RawAnimation.begin().thenPlay("summon_warriors"));
                case OBLITERATE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate"));
                case BLIND -> state.getController().setAnimation(RawAnimation.begin().thenPlay("blinding_reflection"));
                case RUPTURE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("rupture"));
                case MACE_OF_SPADES_1 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_1"));
                case MACE_OF_SPADES_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_2"));
                case MACE_OF_SPADES_3 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_3"));
                case MACE_OF_SPADES_4_SPIN -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_4"));
                case SEISMIC_WAVE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("seismic_wave"));

                case OBLITERATE_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate_phase_2"));
                case OBLITERATE_FAKEOUT_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate_fakeout_phase_2"));
                case MACE_OF_SPADES_1_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_1_phase_2"));
                case MACE_OF_SPADES_2_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_2_phase_2"));
                case MACE_OF_SPADES_3_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_3_phase_2"));
                case SUMMON_RUPTURE_PHASE_2 -> state.getController().setAnimation(RawAnimation.begin().thenPlay("summon_rupture_phase_2"));
                case DARK_CIRCLE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("shadow_orb_phase_2"));
                case BULLET_HELL_START -> state.getController().setAnimation(RawAnimation.begin().thenPlay("bullet_hell_start_phase_2"));
                case BULLET_HELL_TICK -> state.getController().setAnimation(RawAnimation.begin().then("bullet_hell_tick_phase_2", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case BULLET_HELL_END -> state.getController().setAnimation(RawAnimation.begin().thenPlay("bullet_hell_end_phase_2"));

                default -> {
                    if (state.isMoving()) {
                        state.getController().setAnimation(RawAnimation.begin().thenPlay("walk"));
                    } else {
                        state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
                    }
                }
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(OBLITERATE_TARGET, BlockPos.ORIGIN);
        builder.add(ATTACK_START_WORLD_TIME, -1L);
    }

    public static DefaultAttributeContainer.Builder createBossAttributes() {
        return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 50D)
        .add(EntityAttributes.GENERIC_MAX_HEALTH, ReturningKnightConfig.health)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.17D)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 15.0D)
        .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0D)
        .add(EntityAttributes.GENERIC_ARMOR, ReturningKnightConfig.armor);
    }

    @Override
	protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new ReturningKnightGoal(this, 1D, true));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.add(8, new LookAroundGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.add(5, (new RevengeGoal(this)).setGroupRevenge());
		super.initGoals();
	}

    @Override
    public boolean shouldNotTickAttack() {
        return super.shouldNotTickAttack() || this.isState(States.INITIATE_PHASE_2);
    }

    @Override
    public int getTicksUntilDeath() {
        return 120;
    }

    public void setSpawning() {
        this.setState(States.SPAWN);
    }

    @Override
    public boolean isSpawning() {
        return this.isState(States.SPAWN);
    }

    public void setObliterateTarget(BlockPos pos) {
        this.dataTracker.set(OBLITERATE_TARGET, pos);
    }

    public BlockPos getObliterateTarget() {
        return this.dataTracker.get(OBLITERATE_TARGET);
    }

    /**
     * Set to track world age server side in the goal class when the attack starts so the client can predict attack status from the goal class.
     */
    public void setAttackStartWorldTime(long time) {
        this.dataTracker.set(ATTACK_START_WORLD_TIME, time);
    }

    public long getAttackStartWorldTime() {
        return this.dataTracker.get(ATTACK_START_WORLD_TIME);
    }

    public int getSyncedAttackStatusTick() {
        long startTime = this.getAttackStartWorldTime();
        if (startTime < 0L) {
            return 0;
        }
        return (int) (this.getWorld().getTime() + 2 - startTime);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();

        if (this.isSpawning()) {
            this.spawnTicks++;
            
            for (int i = 0; i < 50; i++) {
                Random random = this.getRandom();
                BlockPos pos = this.getBlockPos();
                double d = random.nextGaussian() * 0.05D;
                double e = random.nextGaussian() * 0.05D;
                double newX = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d;
                double newZ = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e;
                double newY = random.nextDouble() - 0.5D + random.nextDouble() * 0.5D;
                getWorld().addParticle(ParticleTypes.SOUL, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/2, newZ/2);
                getWorld().addParticle(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/2, newZ/2);
            }
            
            if (this.spawnTicks % this.getScaledMaxTicks(10) == 0) {
                this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, SoundCategory.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks >= this.getScaledMaxTicks(80)) {
                this.setState(States.IDLE);
            }
        }

        //Unbreakable particles
        if (this.getHealth() <= this.getMaxHealth() * ReturningKnightConfig.unbreakable_percent_health_trigger && !this.isDead() && !this.isState(States.INITIATE_PHASE_2)) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 0));
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 10,
                    (int) (this.getAttackingPlayersAmount() >= ReturningKnightConfig.unbreakable_attacking_players_needed_to_increase_resistance_amp
                                                ? ReturningKnightConfig.unbreakable_resistance_amp_with_more_players
                                                : ReturningKnightConfig.unbreakable_resistance_amp)));

            double d = this.random.nextGaussian() * 0.05D;
            double e = this.random.nextGaussian() * 0.05D;
            double y = this.getY() + (this.isAnyState(States.BULLET_HELL_TICK, States.BULLET_HELL_START, States.BULLET_HELL_END) ? 4 : 5.5f);
            for(int i = 0; i < 2; ++i) {
                double newX = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + d;
                double newZ = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + e;
                double newY = this.random.nextDouble() - 0.5D + this.random.nextDouble() * 0.5D;
                this.getWorld().addParticle(ParticleTypes.WAX_OFF, this.getX(), y, this.getZ(), newX*25, newY*18, newZ*25);
            }
        }
        // Particles around the shadow during dark circle attack
        if (this.getWorld().isClient && this.isState(States.DARK_CIRCLE)) {
            int particleCount = 4;
            double horizontalSpread = 2D;
            double verticalSpread = 4D;
            for (int i = 0; i < particleCount; i++) {
                double x = this.getX() + (this.random.nextDouble() * 2D - 1D) * horizontalSpread;
                double y = this.getY() + 11D + (this.random.nextDouble() * 2D - 1D) * verticalSpread;
                double z = this.getZ() + (this.random.nextDouble() * 2D - 1D) * horizontalSpread;
                this.getWorld().addParticle(
                        ParticleTypes.LARGE_SMOKE, x, y, z,
                        (this.random.nextDouble() - 0.5D) * 0.08D,
                        0.02D,
                        (this.random.nextDouble() - 0.5D) * 0.08D);
            }
        }

        this.updateDebugMaceHitbox();
    }

    private void updateDebugMaceHitbox() {
        if (!this.getWorld().isClient()) {
            return;
        }
        BlockPos targetPos = this.getObliterateTarget();
        if (targetPos.equals(BlockPos.ORIGIN)) {
            return;
        }
        int attackTick = this.getSyncedAttackStatusTick();
        String mainId = "returning_knight_mace_" + this.getUuidAsString();
        String shadowId = "returning_knight_shadow_mace_" + this.getUuidAsString();
        switch (this.getState()) {
            case OBLITERATE -> {
                if (ObliterateHitbox.isObliterateDebugTick(this, attackTick)) {
                    ObliterateHitbox.updateObliterateMaceHitbox(this.debugMaceHitbox, this, targetPos, attackTick);
                }
            }
            case MACE_OF_SPADES_1, MACE_OF_SPADES_2, MACE_OF_SPADES_3, MACE_OF_SPADES_4_SPIN -> {
                if (MaceOfSpadesHitbox.isDebugTick(this, attackTick)) {
                    MaceOfSpadesHitbox.updateMaceHitbox(this.debugMaceHitbox, this, attackTick);
                }
            }
            case SEISMIC_WAVE -> {
                if (SeismicWaveHitbox.isDebugTick(this, attackTick)) {
                    SeismicWaveHitbox.updateMaceHitbox(this.debugMaceHitbox, this, attackTick);
                }
            }
            case OBLITERATE_PHASE_2 -> {
                if (ObliterateShadowHitbox.isObliterateShadowDebugTick(this, attackTick)) {
                    ObliterateShadowHitbox.updateObliterateShadowMaceHitbox(this.debugShadowMaceHitbox, this, targetPos, attackTick);
                }
                if (ObliterateHitbox.isObliterateDebugTick(this, attackTick)) {
                    ObliterateHitbox.updateObliterateMaceHitbox(this.debugMaceHitbox, this, targetPos, attackTick);
                }
            }
            case OBLITERATE_FAKEOUT_PHASE_2 -> {
                if (ObliterateFakeoutHitbox.isDebugTick(this, attackTick)) {
                    ObliterateFakeoutHitbox.updateObliterateMaceHitbox(this.debugMaceHitbox, this, targetPos, attackTick);
                    ObliterateFakeoutHitbox.updateShadowMaceHitbox(this.debugShadowMaceHitbox, this, attackTick);
                }
            }
            case MACE_OF_SPADES_1_PHASE_2, MACE_OF_SPADES_2_PHASE_2, MACE_OF_SPADES_3_PHASE_2 -> {
                if (MaceOfSpadesShadowHitbox.isDebugTick(this, attackTick)) {
                    MaceOfSpadesShadowHitbox.updateMaceHitbox(this.debugShadowMaceHitbox, this, attackTick);
                }
                if (MaceOfSpadesHitbox.isDebugTick(this, attackTick)) {
                    MaceOfSpadesHitbox.updateMaceHitbox(this.debugMaceHitbox, this, attackTick);
                }
            }
        }
        if (this.isPhaseTwo()) {
            RotatableHitboxDebugRegistry.put(this.getWorld(), shadowId, this.debugShadowMaceHitbox);
        }
        RotatableHitboxDebugRegistry.put(this.getWorld(), mainId, this.debugMaceHitbox);
    }
    //TODO gotta make it turn slower, if it starts spinning it looks weird, especially with a giant shadow behind him

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (IGNORE_DAMAGE.contains(this.getState())) {
            return false;
        }
        if (!this.isPhaseTwo() && this.getHealth() - amount < 1f) {
            this.phaseTransitionTicks = 0;
            this.clearStatusEffects();
            this.setState(States.INITIATE_PHASE_2);
            getWorld().playSound(null, this.getBlockPos(), SoundRegistry.KNIGHT_DEATH_EVENT, SoundCategory.HOSTILE, 1f, 1f);
            return false;
        }

        Entity attacker = source.getAttacker();
        Entity sourceEntity = source.getSource();
        if (sourceEntity instanceof ProjectileEntity projectile && !this.isProjectileWhitelisted(projectile)) {
            Entity copied = this.reflectProjectileCopy(projectile, attacker);
            projectile.discard();
            // Could reuse the UUID after discarding the previous but kinda unsafe and is basically a race condition
            if (copied != null) {
                UUID uuid = UUID.randomUUID();
                copied.setUuid(uuid);
                if (copied instanceof ReturningProjectile returningProjectile && returningProjectile.getOwner() instanceof PlayerEntity player) {
                    returningProjectile.saveOnPlayer(player);
                }
                this.getWorld().spawnEntity(copied);
                ParticleHandler.particleSphereList(this.getWorld(), 10, copied.getX(), copied.getY(), copied.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                this.playSound(SoundEvents.ENTITY_BREEZE_SHOOT, 1f, 1f);
            }
            return false;
        }
        return super.damage(source, amount);
    }

    private Entity reflectProjectileCopy(ProjectileEntity projectile, Entity target) {
        if (this.getWorld().isClient()) {
            return null;
        }
        Entity copiedEntity = projectile.getType().create(this.getWorld());
        if (!(copiedEntity instanceof ProjectileEntity copiedProjectile)) {
            return null;
        }
        copiedProjectile.copyFrom(projectile);
        Vec3d direction;
        if (target != null && target != this) {
            Vec3d start = projectile.getPos();
            Vec3d targetPos = target.getPos().add(0.0D, target.getHeight() * 0.6D, 0.0D);
            direction = targetPos.subtract(start).normalize();
        } else {
            direction = projectile.getVelocity().multiply(-1.0D).normalize();
        }
        double speed = Math.max(projectile.getVelocity().length(), 0.6D);
        Vec3d spawnPos = projectile.getPos().add(direction.multiply(0.75D));
        copiedProjectile.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
        copiedProjectile.setVelocity(direction.multiply(speed));
        copiedProjectile.velocityModified = true;
        copiedProjectile.setYaw((float)(MathHelper.atan2(direction.x, direction.z) * MathHelper.DEGREES_PER_RADIAN));
        copiedProjectile.setPitch((float)(-(MathHelper.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * MathHelper.DEGREES_PER_RADIAN)));
        return copiedProjectile;
    }

    @Override
    public String[] getWhitelistedProjectiles() {
        return ReturningKnightConfig.projectile_immunity_whitelist;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return ReturningKnightConfig.status_effect_blacklist;
    }

    @Override
    public boolean disablesShield() {
        return ReturningKnightConfig.disables_shields;
    }

    @Override
    public boolean hasInvertedHealingAndHarm() {
        return ReturningKnightConfig.has_inverted_heal_and_harm;
    }

    @Override
    public boolean isFireImmune() {
        return ReturningKnightConfig.is_fire_immune;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
        controllers.add(new AnimationController<>(this, "idle_controller", 0, this::idle));
        controllers.add(new AnimationController<>(this, "phase_controller", 0, this::phase));
    }

    @Override
    public double getBoneResetTime() {
        // TODO rmeove or set to 5 and set transitionTickTime in registerControllers to 5 too, fix the snap in blockbench
        // by adding a 360 to 0 rotation with step which is instant
        return 0; // Snap back after animations like rotation so there is no awkward spin after 360 spin attacks finish
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    public int getXp() {
        return (int) ReturningKnightConfig.xp;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.isState(States.INITIATE_PHASE_2) && this.canTickPersistentState()) {
            this.initiatePhaseTwo(200, 120, 90);

            if (this.phaseTransitionTicks >= 90 && this.phaseTransitionTicks <= 130) {
                if (!this.getWorld().isClient) {
                    ParticleHandler.particleOutburstMap(this.getWorld(), 30, this.getX(), this.getY(), this.getZ(), ParticleEvents.OBLITERATE_MAP, 1f);
                }
            }
            if (this.phaseTransitionTicks == 115) {
                this.getWorld().playSound(null, this.getBlockPos(), SoundRegistry.RETURNING_KNIGHT_PHASE_2_SCREAM, SoundCategory.HOSTILE, 10f, 1f);
            }
            if (this.phaseTransitionTicks == 120) {
                CustomDeathHandler.deathExplosionEvent(this.getWorld(), this.getPos(), SoundRegistry.DAWNBREAKER_EVENT, List.of(ParticleRegistry.NIGHTFALL_PARTICLE, ParticleRegistry.PURPLE_FLAME, ParticleTypes.LARGE_SMOKE));
                this.setCustomName(Text.translatable("entity.soulsweapons.returning_knight_phase_2"));
                this.bossBar.setColor(BossBar.Color.PURPLE); //TODO remove when adding custom bossbar
            }
        }
        // Cooldown for spawning summons for EruptionSummon (phase 2)
        if (this.summonCooldownTicks > 0) {
            this.summonCooldownTicks--;
        }
        boolean summonsAlive = this.hasSpecialSummonsAlive();
        if (this.hadSpecialSummons && !summonsAlive) {
            this.summonCooldownTicks = SUMMON_COOLDOWN_TICKS;
        }
        this.hadSpecialSummons = summonsAlive;

        this.breakSurroundingBlocks();
    }

    /**
     * @return Whether the cooldown for summoning is 0, mainly to be used during phase 2 EruptionSummon attack
     * since it's annoying that as soon as you kill the Elite Remnants they instantly spawn again
     */
    public boolean canSummonAgain() {
        return this.summonCooldownTicks == 0;
    }

    public boolean hasSpecialSummonsAlive() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            // Use iterator for safely removing of the uuids of entities that don't exist anymore
            Iterator<UUID> iterator = this.specialSummons.iterator();
            while (iterator.hasNext()) {
                UUID uuid = iterator.next();
                Entity entity = serverWorld.getEntity(uuid);
                if (entity == null || !entity.isAlive()) {
                    iterator.remove();
                }
            }
            return !this.specialSummons.isEmpty();
        }
        return false;
    }

    public void addSpecialSummon(UUID uuid) {
        this.specialSummons.add(uuid);
    }

    @Override
    public boolean isTeammate(Entity other) {
        return this.specialSummons.contains(other.getUuid()) || super.isTeammate(other);
    }

    public boolean isBulletHellActive() {
        return this.isAnyState(States.BULLET_HELL_START, States.BULLET_HELL_TICK, States.BULLET_HELL_END);
    }

    @Override
    public SoundEvent getBossMusic() {
        return null;
    }

    @Override
    public boolean hasBossMusic() {
        return false;
    }

    @Override
    public List<ParticleEffect> getDeathParticles() {
        return List.of(ParticleTypes.LARGE_SMOKE, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleRegistry.PURPLE_FLAME);
    }

    protected SoundEvent getAmbientSound() {
        return this.isPhaseTwo() ? SoundRegistry.RETURNING_KNIGHT_PHASE_2_IDLE : SoundRegistry.DEATH_SCREAMS_EVENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.KNIGHT_HIT_EVENT;
    }

    protected SoundEvent getDeathSound() {
        return SoundRegistry.RETURNING_KNIGHT_PHASE_2_DEATH;
    }

    public enum States {
        IDLE, SPAWN, INITIATE_PHASE_2,
        OBLITERATE, BLIND, SUMMON, RUPTURE, UNBREAKABLE, SEISMIC_WAVE,
        MACE_OF_SPADES_1, MACE_OF_SPADES_2, MACE_OF_SPADES_3, MACE_OF_SPADES_4_SPIN,

        OBLITERATE_PHASE_2, OBLITERATE_FAKEOUT_PHASE_2, MACE_OF_SPADES_1_PHASE_2, MACE_OF_SPADES_2_PHASE_2, MACE_OF_SPADES_3_PHASE_2,
        SUMMON_RUPTURE_PHASE_2, DARK_CIRCLE, BULLET_HELL_START, BULLET_HELL_TICK, BULLET_HELL_END
    }
}
