package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.Block;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class TremorItem extends Item {
    private static final double RADIUS = 6.0;
    private static final float KNOCKBACK_STRENGTH = 1.2F;

    // Weak blocks that can be broken
    private static final Block[] BREAKABLE_BLOCKS = {
            Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.COARSE_DIRT, Blocks.PODZOL,
            Blocks.SAND, Blocks.RED_SAND, Blocks.GRAVEL,
            Blocks.CLAY, Blocks.MOSS_BLOCK, Blocks.MYCELIUM,
            Blocks.SNOW, Blocks.SNOW_BLOCK, Blocks.POWDER_SNOW,
            Blocks.SUSPICIOUS_SAND, Blocks.SUSPICIOUS_GRAVEL
    };

    public TremorItem(Settings settings) {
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

        // Break weak blocks in radius
        for (int x = -6; x <= 6; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -6; z <= 6; z++) {
                    double distance = Math.sqrt(x * x + y * y + z * z);
                    if (distance <= RADIUS) {
                        BlockPos checkPos = centerPos.add(x, y, z);
                        Block block = world.getBlockState(checkPos).getBlock();

                        // Check if block is breakable
                        for (Block breakable : BREAKABLE_BLOCKS) {
                            if (block == breakable) {
                                serverWorld.breakBlock(checkPos, true);
                                break;
                            }
                        }
                    }
                }
            }
        }

        // Find all nearby entities and damage them
        Box box = new Box(user.getBlockPos()).expand(RADIUS);
        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, box,
                entity -> entity != user && entity.squaredDistanceTo(user) <= RADIUS * RADIUS);

        for (LivingEntity entity : entities) {
            // Calculate knockback direction
            Vec3d direction = entity.getPos().subtract(user.getPos()).normalize();

            // Apply knockback
            entity.setVelocity(
                    direction.x * KNOCKBACK_STRENGTH,
                    0.4, // Upward component
                    direction.z * KNOCKBACK_STRENGTH
            );
            entity.velocityModified = true;

            // Damage (5 damage = 2.5 hearts)
            entity.damage(serverWorld.getDamageSources().playerAttack(user), 5.0F);
        }

        // Visual effects - shockwave
        for (int i = 0; i < 360; i += 10) {
            double angle = Math.toRadians(i);
            double x = user.getX() + Math.cos(angle) * RADIUS;
            double z = user.getZ() + Math.sin(angle) * RADIUS;

            serverWorld.spawnParticles(ParticleTypes.EXPLOSION,
                    x, user.getY(), z,
                    1, 0, 0, 0, 0);
        }

        // Ground particles
        serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE,
                user.getX(), user.getY(), user.getZ(),
                40, RADIUS * 0.5, 0.1, RADIUS * 0.5, 0.05);

        // Sound effects
        serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS,
                1.0F, 0.8F);

        serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.BLOCK_STONE_BREAK, SoundCategory.PLAYERS,
                1.5F, 0.5F);

        user.sendMessage(net.minecraft.text.Text.literal("§6Tremor activated!"), true);

        user.getItemCooldownManager().set(this, 100); // 5 second cooldown
        stack.damage(1, user, LivingEntity.getSlotForHand(hand));

        return TypedActionResult.success(stack);
    }
}