package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class FlameDasherItem extends Item {
    private static final Map<BlockPos, Long> fireTrail = new HashMap<>();
    private static final double DASH_POWER = 2.0;
    private static final long FIRE_DURATION = 60; // 3 seconds

    public FlameDasherItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;

        // Get dash direction
        Vec3d lookVec = user.getRotationVec(1.0F);
        Vec3d dashVelocity = new Vec3d(lookVec.x, 0, lookVec.z).normalize().multiply(DASH_POWER);

        // Apply dash velocity
        user.setVelocity(dashVelocity.x, 0.2, dashVelocity.z);
        user.velocityModified = true;

        // Create fire trail
        BlockPos startPos = user.getBlockPos();
        for (int i = 0; i < 5; i++) {
            BlockPos firePos = startPos.add(
                    (int)(-lookVec.x * i),
                    0,
                    (int)(-lookVec.z * i)
            );

            if (world.getBlockState(firePos.down()).isSolidBlock(world, firePos.down())
                    && world.getBlockState(firePos).isAir()) {
                serverWorld.setBlockState(firePos, Blocks.FIRE.getDefaultState(), 3);
                fireTrail.put(firePos.toImmutable(), serverWorld.getTime());
            }
        }

        // Visual effects
        serverWorld.spawnParticles(ParticleTypes.FLAME,
                user.getX(), user.getY() + 0.5, user.getZ(),
                30, 0.3, 0.5, 0.3, 0.1);

        serverWorld.spawnParticles(ParticleTypes.SMOKE,
                user.getX(), user.getY() + 0.5, user.getZ(),
                15, 0.2, 0.3, 0.2, 0.05);

        serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS,
                1.0F, 1.2F);

        user.sendMessage(net.minecraft.text.Text.literal("§cFlame Dash!"), true);

        // Remove expired fire
        removeExpiredFire(serverWorld);

        user.getItemCooldownManager().set(this, 60); // 3 second cooldown
        stack.damage(1, user, LivingEntity.getSlotForHand(hand));

        return TypedActionResult.success(stack);
    }

    private void removeExpiredFire(ServerWorld world) {
        long currentTime = world.getTime();
        fireTrail.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            long placedTime = entry.getValue();

            if (currentTime - placedTime > FIRE_DURATION) {
                if (world.getBlockState(pos).isOf(Blocks.FIRE)) {
                    world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                }
                return true;
            }
            return false;
        });
    }
}