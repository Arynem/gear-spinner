package com.gearspinner;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The spinner while you ride it. Like a horse or boat, the rider's own game moves it
 * and the server follows along.
 */
public class SpinnerEntity extends Entity {
    private static final double GROUND_SPEED = 0.65;
    private static final double RAIL_SPEED = 0.8;
    private static final double GRAVITY = 0.07;
    private static final double JUMP = 0.55;
    /** How far above the spinner's base the rail runs through it. */
    private static final double RAIL_OFFSET = 0.3;

    /** Set each tick from the rider's jump key, on the rider's side only. */
    public boolean jumpHeld;
    private boolean jumpWasHeld;
    private boolean onRail;
    private BlockPos railPos = BlockPos.ZERO;
    private Direction heading = Direction.NORTH;
    /** Points still to pass through on the track. */
    private final Deque<Vec3> path = new ArrayDeque<>();
    private int latchCooldown;

    /** A rail under the spinner: its block, state and the height of the rail at that spot. */
    private record Spot(BlockPos pos, BlockState state, double height) {}

    public SpinnerEntity(EntityType<? extends SpinnerEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && !hasValidRider()) {
            playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0.7F, 1.5F);
            ejectPassengers();
            discard();
            return;
        }
        if (isLocalInstanceAuthoritative() && getControllingPassenger() instanceof Player rider) {
            drive(rider);
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
        if (level().isClientSide()) movingSounds(); // after moving, so this tick's travel is counted
    }

    private boolean hasValidRider() {
        return getFirstPassenger() instanceof Player player && player.isAlive()
                && (player.getInventory().contains(stack -> stack.is(GearSpinner.SPINNER.get())));
    }

    private void drive(Player rider) {
        boolean jumped = jumpHeld && !jumpWasHeld;
        jumpWasHeld = jumpHeld;
        if (latchCooldown > 0) latchCooldown--;
        setYRot(rider.getYRot());

        if (onRail && !level().getBlockState(railPos).is(GearSpinner.RAIL.get())) {
            onRail = false; // the rail under us was broken
        }
        if (onRail) {
            if (jumped) leaveWall();
            else ride();
            return;
        }
        if (latchCooldown == 0) {
            Spot spot = railAt(getX(), getZ(), getY() + RAIL_OFFSET);
            if (spot != null) {
                latch(spot, rider);
                return;
            }
        }

        float yaw = rider.getYRot() * ((float) Math.PI / 180F);
        Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3 left = new Vec3(forward.z, 0, -forward.x);
        Vec3 wanted = forward.scale(rider.zza).add(left.scale(rider.xxa));
        if (wanted.lengthSqr() > 1) wanted = wanted.normalize();
        wanted = wanted.scale(GROUND_SPEED);

        Vec3 now = getDeltaMovement();
        double grip = onGround() ? 0.2 : 0.06; // less steering in the air, so wall jumps carry
        if (onGround() && jumped) localSound(SoundEvents.PISTON_EXTEND, 0.35F, 1.8F);
        double vy = onGround() && jumped ? JUMP : now.y - GRAVITY;
        setDeltaMovement(now.x + (wanted.x - now.x) * grip, vy, now.z + (wanted.z - now.z) * grip);
        move(MoverType.SELF, getDeltaMovement());
    }

    private Spot railAt(double x, double z, double railY) {
        Spot best = null;
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos pos = BlockPos.containing(x, railY + dy, z);
            BlockState state = level().getBlockState(pos);
            if (!state.is(GearSpinner.RAIL.get())) continue;

            Direction right = RailBlock.along(state);
            double t = right.getAxis() == Direction.Axis.X ? x - pos.getX() : z - pos.getZ();
            if (right.getAxisDirection() == Direction.AxisDirection.NEGATIVE) t = 1 - t;
            double height = pos.getY() + 0.5 + switch (state.getValue(RailBlock.SLOPE)) {
                case FLAT -> 0;
                case UP_RIGHT -> t;
                case UP_LEFT -> 1 - t;
            };
            double gap = Math.abs(height - railY);
            if (gap < 0.65 && (best == null || gap < Math.abs(best.height - railY))) {
                best = new Spot(pos, state, height);
            }
        }
        return best;
    }

    private void latch(Spot spot, Player rider) {
        Direction right = RailBlock.along(spot.state);
        Vec3 axis = Vec3.atLowerCornerOf(right.getUnitVec3i());
        double speed = getDeltaMovement().dot(axis);
        if (Math.abs(speed) < 0.05) speed = rider.getLookAngle().dot(axis);

        railPos = spot.pos;
        heading = speed >= 0 ? right : right.getOpposite();
        onRail = true;
        path.clear();
        path.add(exit(railPos, spot.state, heading));
        // Snap sideways onto the rail's line, keeping how far along it we are.
        boolean alongX = right.getAxis() == Direction.Axis.X;
        setPos(alongX ? getX() : spot.pos.getX() + 0.5, spot.height - RAIL_OFFSET,
                alongX ? spot.pos.getZ() + 0.5 : getZ());
        localSound(SoundEvents.CHAIN.placeSound().orElseThrow().value(), 1, 1.4F);
    }

    /** The spinner's position on a rail, {@code offset} blocks from its middle towards {@code toward}. */
    private Vec3 point(BlockPos pos, BlockState state, Direction toward, double offset) {
        double slope = switch (state.getValue(RailBlock.SLOPE)) {
            case FLAT -> 0;
            case UP_RIGHT -> toward == RailBlock.along(state) ? offset : -offset;
            case UP_LEFT -> toward == RailBlock.along(state) ? -offset : offset;
        };
        double middle = state.getValue(RailBlock.SLOPE) == RailBlock.Slope.FLAT ? 0.5 : 1;
        return new Vec3(pos.getX() + 0.5 + toward.getStepX() * offset,
                pos.getY() + middle + slope - RAIL_OFFSET,
                pos.getZ() + 0.5 + toward.getStepZ() * offset);
    }

    /** Where to head on this rail: its far edge, or its middle if a wall is in the way. */
    private Vec3 exit(BlockPos pos, BlockState state, Direction toward) {
        boolean wall = state.getValue(RailBlock.SLOPE) == RailBlock.Slope.FLAT
                && RailBlock.isWall(level(), pos.relative(toward), toward.getOpposite());
        return point(pos, state, toward, wall ? 0 : 0.5);
    }

    private BlockState railFacing(BlockPos pos, Direction facing) {
        BlockState state = level().getBlockState(pos);
        return state.is(GearSpinner.RAIL.get()) && state.getValue(RailBlock.FACING) == facing ? state : null;
    }

    /** Picks the rail that joins the end we just reached and queues the way along it. */
    private boolean nextRail() {
        BlockState current = level().getBlockState(railPos);
        Direction facing = current.getValue(RailBlock.FACING);
        Vec3 end = exit(railPos, current, heading);
        BlockPos ahead = railPos.relative(heading);

        // Straight on, level or diagonal: the next rail must start at the height this one ends.
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos pos = ahead.above(dy);
            BlockState state = railFacing(pos, facing);
            if (state != null && Math.abs(point(pos, state, heading, -0.5).y - end.y) < 0.01) {
                return follow(pos, state, heading);
            }
        }
        if (RailBlock.isWall(level(), ahead, heading.getOpposite())) {
            // Inside corner, turning away from the wall ahead.
            BlockState state = railFacing(railPos.relative(facing), heading.getOpposite());
            return state != null && follow(railPos.relative(facing), state, facing);
        }
        // Inside corner, where the rail in the corner itself belongs to the next wall.
        BlockState corner = railFacing(ahead, heading.getOpposite());
        if (corner != null) {
            path.add(point(ahead, corner, facing, 0));
            return follow(ahead, corner, facing);
        }
        // Outside corner, wrapping round the block behind the rail.
        BlockPos around = ahead.relative(facing.getOpposite());
        BlockState state = railFacing(around, heading);
        if (state != null) {
            Direction turned = facing.getOpposite();
            path.add(new Vec3(ahead.getX() + 0.5, end.y, ahead.getZ() + 0.5));
            path.add(point(around, state, turned, -0.5));
            return follow(around, state, turned);
        }
        return false;
    }

    private boolean follow(BlockPos pos, BlockState state, Direction toward) {
        railPos = pos;
        heading = toward;
        path.add(exit(pos, state, toward));
        return true;
    }

    /** Carries the spinner along the queued points of the track. */
    private void ride() {
        Vec3 position = position();
        Vec3 travel = null;
        double left = RAIL_SPEED;
        for (int tries = 0; left > 1e-4 && tries < 6; tries++) {
            if (path.isEmpty() && !nextRail()) {
                if (RailBlock.isWall(level(), railPos.relative(heading), heading.getOpposite())) {
                    heading = heading.getOpposite(); // dead end against a wall: go back
                    localSound(SoundEvents.SHIELD_BLOCK.value(), 0.5F, 1.6F);
                    path.add(exit(railPos, level().getBlockState(railPos), heading));
                } else {
                    onRail = false; // ran off the end: keep flying the same way
                    latchCooldown = 5;
                }
                break;
            }
            Vec3 to = path.peek().subtract(position);
            double distance = to.length();
            if (distance < 1e-4) {
                path.poll();
                continue;
            }
            // Stop at turns, so a single movement never cuts through the corner of a block.
            if (travel != null && to.normalize().dot(travel) < 0.99) break;
            travel = to.normalize();
            double step = Math.min(left, distance);
            position = position.add(travel.scale(step));
            left -= step;
            if (step >= distance) path.poll();
        }

        Vec3 motion = position.subtract(position());
        if (!level().noCollision(this, getBoundingBox().move(motion))) {
            heading = heading.getOpposite(); // bounce off whatever is in the way
            localSound(SoundEvents.SHIELD_BLOCK.value(), 0.5F, 1.6F);
            path.clear();
            path.add(exit(railPos, level().getBlockState(railPos), heading));
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        setDeltaMovement(motion);
        setPos(position.x, position.y, position.z);
        resetFallDistance();
    }

    /** Jumping on a rail kicks the spinner away from the wall, to reach a rail opposite. */
    private void leaveWall() {
        Direction out = level().getBlockState(railPos).getValue(RailBlock.FACING);
        setDeltaMovement(
                out.getStepX() * 0.45 + heading.getStepX() * 0.25,
                JUMP,
                out.getStepZ() * 0.45 + heading.getStepZ() * 0.25);
        onRail = false;
        latchCooldown = 6;
        localSound(SoundEvents.ANVIL.placeSound().orElseThrow().value(), 0.25F, 1.9F);
        move(MoverType.SELF, getDeltaMovement());
    }

    /** A sound from the rider's own game, which moves the spinner and so knows what just happened. */
    private void localSound(SoundEvent sound, float volume, float pitch) {
        level().playLocalSound(getX(), getY(), getZ(), sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Clinking, worked out from how the spinner is moving so other players hear it too. */
    private void movingSounds() {
        double speed = Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo));
        boolean grinding = level().getBlockState(BlockPos.containing(getX(), getY() + RAIL_OFFSET, getZ()))
                .is(GearSpinner.RAIL.get());
        if (speed < 0.05 || !(grinding || onGround() || Math.abs(getY() - yo) < 0.01)) return;

        float pitch = 1.2F + (float) Math.min(speed, 0.5) * 1.2F;
        if (tickCount % 3 != 0) return;
        if (grinding) localSound(SoundEvents.CHAIN.hitSound().orElseThrow().value(), 0.8F, pitch);
        else localSound(SoundEvents.CHAIN.stepSound().orElseThrow().value(), 0.8F, pitch);
    }

    /** One block is climbed just by driving into it. */
    @Override
    public float maxUpStep() { return 1.0F; }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    @Override
    public boolean shouldRiderSit() { return false; }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}

    @Override
    public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }
}
