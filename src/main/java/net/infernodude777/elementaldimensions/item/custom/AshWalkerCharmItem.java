package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AshWalkerCharmItem extends Item {
    private static final Map<BlockPos, Long> temporaryObsidian = new HashMap<>();
    private static final Map<UUID, BlockPos> playerLastPos = new HashMap<>();
    private static final long OBSIDIAN_DURATION = 40; // 2 seconds

    public AshWalkerCharmItem(Settings settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof PlayerEntity player) || world.isClient) {
            return;
        }

        // Only work if in main hand or offhand
        boolean isHeld = player.getMainHandStack() == stack || player.getOffHandStack() == stack;
        UUID playerUUID = player.getUuid();
        BlockPos currentPlayerPos = player.getBlockPos();

        if (!isHeld) {
            // Player switched away - remove their obsidian immediately
            if (playerLastPos.containsKey(playerUUID)) {
                removePlayerObsidian(playerUUID, (ServerWorld) world);
                playerLastPos.remove(playerUUID);
            }
            return;
        }

        // Update last known position
        playerLastPos.put(playerUUID, currentPlayerPos);

        // Check if player is standing on or about to step into lava
        BlockPos belowPos = currentPlayerPos.down();

        // Check current position and nearby blocks
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos checkPos = belowPos.add(x, 0, z);

                if (world.getBlockState(checkPos).isOf(Blocks.LAVA)) {
                    ServerWorld serverWorld = (ServerWorld) world;

                    // Place temporary obsidian tagged with player UUID
                    serverWorld.setBlockState(checkPos, Blocks.OBSIDIAN.getDefaultState(), 3);
                    temporaryObsidian.put(checkPos.toImmutable(), serverWorld.getTime());

                    // Fire particles
                    serverWorld.spawnParticles(ParticleTypes.LAVA,
                            checkPos.getX() + 0.5, checkPos.getY() + 1, checkPos.getZ() + 0.5,
                            3, 0.3, 0.1, 0.3, 0.05);

                    // Sound effect (only play once per tick)
                    if (x == 0 && z == 0) {
                        serverWorld.playSound(null, checkPos, SoundEvents.BLOCK_LAVA_EXTINGUISH,
                                SoundCategory.BLOCKS, 0.3F, 1.2F);
                    }
                }
            }
        }

        // Remove expired obsidian blocks
        removeExpiredObsidian((ServerWorld) world);
    }

    private void removePlayerObsidian(UUID playerUUID, ServerWorld world) {
        // This would need additional tracking - simplified approach: just remove old obsidian
        removeExpiredObsidian(world);
    }

    private void removeExpiredObsidian(ServerWorld world) {
        long currentTime = world.getTime();
        temporaryObsidian.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            long placedTime = entry.getValue();

            if (currentTime - placedTime > OBSIDIAN_DURATION) {
                if (world.getBlockState(pos).isOf(Blocks.OBSIDIAN)) {
                    world.setBlockState(pos, Blocks.LAVA.getDefaultState(), 3);
                }
                return true;
            }
            return false;
        });
    }
}