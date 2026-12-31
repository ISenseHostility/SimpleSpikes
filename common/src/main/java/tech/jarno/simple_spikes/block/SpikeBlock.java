package tech.jarno.simple_spikes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * The one block class behind every spike. What it does comes from its {@link SpikeType} and {@link SpikeMaterial}.
 *
 * <p>A spike points away from the block it was placed against: up on a floor, down from a ceiling, or sideways from a
 * wall. Spikes pointing up hurt whatever stands on them, and add to the fall damage of whatever lands on them. The
 * others hurt whatever touches their points.
 */
public class SpikeBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    // Measured in pixels out from the side a spike is attached to. Entities rest against the base plate, sunk into
    // the points.
    private static final double PLATE_HEIGHT = 5.0D;
    // The outline covers the whole model, so the tips of the points can be targeted.
    private static final double POINT_HEIGHT = 9.0D;

    private static final Map<Direction, VoxelShape> COLLISION_SHAPES = shapes(0.0D, PLATE_HEIGHT);
    private static final Map<Direction, VoxelShape> OUTLINE_SHAPES = shapes(0.0D, POINT_HEIGHT);
    // Where the points are. Whatever reaches into this gets hurt.
    private static final Map<Direction, AABB> POINTS = boxes(PLATE_HEIGHT, POINT_HEIGHT);

    private final SpikeType type;

    public SpikeBlock(SpikeType type, Properties properties) {
        super(properties);
        this.type = type;
        // Spikes placed before they could face another way, or be waterlogged, load as dry spikes pointing up.
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false));
    }

    public SpikeType getType() {
        return type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        // Like a lightning rod: the spike points away from the face it was placed against. Only still water
        // waterlogs it: placed in a stream, it would turn into a water source.
        boolean inWater = context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER);
        return defaultBlockState().setValue(FACING, context.getClickedFace()).setValue(WATERLOGGED, inWater);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        // Only spikes pointing up are stood on point first. Standing on the back or the edge of the others is safe.
        if (state.getValue(FACING) == Direction.UP) {
            hurt(level, pos, state, entity);
        }
        if (type.getMaterial().isBouncy()) {
            slowDown(entity);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        // Spikes on walls and ceilings hurt whatever touches their points. Spikes pointing up hurt in stepOn, as
        // they always have, so standing beside one is still safe.
        Direction facing = state.getValue(FACING);
        if (facing != Direction.UP && entity.getBoundingBox().intersects(POINTS.get(facing).move(pos))) {
            hurt(level, pos, state, entity);
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        // Like a slime block: bouncy spikes take away fall damage.
        if (type.getMaterial().isBouncy() && !entity.isSuppressingBounce()) {
            entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
        } else if (isSpikePit(state, entity)) {
            // Like pointed dripstone, landing on the points makes the fall hurt more.
            entity.causeFallDamage(fallDistance, getFallDamageMultiplier(), damageSource(level, ModDamageTypes.SPIKE_FALL));
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
        // Like a slime block: bouncy spikes send whatever lands on them back up.
        if (type.getMaterial().isBouncy() && !entity.isSuppressingBounce()) {
            bounceUp(entity);
        } else {
            super.updateEntityMovementAfterFallOn(level, entity);
        }
    }

    private static void bounceUp(Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0.0) {
            double restitution = entity instanceof LivingEntity ? 1.0 : 0.8;
            entity.setDeltaMovement(movement.x, -movement.y * restitution, movement.z);
        }
    }

    // Whether landing on this spike adds to the fall damage. Gold and diamond spikes never kill, so they add nothing.
    // Neither do spikes the config sets to no damage.
    private boolean isSpikePit(BlockState state, Entity entity) {
        return state.getValue(FACING) == Direction.UP
                && !type.getMaterial().neverKills()
                && getDamage(state) > 0
                && entity instanceof LivingEntity victim
                && SpikeTargets.shouldHurt(victim);
    }

    /** How many times the normal fall damage a fall onto spikes deals. Never less than 1. */
    public static float getFallDamageMultiplier() {
        return Math.max(1.0F, SimpleSpikesConfig.get().damage.fallDamageMultiplier);
    }

    // Like a slime block, walking over bouncy spikes slows you down unless you sneak.
    private static void slowDown(Entity entity) {
        double absDeltaY = Math.abs(entity.getDeltaMovement().y);
        if (absDeltaY < 0.1 && !entity.isSteppingCarefully()) {
            double scale = 0.4 + absDeltaY * 0.2;
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(scale, 1.0, scale));
        }
    }

    /** Damage per hit from this spike, in half hearts. Waterlogged prismarine spikes hit twice as hard. */
    public float getDamage(BlockState state) {
        float damage = type.getDamage();
        if (type.getMaterial().isStrongerWaterlogged() && state.getValue(WATERLOGGED)) {
            damage *= 2.0F;
        }
        return damage;
    }

    private void hurt(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide() || !(entity instanceof LivingEntity victim) || !SpikeTargets.shouldHurt(victim)) {
            return;
        }

        SpikeMaterial material = type.getMaterial();
        float damage = getDamage(state);
        if (damage <= 0) {
            // A hit for nothing still flashes the mob red and plays the hurt sound.
            return;
        }
        if (material.neverKills()) {
            // Stop at half a heart. Armor shrinks the last hits, so stop once the mob is within 0.1 of it:
            // a hit that does next to nothing still flashes the mob red and plays the hurt sound.
            float headroom = victim.getHealth() - 1;
            if (headroom < 0.1F) {
                return;
            }
            damage = Math.min(damage, headroom);
        }

        boolean hurt = victim.hurtServer((ServerLevel) level, damageSource(level, material.getDamageType()), damage);
        SoundEvent hitSound = material.getHitSound();
        if (hurt && hitSound != null) {
            // The same chime an amethyst block makes when a projectile hits it.
            level.playSound(null, pos, hitSound, SoundSource.BLOCKS, 1.0F, 0.5F + level.getRandom().nextFloat() * 1.2F);
        }
    }

    /**
     * Uses an item on a copper spike, as on a copper block: honeycomb waxes it, and an axe takes the wax off or scrapes
     * off an age. Vanilla only does this for its own blocks, so {@code ItemStackMixin} asks here first. That goes for
     * sneaking players too, who never get to use the block itself.
     *
     * @return empty if the item does nothing special to this spike
     */
    public static Optional<InteractionResult> useItem(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || !(state.getBlock() instanceof SpikeBlock spike)) {
            return Optional.empty();
        }

        boolean waxes = stack.is(Items.HONEYCOMB) && spike.type.getWaxed().isPresent();
        Optional<SpikeType> unwaxed = spike.type.getUnwaxed();
        Optional<SpikeType> scraped = spike.type.getPreviousAge();
        boolean scrapes = stack.is(ItemTags.AXES) && (unwaxed.isPresent() || scraped.isPresent());
        if (!waxes && !scrapes) {
            return Optional.empty();
        }
        // In adventure mode, only items that may be used on this block work.
        if (!player.getAbilities().mayBuild && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(level, pos, false))) {
            return Optional.of(InteractionResult.PASS);
        }

        if (waxes) {
            // This event makes the waxing sound too, so there is none to play here.
            changeInto(spike.type.getWaxed().get(), level, pos, state, player, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, null);
            stack.consume(1, player);
            return Optional.of(InteractionResult.SUCCESS);
        }
        // With a shield in the other hand, an axe only scrapes while sneaking, so you can raise the shield instead.
        if (context.getHand() == InteractionHand.MAIN_HAND && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive()) {
            return Optional.of(InteractionResult.PASS);
        }
        if (unwaxed.isPresent()) {
            changeInto(unwaxed.get(), level, pos, state, player, LevelEvent.PARTICLES_WAX_OFF, SoundEvents.AXE_WAX_OFF);
        } else {
            changeInto(scraped.get(), level, pos, state, player, LevelEvent.PARTICLES_SCRAPE, SoundEvents.AXE_SCRAPE);
        }
        stack.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
        return Optional.of(InteractionResult.SUCCESS);
    }

    /** The waxed twin of a copper spike that can still age, facing the same way. Empty for every other block. */
    public static Optional<BlockState> getWaxedState(BlockState state) {
        return state.getBlock() instanceof SpikeBlock spike
                ? spike.type.getWaxed().map(waxed -> ModBlocks.get(waxed).asBlock().withPropertiesOf(state))
                : Optional.empty();
    }

    /** What lightning turns this block into when it strikes it: a new copper spike if it is an unwaxed one, or else itself. */
    public static BlockState getStruckState(BlockState state) {
        return state.getBlock() instanceof SpikeBlock spike
                ? spike.type.getFirstAge().map(first -> ModBlocks.get(first).asBlock().withPropertiesOf(state)).orElse(state)
                : state;
    }

    /** What lightning turns this block into when it strikes nearby: an unwaxed copper spike loses one age, others stay. */
    public static BlockState getStruckNearbyState(BlockState state) {
        return state.getBlock() instanceof SpikeBlock spike
                ? spike.type.getPreviousAge().map(previous -> ModBlocks.get(previous).asBlock().withPropertiesOf(state)).orElse(state)
                : state;
    }

    // Swaps this spike for another, facing the same way, with the particles and sound vanilla copper makes.
    private static void changeInto(SpikeType into, Level level, BlockPos pos, BlockState state, Player player, int particles, @Nullable SoundEvent sound) {
        BlockState changed = ModBlocks.get(into).asBlock().withPropertiesOf(state);
        level.setBlock(pos, changed, Block.UPDATE_ALL_IMMEDIATE);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, changed));
        level.levelEvent(player, particles, pos, 0);
        if (sound != null) {
            level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private static DamageSource damageSource(Level level, ResourceKey<DamageType> key) {
        Holder<DamageType> damageType = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key);
        return new DamageSource(damageType);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE_SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    private static Map<Direction, VoxelShape> shapes(double from, double to) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        boxes(from, to).forEach((facing, box) -> shapes.put(facing, Shapes.create(box)));
        return shapes;
    }

    // For each way a spike can face: the box from `from` to `to` pixels out from the side it is attached to, a pixel
    // in from each edge, as the model is.
    private static Map<Direction, AABB> boxes(double from, double to) {
        double edge = 1.0D / 16.0D;
        double near = from / 16.0D;
        double far = to / 16.0D;
        Map<Direction, AABB> boxes = new EnumMap<>(Direction.class);
        boxes.put(Direction.UP, new AABB(edge, near, edge, 1 - edge, far, 1 - edge));
        boxes.put(Direction.DOWN, new AABB(edge, 1 - far, edge, 1 - edge, 1 - near, 1 - edge));
        boxes.put(Direction.SOUTH, new AABB(edge, edge, near, 1 - edge, 1 - edge, far));
        boxes.put(Direction.NORTH, new AABB(edge, edge, 1 - far, 1 - edge, 1 - edge, 1 - near));
        boxes.put(Direction.EAST, new AABB(near, edge, edge, far, 1 - edge, 1 - edge));
        boxes.put(Direction.WEST, new AABB(1 - far, edge, edge, 1 - near, 1 - edge, 1 - edge));
        return boxes;
    }
}
