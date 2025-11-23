package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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

public class CloudBottleItem extends Item {
    private static final Map<BlockPos, Long> cloudBlocks = new HashMap<>();
    private static final long CLOUD_DURATION = 100; // 5 seconds
    private static final int MAX_USES = 5;
    private static final double MAX_DISTANCE = 20.0F;
    private static final double STEP_SIZE = 0.1; // Smaller steps for better accuracy

    public CloudBottleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;

        // Get current durability
        int damage = stack.getOrDefault(DataComponentTypes.DAMAGE, 0);
        int usesLeft = MAX_USES - damage;

        // Precise raycast using player's exact look direction
        Vec3d eyePos = user.getEyePos();
        Vec3d lookVec = user.getRotationVec(1.0F); // Gets exact look direction including pitch and yaw

        BlockPos targetPos = null;
        boolean hitExistingCloud = false;

        // Raycast with small steps for precise placement
        for (double distance = 1.0; distance <= MAX_DISTANCE; distance += STEP_SIZE) {
            Vec3d currentPos = eyePos.add(lookVec.multiply(distance));
            BlockPos checkPos = BlockPos.ofFloored(currentPos);

            // Check if we hit an existing cloud
            if (world.getBlockState(checkPos).isOf(Blocks.WHITE_WOOL) && cloudBlocks.containsKey(checkPos)) {
                targetPos = checkPos;
                hitExistingCloud = true;
                break;
            }

            // Check if we hit a solid block
            if (!world.getBlockState(checkPos).isAir() && !world.getBlockState(checkPos).isOf(Blocks.WHITE_WOOL)) {
                // Place cloud just before the solid block
                Vec3d prevPos = eyePos.add(lookVec.multiply(distance - STEP_SIZE));
                BlockPos placePos = BlockPos.ofFloored(prevPos);

                if (world.getBlockState(placePos).isAir()) {
                    targetPos = placePos;
                }
                break;
            }

            // If we're in open air and far enough, place there
            if (distance >= 5.0 && world.getBlockState(checkPos).isAir()) {
                targetPos = checkPos;
                break;
            }
        }

        // Handle picking up existing cloud
        if (hitExistingCloud && targetPos != null) {
            if (damage > 0) {
                // Remove the cloud
                serverWorld.setBlockState(targetPos, Blocks.AIR.getDefaultState(), 3);
                cloudBlocks.remove(targetPos);

                // Restore 1 durability
                stack.setDamage(damage - 1);

                // Particles
                serverWorld.spawnParticles(ParticleTypes.CLOUD,
                        targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                        15, 0.3, 0.3, 0.3, 0.02);

                serverWorld.playSound(null, targetPos, SoundEvents.BLOCK_WOOL_BREAK,
                        SoundCategory.BLOCKS, 1.0F, 1.2F);

                user.sendMessage(net.minecraft.text.Text.literal("§fCloud picked up! (" + (MAX_USES - damage + 1) + " uses left)"), true);
            } else {
                user.sendMessage(net.minecraft.text.Text.literal("§cBottle is already full!"), true);
            }

            user.getItemCooldownManager().set(this, 10);
            return TypedActionResult.success(stack);
        }

        // Place new cloud
        if (usesLeft <= 0) {
            user.sendMessage(net.minecraft.text.Text.literal("§cBottle is empty!"), true);
            return TypedActionResult.fail(stack);
        }

        if (targetPos != null && world.getBlockState(targetPos).isAir()) {
            // Place white wool as cloud
            serverWorld.setBlockState(targetPos, Blocks.WHITE_WOOL.getDefaultState(), 3);
            cloudBlocks.put(targetPos.toImmutable(), serverWorld.getTime());

            // Particles
            serverWorld.spawnParticles(ParticleTypes.CLOUD,
                    targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                    20, 0.3, 0.3, 0.3, 0.02);

            serverWorld.playSound(null, targetPos, SoundEvents.BLOCK_WOOL_PLACE,
                    SoundCategory.BLOCKS, 1.0F, 1.2F);

            // Damage the item (use one charge)
            stack.setDamage(damage + 1);

            // Check if all uses are consumed
            if (damage + 1 >= MAX_USES) {
                user.sendMessage(net.minecraft.text.Text.literal("§fCloud placed! (Bottle empty)"), true);

                // Replace with glass bottle
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                    ItemStack glassBottle = new ItemStack(Items.GLASS_BOTTLE);
                    if (!user.getInventory().insertStack(glassBottle)) {
                        user.dropItem(glassBottle, false);
                    }
                }
            } else {
                user.sendMessage(net.minecraft.text.Text.literal("§fCloud placed! (" + (MAX_USES - damage - 1) + " uses left)"), true);
            }
        } else {
            user.sendMessage(net.minecraft.text.Text.literal("§cNo valid placement location!"), true);
        }

        // Remove expired clouds
        removeExpiredClouds(serverWorld);

        user.getItemCooldownManager().set(this, 20); // 1 second cooldown
        return TypedActionResult.success(stack);
    }

    private void removeExpiredClouds(ServerWorld world) {
        long currentTime = world.getTime();
        cloudBlocks.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            long placedTime = entry.getValue();

            if (currentTime - placedTime > CLOUD_DURATION) {
                if (world.getBlockState(pos).isOf(Blocks.WHITE_WOOL)) {
                    world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);

                    // Disappear particles
                    world.spawnParticles(ParticleTypes.CLOUD,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            15, 0.3, 0.3, 0.3, 0.02);
                }
                return true;
            }
            return false;
        });
    }
}