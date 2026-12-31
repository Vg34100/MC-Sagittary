package net.vg.sagittary.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? } else {
/*import net.minecraft.nbt.CompoundTag;
*///? }
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.component.effects.ComponentEffect;
import net.vg.sagittary.item.ComponentArrowItem;
import net.vg.sagittary.registry.ObjectRegistry;

public class ComponentArrowEntity extends AbstractArrow {
    //? if <1.21 {
    /*public net.minecraft.util.RandomSource getRandom() { return this.random; }
    *///? }
    private static final EntityDataAccessor<String> TIP_COMPONENT = SynchedEntityData.defineId(ComponentArrowEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> SHAFT_COMPONENT = SynchedEntityData.defineId(ComponentArrowEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> FLETCHING_COMPONENT = SynchedEntityData.defineId(ComponentArrowEntity.class, EntityDataSerializers.STRING);

    private ArrowComponent tipComponent = ArrowComponent.FLINT_TIP;
    private ArrowComponent shaftComponent = ArrowComponent.STICK_SHAFT;
    private ArrowComponent fletchingComponent = ArrowComponent.FEATHER_FLETCHING;
    private ItemStack originalPickupStack = ItemStack.EMPTY;

    // Effect instances for each component
    private ComponentEffect tipEffect = ArrowComponent.FLINT_TIP.createEffect();
    private ComponentEffect shaftEffect = ArrowComponent.STICK_SHAFT.createEffect();
    private ComponentEffect fletchingEffect = ArrowComponent.FEATHER_FLETCHING.createEffect();

    // Persistent counters for effects that need state across recreations
    private int bounceCount = 0;
    private int pierceCount = 0;
    /** Vanilla archer flavour kept on their component arrows: 1 = stray slowness, 2 = bogged poison. */
    private int archerEffect = 0;
    /** Echo shard tips: ticks spent listening while stuck, and the cooldown after a vibration. */
    private int echoListenTicks = 0;
    private int echoCooldown = 0;
    private net.minecraft.core.BlockPos stuckBlock;

    public ComponentArrowEntity(EntityType<? extends ComponentArrowEntity> entityType, Level level) {
        super(entityType, level);
    }

    // Constructor for dispensers (no LivingEntity shooter)
    public ComponentArrowEntity(Level level, double x, double y, double z, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        //? if >=1.21 {
        super(ObjectRegistry.COMPONENT_ARROW_ENTITY.get(), x, y, z, level, pickupItemStack, firedFromWeapon);
        //? } else {
        /*super(ObjectRegistry.COMPONENT_ARROW_ENTITY.get(), x, y, z, level);
        *///? }

        // Store the original ItemStack for component loading
        this.originalPickupStack = pickupItemStack.copy();

        // Force reload components from the correct ItemStack
        if (pickupItemStack.getItem() instanceof ComponentArrowItem) {
            loadComponentsFromStack(pickupItemStack);
        }
    }

    public ComponentArrowEntity(Level level, LivingEntity shooter, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        //? if >=1.21 {
        super(ObjectRegistry.COMPONENT_ARROW_ENTITY.get(), shooter, level, pickupItemStack, firedFromWeapon);
        //? } else {
        /*super(ObjectRegistry.COMPONENT_ARROW_ENTITY.get(), shooter, level);
        *///? }
        this.originalPickupStack = pickupItemStack.copy();
        if (pickupItemStack.getItem() instanceof ComponentArrowItem) {
            loadComponentsFromStack(pickupItemStack);
        }
        var archer = net.vg.sagittary.loot.MobArrows.of(shooter);
        if (archer == net.vg.sagittary.loot.MobArrows.Archer.STRAY) archerEffect = 1;
        else if (archer == net.vg.sagittary.loot.MobArrows.Archer.BOGGED) archerEffect = 2;
    }

    //? if >=1.21 {
    @Override
    //? }
    protected void setPickupItemStack(ItemStack itemStack) {
        //? if >=1.21 {
        super.setPickupItemStack(itemStack);
        //? } else {
        /*originalPickupStack = itemStack.copyWithCount(1);
        *///? }
        if (itemStack.getItem() instanceof ComponentArrowItem) {
            loadComponentsFromStack(itemStack);
        }
    }

    /**
     * Helper method to load components and effects from an ItemStack
     */
    private void loadComponentsFromStack(ItemStack itemStack) {
        this.tipComponent = ComponentArrowItem.getTipFromStack(itemStack);
        this.shaftComponent = ComponentArrowItem.getShaftFromStack(itemStack);
        this.fletchingComponent = ComponentArrowItem.getFletchingFromStack(itemStack);

        // Create effect instances
        this.tipEffect = this.tipComponent.createEffect();
        this.shaftEffect = this.shaftComponent.createEffect();
        this.fletchingEffect = this.fletchingComponent.createEffect();

        // Sync to client - store in local vars first to ensure proper ordering
        String tipName = this.tipComponent.getMaterialName();
        String shaftName = this.shaftComponent.getMaterialName();
        String fletchingName = this.fletchingComponent.getMaterialName();

        this.entityData.set(TIP_COMPONENT, tipName);
        this.entityData.set(SHAFT_COMPONENT, shaftName);
        this.entityData.set(FLETCHING_COMPONENT, fletchingName);

        // Force a read-back to ensure entityData is flushed/committed
        // (This appears to be necessary for proper client sync)
        this.entityData.get(TIP_COMPONENT);
        this.entityData.get(SHAFT_COMPONENT);
        this.entityData.get(FLETCHING_COMPONENT);

        // Apply initial modifiers from all effects
        this.tipEffect.applyInitialModifiers(this);
        this.shaftEffect.applyInitialModifiers(this);
        this.fletchingEffect.applyInitialModifiers(this);
    }

    private void ensureComponentStateLoaded() {
        if (this.level().isClientSide()) {
            // On client: sync effects from entity data (onSyncedDataUpdated may not fire for initial spawn)
            String syncedTip = this.entityData.get(TIP_COMPONENT);
            String syncedShaft = this.entityData.get(SHAFT_COMPONENT);
            String syncedFletching = this.entityData.get(FLETCHING_COMPONENT);

            // Check if our current components match the synced data
            if (!this.tipComponent.getMaterialName().equals(syncedTip) ||
                !this.shaftComponent.getMaterialName().equals(syncedShaft) ||
                !this.fletchingComponent.getMaterialName().equals(syncedFletching)) {

                // Update components and effects to match synced data
                this.tipComponent = ArrowComponent.getByMaterialAndType(syncedTip, ArrowComponent.ComponentType.TIP);
                this.shaftComponent = ArrowComponent.getByMaterialAndType(syncedShaft, ArrowComponent.ComponentType.SHAFT);
                this.fletchingComponent = ArrowComponent.getByMaterialAndType(syncedFletching, ArrowComponent.ComponentType.FLETCHING);
                this.tipEffect = this.tipComponent.createEffect();
                this.shaftEffect = this.shaftComponent.createEffect();
                this.fletchingEffect = this.fletchingComponent.createEffect();
            }
            return;
        }

        // Server-side: reload from ItemStack if it has valid component data
        //? if >=1.21 {
        ItemStack stack = this.getPickupItemStackOrigin();
        //? } else {
        /*ItemStack stack = originalPickupStack;
        *///? }
        if (stack != null
                && !stack.isEmpty()
                && stack.getItem() instanceof ComponentArrowItem
                && ComponentArrowItem.hasArrowParts(stack)) {
            this.tipComponent = ComponentArrowItem.getTipFromStack(stack);
            this.shaftComponent = ComponentArrowItem.getShaftFromStack(stack);
            this.fletchingComponent = ComponentArrowItem.getFletchingFromStack(stack);
            this.tipEffect = this.tipComponent.createEffect();
            this.shaftEffect = this.shaftComponent.createEffect();
            this.fletchingEffect = this.fletchingComponent.createEffect();
        }
    }

    @Override
    //? if >=1.21 {
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIP_COMPONENT, ArrowComponent.FLINT_TIP.getMaterialName());
        builder.define(SHAFT_COMPONENT, ArrowComponent.STICK_SHAFT.getMaterialName());
        builder.define(FLETCHING_COMPONENT, ArrowComponent.FEATHER_FLETCHING.getMaterialName());
    }
    //? } else {
    /*protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TIP_COMPONENT, "flint");
        entityData.define(SHAFT_COMPONENT, "stick");
        entityData.define(FLETCHING_COMPONENT, "feather");
    }
    *///? }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);

        // Update client-side components when data syncs
        if (key.equals(TIP_COMPONENT) || key.equals(SHAFT_COMPONENT) || key.equals(FLETCHING_COMPONENT)) {
            String tipName = this.entityData.get(TIP_COMPONENT);
            String shaftName = this.entityData.get(SHAFT_COMPONENT);
            String fletchingName = this.entityData.get(FLETCHING_COMPONENT);

            this.tipComponent = ArrowComponent.getByMaterialAndType(tipName, ArrowComponent.ComponentType.TIP);
            this.shaftComponent = ArrowComponent.getByMaterialAndType(shaftName, ArrowComponent.ComponentType.SHAFT);
            this.fletchingComponent = ArrowComponent.getByMaterialAndType(fletchingName, ArrowComponent.ComponentType.FLETCHING);

            // Keep the client-side effect instances aligned with synced components.
            // Gravity, particles, and other per-tick behavior read from these effects.
            this.tipEffect = this.tipComponent.createEffect();
            this.shaftEffect = this.shaftComponent.createEffect();
            this.fletchingEffect = this.fletchingComponent.createEffect();
        }
    }

    private void applyComponentEffects() {
        // Apply damage and speed modifiers from all components
        float totalDamageModifier = tipComponent.getDamageModifier() * shaftComponent.getDamageModifier() * fletchingComponent.getDamageModifier();

        // Modify base damage (default is 2.0)
        this.setBaseDamage(2.0 * totalDamageModifier);

        // Apply initial modifiers from all effects (these handle speed and other properties)
        this.tipEffect.applyInitialModifiers(this);
        this.shaftEffect.applyInitialModifiers(this);
        this.fletchingEffect.applyInitialModifiers(this);
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        ensureComponentStateLoaded();
        super.shoot(x, y, z, velocity, inaccuracy);

        // Apply speed modifiers from all effects
        double totalSpeedModifier = tipEffect.getSpeedModifier(this) *
                                   shaftEffect.getSpeedModifier(this) *
                                   fletchingEffect.getSpeedModifier(this);
        this.setDeltaMovement(this.getDeltaMovement().scale(totalSpeedModifier));
    }

    @Override
    public void tick() {
        // Skip all custom logic when arrow is in ground to not interfere with settling
        if (this.isArrowInGround()) {
            super.tick();
            if (this.isArrowInGround()) net.vg.sagittary.feel.EchoListener.tick(this);
            return;
        }

        ensureComponentStateLoaded();
        if (this.tickCount == 0 && !this.level().isClientSide()) applyCrossbowShaft();
        super.tick();

        // Only run effects when arrow is still in flight
        if (!this.isArrowInGround()) {
            //? if <1.21 {
            /*// 1.20.1 hard-codes gravity in AbstractArrow.tick; correct that
            // single acceleration after vanilla movement, without changing drag.
            if (!isNoGravity()) {
                double multiplier = tipEffect.getGravityModifier(this) * shaftEffect.getGravityModifier(this) * fletchingEffect.getGravityModifier(this);
                setDeltaMovement(getDeltaMovement().add(0, 0.05 * (1 - multiplier), 0));
            }
            *///? }
            this.tipEffect.onTick(this);
            this.shaftEffect.onTick(this);
            this.fletchingEffect.onTick(this);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        ensureComponentStateLoaded();

        // Check if any effect wants arrow to continue after hit (pierce/bounce)
        boolean shouldContinue = this.tipEffect.shouldContinueAfterEntityHit(this) ||
                                 this.shaftEffect.shouldContinueAfterEntityHit(this) ||
                                 this.fletchingEffect.shouldContinueAfterEntityHit(this);

        if (shouldContinue) {
            // Apply damage manually without stopping the arrow
            if (entityHitResult.getEntity() instanceof net.minecraft.world.entity.LivingEntity target) {
                // Calculate damage: base 2.0 * component modifiers * velocity
                float totalDamageModifier = tipComponent.getDamageModifier() * shaftComponent.getDamageModifier() * fletchingComponent.getDamageModifier();
                float baseDamage = 2.0f * totalDamageModifier;
                // Apply velocity-based damage bonus like vanilla
                double velocity = this.getDeltaMovement().length();
                float damage = (float) Math.max(baseDamage, baseDamage * velocity);
                target.hurt(this.damageSources().arrow(this, this.getOwner()), damage);
            }
            // Don't call super - arrow continues flying
        } else {
            // Normal behavior - arrow stops after hitting
            super.onHitEntity(entityHitResult);
        }

        // Apply entity hit effects from all components (particles, bouncing, etc.)
        this.tipEffect.onEntityHit(entityHitResult, this);
        this.shaftEffect.onEntityHit(entityHitResult, this);
        this.fletchingEffect.onEntityHit(entityHitResult, this);

        if (archerEffect != 0 && !this.level().isClientSide()
                && entityHitResult.getEntity() instanceof net.minecraft.world.entity.LivingEntity living) {
            living.addEffect(archerEffect == 1
                    ? new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 600)
                    : new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100), this.getOwner());
        }
        net.vg.sagittary.feel.SagittaryFeel.impact(this, true);
    }

    public int echoListenTicks() { return echoListenTicks; }
    public void setEchoListenTicks(int ticks) { echoListenTicks = ticks; }
    public int echoCooldown() { return echoCooldown; }
    public void setEchoCooldown(int ticks) { echoCooldown = ticks; }
    /** The block this arrow last stuck into. */
    public net.minecraft.core.BlockPos stuckBlock() { return stuckBlock; }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        this.stuckBlock = blockHitResult.getBlockPos();
        this.echoListenTicks = 0;
        // Check if any effect wants to handle the hit and continue (e.g., slime bounce)
        // This must be checked BEFORE super.onHitBlock() which would settle the arrow
        boolean shouldContinue = this.tipEffect.handleBlockHitAndContinue(blockHitResult, this) ||
                                 this.shaftEffect.handleBlockHitAndContinue(blockHitResult, this) ||
                                 this.fletchingEffect.handleBlockHitAndContinue(blockHitResult, this);

        if (!shouldContinue) {
            // Normal settling - call super to let vanilla handle it
            super.onHitBlock(blockHitResult);
            // Target blocks read the tip; copper tips conduct through lightning rods.
            net.vg.sagittary.feel.SagittaryFeel.blockHit(this, blockHitResult);
            net.vg.sagittary.feel.SagittaryFeel.impact(this, false);
        }

        // Apply additional block hit effects (particles, sounds, etc.)
        this.tipEffect.onBlockHit(blockHitResult, this);
        this.shaftEffect.onBlockHit(blockHitResult, this);
        this.fletchingEffect.onBlockHit(blockHitResult, this);
    }

    @Override
    //? if >=1.21 {
    protected ItemStack getDefaultPickupItem() {
    //? } else {
    /*protected ItemStack getPickupItem() {
    *///? }
        // During initialization, effects might not be ready yet
        if (this.tipEffect != null && this.shaftEffect != null && this.fletchingEffect != null) {
            // Check if any effect prevents pickup
            if (this.tipEffect.shouldPreventPickup(this) ||
                this.shaftEffect.shouldPreventPickup(this) ||
                this.fletchingEffect.shouldPreventPickup(this)) {
                return ItemStack.EMPTY;
            }
        }

        // If we have the original ItemStack, return it to preserve NBT
        if (originalPickupStack != null && !originalPickupStack.isEmpty() && originalPickupStack.getItem() instanceof ComponentArrowItem) {
            return originalPickupStack.copy();
        }

        // Fallback: Return component arrow with the same components
        // Handle case where components might not be initialized yet
        ArrowComponent tip = tipComponent != null ? tipComponent : ArrowComponent.FLINT_TIP;
        ArrowComponent shaft = shaftComponent != null ? shaftComponent : ArrowComponent.STICK_SHAFT;
        ArrowComponent fletching = fletchingComponent != null ? fletchingComponent : ArrowComponent.FEATHER_FLETCHING;

        return ComponentArrowItem.createComponentArrow(tip, shaft, fletching);
    }

    @Override
    //? if >=26.1 {
    protected void addAdditionalSaveData(ValueOutput compound) {
    //? } else {
    /*public void addAdditionalSaveData(CompoundTag compound) {
    *///? }
        super.addAdditionalSaveData(compound);
        compound.putString("TipComponent", this.tipComponent.getMaterialName());
        compound.putString("ShaftComponent", this.shaftComponent.getMaterialName());
        compound.putString("FletchingComponent", this.fletchingComponent.getMaterialName());
        compound.putInt("BounceCount", this.bounceCount);
        compound.putInt("PierceCount", this.pierceCount);
        //? if <1.21 {
        /*if (!originalPickupStack.isEmpty()) compound.put("sagittary:pickup", originalPickupStack.save(new CompoundTag()));
        *///? }
    }

    @Override
    //? if >=26.1 {
    protected void readAdditionalSaveData(ValueInput compound) {
    //? } else {
    /*public void readAdditionalSaveData(CompoundTag compound) {
    *///? }
        super.readAdditionalSaveData(compound);
        //? if <1.21 {
        /*if (compound.contains("sagittary:pickup", net.minecraft.nbt.Tag.TAG_COMPOUND))
            originalPickupStack = ItemStack.of(compound.getCompound("sagittary:pickup"));
        *///? }

        readString(compound, "TipComponent").ifPresent(tipName -> {
            this.tipComponent = ArrowComponent.getByMaterialAndType(tipName, ArrowComponent.ComponentType.TIP);
            this.entityData.set(TIP_COMPONENT, tipName);
        });

        readString(compound, "ShaftComponent").ifPresent(shaftName -> {
            this.shaftComponent = ArrowComponent.getByMaterialAndType(shaftName, ArrowComponent.ComponentType.SHAFT);
            this.entityData.set(SHAFT_COMPONENT, shaftName);
        });

        readString(compound, "FletchingComponent").ifPresent(fletchingName -> {
            this.fletchingComponent = ArrowComponent.getByMaterialAndType(fletchingName, ArrowComponent.ComponentType.FLETCHING);
            this.entityData.set(FLETCHING_COMPONENT, fletchingName);
        });

        // Load effect counters
        readInt(compound, "BounceCount").ifPresent(count -> this.bounceCount = count);
        readInt(compound, "PierceCount").ifPresent(count -> this.pierceCount = count);

        // Recreate effect instances after loading
        this.tipEffect = this.tipComponent.createEffect();
        this.shaftEffect = this.shaftComponent.createEffect();
        this.fletchingEffect = this.fletchingComponent.createEffect();

        // Reapply effects after loading
        applyComponentEffects();
    }

    //? if >=26.1 {
    private static java.util.Optional<String> readString(ValueInput input, String key) {
        return input.getString(key);
    }
    private static java.util.Optional<Integer> readInt(ValueInput input, String key) {
        return input.getInt(key);
    }
    //? } else {
    /*private static java.util.Optional<String> readString(CompoundTag input, String key) {
        return input.contains(key) ? java.util.Optional.of(input.getString(key)) : java.util.Optional.empty();
    }
    private static java.util.Optional<Integer> readInt(CompoundTag input, String key) {
        return input.contains(key) ? java.util.Optional.of(input.getInt(key)) : java.util.Optional.empty();
    }
    *///? }

    /** Whether a crossbow (vanilla or Sagittary's) fired this arrow. */
    public boolean firedFromCrossbow() {
        //? if >=1.21 {
        ItemStack weapon = this.getWeaponItem();
        return weapon != null && weapon.getItem() instanceof net.minecraft.world.item.CrossbowItem;
        //? } else {
        /*return this.shotFromCrossbow();
        *///? }
    }

    /**
     * Shafts on crossbows: bone adds one level of Piercing, blaze rod arrows leave the crossbow burning
     * (crossbows cannot take Flame). Bamboo's faster reload lives in RepeaterCrossbowItem.
     */
    private void applyCrossbowShaft() {
        if (!firedFromCrossbow() || !net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.CROSSBOW_SHAFTS)) return;
        if (shaftComponent == ArrowComponent.BONE_SHAFT) {
            ((net.vg.sagittary.mixin.AbstractArrowAccessor) this).sagittary$setPierceLevel((byte) (this.getPierceLevel() + 1));
        } else if (shaftComponent == ArrowComponent.BLAZE_ROD_SHAFT) {
            this.setRemainingFireTicks(2000);
        }
    }

    // Getters for components (useful for rendering or other systems)
    public ArrowComponent getTipComponent() { return tipComponent; }
    public ArrowComponent getShaftComponent() { return shaftComponent; }
    public ArrowComponent getFletchingComponent() { return fletchingComponent; }

    // Bounce/pierce count management for effects
    public int getBounceCount() { return bounceCount; }
    public void incrementBounceCount() { bounceCount++; }
    public boolean canBounce() { return bounceCount < net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.MAX_BOUNCES); }

    public int getPierceCount() { return pierceCount; }
    public void incrementPierceCount() { pierceCount++; }
    public boolean canPierce() { return pierceCount < net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.MAX_PIERCES); }

    // Public accessor for protected isInGround() method (for effects to use)
    public boolean isArrowInGround() {
        //? if >=26.1 {
        return this.isInGround();
        //? } else {
        /*return this.inGround;
        *///? }
    }

    // Public wrapper for SlimeTipEffect bouncing
    public void setArrowInGround(boolean inGround) {
        //? if >=26.1 {
        this.setInGround(inGround);
        //? } else {
        /*this.inGround = inGround;
        *///? }
    }

    //? if >=1.21 {
    @Override
    protected double getDefaultGravity() {
        // Skip gravity modifiers when in ground - use vanilla gravity for proper settling
        if (this.isArrowInGround()) {
            return super.getDefaultGravity();
        }

        ensureComponentStateLoaded();
        double baseGravity = super.getDefaultGravity();
        double totalGravityModifier = tipEffect.getGravityModifier(this) *
                                     shaftEffect.getGravityModifier(this) *
                                     fletchingEffect.getGravityModifier(this);
        return baseGravity * totalGravityModifier;
    }
    //? }
}
