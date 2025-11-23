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
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.*;

public class InfernoLanternItem extends Item {
    private static final Map<BlockPos, Long> fireBlocks = new HashMap<>();
    private static final double RADIUS = 4.0;
    private static final long FIRE_DURATION = 200; // 10 seconds

    public InfernoLanternItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;
        BlockPos centerPos = user.getBlockPos();

        // Create ring of fire around player
        for (int angle = 0; angle < 360; angle += 15) {
            double radians = Math.toRadians(angle);
            double x = Math.cos(radians) * RADIUS;
            double z = Math.sin(radians) * RADIUS;

            BlockPos firePos = centerPos.add((int)x, 0, (int)z);

            // Place fire if ground is solid
            if (world.getBlockState(firePos.down()).isSolidBlock(world, firePos.down())
                    && world.getBlockState(firePos).isAir()) {
                serverWorld.setBlockState(firePos, Blocks.FIRE.getDefaultState(), 3);
                fireBlocks.put(firePos.toImmutable(), serverWorld.getTime());
            }
        }

        // Damage nearby hostile entities
        Box box = new Box(centerPos).expand(RADIUS);
        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, box,
                entity -> entity != user && entity.squaredDistanceTo(user) <= RADIUS * RADIUS);

        for (LivingEntity entity : entities) {
            entity.setOnFireFor(5);
            entity.damage(serverWorld.getDamageSources().onFire(), 4.0F);
        }

        // Visual effects
        serverWorld.spawnParticles(ParticleTypes.FLAME,
                centerPos.getX() + 0.5, centerPos.getY() + 0.5, centerPos.getZ() + 0.5,
                50, RADIUS * 0.5, 1, RADIUS * 0.5, 0.05);

        serverWorld.spawnParticles(ParticleTypes.LAVA,
                centerPos.getX() + 0.5, centerPos.getY() + 0.5, centerPos.getZ() + 0.5,
                20, RADIUS * 0.3, 0.5, RADIUS * 0.3, 0.1);

        serverWorld.playSound(null, centerPos, SoundEvents.ITEM_FIRECHARGE_USE,
                SoundCategory.PLAYERS, 1.0F, 0.8F);

        user.sendMessage(net.minecraft.text.Text.literal("§cInferno Lantern activated!"), true);

        // Remove expired fire
        removeExpiredFire(serverWorld);

        user.getItemCooldownManager().set(this, 200); // 10 second cooldown
        stack.damage(1, user, LivingEntity.getSlotForHand(hand));

        return TypedActionResult.success(stack);
    }

    private void removeExpiredFire(ServerWorld world) {
        long currentTime = world.getTime();
        fireBlocks.entrySet().removeIf(entry -> {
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