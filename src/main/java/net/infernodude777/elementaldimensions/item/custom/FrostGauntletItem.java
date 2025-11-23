package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.BlockState;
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

public class FrostGauntletItem extends Item {
    private static final double MAX_DISTANCE = 10.0;
    private static final int FREEZE_RADIUS = 2;

    public FrostGauntletItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;

        // Raycast to find target
        Vec3d eyePos = user.getEyePos();
        Vec3d lookVec = user.getRotationVec(1.0F);

        BlockPos targetPos = null;
        for (double d = 0; d <= MAX_DISTANCE; d += 0.5) {
            Vec3d checkVec = eyePos.add(lookVec.multiply(d));
            BlockPos checkPos = BlockPos.ofFloored(checkVec);
            BlockState state = world.getBlockState(checkPos);

            if (state.isOf(Blocks.WATER)) {
                targetPos = checkPos;
                break;
            } else if (state.isOf(Blocks.FIRE)) {
                // Put out fire
                serverWorld.setBlockState(checkPos, Blocks.AIR.getDefaultState(), 3);
                serverWorld.spawnParticles(ParticleTypes.CLOUD,
                        checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5,
                        10, 0.3, 0.3, 0.3, 0.02);
                serverWorld.playSound(null, checkPos, SoundEvents.BLOCK_FIRE_EXTINGUISH,
                        SoundCategory.PLAYERS, 1.0F, 1.0F);
            } else if (!state.isAir()) {
                break;
            }
        }

        // Freeze water in radius
        if (targetPos != null) {
            int frozenCount = 0;
            for (int x = -FREEZE_RADIUS; x <= FREEZE_RADIUS; x++) {
                for (int y = -FREEZE_RADIUS; y <= FREEZE_RADIUS; y++) {
                    for (int z = -FREEZE_RADIUS; z <= FREEZE_RADIUS; z++) {
                        BlockPos freezePos = targetPos.add(x, y, z);
                        if (world.getBlockState(freezePos).isOf(Blocks.WATER)) {
                            serverWorld.setBlockState(freezePos, Blocks.ICE.getDefaultState(), 3);
                            frozenCount++;
                        }
                    }
                }
            }

            if (frozenCount > 0) {
                serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE,
                        targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                        30, FREEZE_RADIUS * 0.5, FREEZE_RADIUS * 0.5, FREEZE_RADIUS * 0.5, 0.1);

                serverWorld.playSound(null, targetPos, SoundEvents.BLOCK_GLASS_BREAK,
                        SoundCategory.PLAYERS, 1.0F, 1.5F);

                user.sendMessage(net.minecraft.text.Text.literal("§bFroze " + frozenCount + " water blocks!"), true);
            }
        }

        user.getItemCooldownManager().set(this, 40); // 2 second cooldown
        stack.damage(1, user, LivingEntity.getSlotForHand(hand));

        return TypedActionResult.success(stack);
    }
}