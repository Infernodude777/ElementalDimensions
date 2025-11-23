package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import net.minecraft.world.World;

import java.util.*;

public class TideTurnerItem extends Item {
    private static final Map<UUID, List<BlockPos>> storedWater = new HashMap<>();
    private static final int RADIUS = 5;

    public TideTurnerItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;
        UUID playerUUID = user.getUuid();

        if (!storedWater.containsKey(playerUUID) || storedWater.get(playerUUID).isEmpty()) {
            // Drain water
            List<BlockPos> waterPositions = new ArrayList<>();
            BlockPos center = user.getBlockPos();

            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int y = -RADIUS; y <= RADIUS; y++) {
                    for (int z = -RADIUS; z <= RADIUS; z++) {
                        double distance = Math.sqrt(x * x + y * y + z * z);
                        if (distance <= RADIUS) {
                            BlockPos pos = center.add(x, y, z);
                            BlockState state = world.getBlockState(pos);

                            if (state.isOf(Blocks.WATER)) {
                                waterPositions.add(pos.toImmutable());
                                serverWorld.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                            }
                        }
                    }
                }
            }

            if (!waterPositions.isEmpty()) {
                storedWater.put(playerUUID, waterPositions);

                // Effects
                serverWorld.spawnParticles(ParticleTypes.SPLASH,
                        center.getX(), center.getY() + 1, center.getZ(),
                        50, RADIUS * 0.5, RADIUS * 0.5, RADIUS * 0.5, 0.1);

                serverWorld.playSound(null, center, SoundEvents.ITEM_BUCKET_FILL,
                        SoundCategory.PLAYERS, 1.0F, 1.0F);

                user.sendMessage(net.minecraft.text.Text.literal("§bWater stored! (" + waterPositions.size() + " blocks)"), true);
            }
        } else {
            // Place water back
            List<BlockPos> positions = storedWater.get(playerUUID);

            for (BlockPos pos : positions) {
                if (world.getBlockState(pos).isAir() || world.getBlockState(pos).isReplaceable()) {
                    serverWorld.setBlockState(pos, Blocks.WATER.getDefaultState(), 3);
                }
            }

            BlockPos center = user.getBlockPos();
            serverWorld.spawnParticles(ParticleTypes.BUBBLE,
                    center.getX(), center.getY() + 1, center.getZ(),
                    50, RADIUS * 0.5, RADIUS * 0.5, RADIUS * 0.5, 0.1);

            serverWorld.playSound(null, center, SoundEvents.ITEM_BUCKET_EMPTY,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);

            storedWater.remove(playerUUID);
            user.sendMessage(net.minecraft.text.Text.literal("§bWater released!"), true);
        }

        user.getItemCooldownManager().set(this, 40); // 2 second cooldown
        return TypedActionResult.success(stack);
    }
}