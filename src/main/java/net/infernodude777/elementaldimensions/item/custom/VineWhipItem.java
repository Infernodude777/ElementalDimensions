package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class VineWhipItem extends FishingRodItem {
    private static final double PULL_STRENGTH = 0.8;

    public VineWhipItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);

        if (user.fishHook != null) {
            if (!world.isClient) {
                int i = user.fishHook.use(itemStack);
                itemStack.damage(i, user, LivingEntity.getSlotForHand(hand));
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE, SoundCategory.NEUTRAL,
                    1.0F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));
            user.emitGameEvent(GameEvent.ITEM_INTERACT_FINISH);
        } else {
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL,
                    0.5F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));

            if (world instanceof ServerWorld serverWorld) {
                int j = (int)(EnchantmentHelper.getFishingTimeReduction(serverWorld, itemStack, user) * 20.0F);
                int k = EnchantmentHelper.getFishingLuckBonus(serverWorld, itemStack, user);
                world.spawnEntity(new FishingBobberEntity(user, world, k, j));
            }

            user.incrementStat(Stats.USED.getOrCreateStat(this));
            user.emitGameEvent(GameEvent.ITEM_INTERACT_START);
        }

        return TypedActionResult.success(itemStack, world.isClient());
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof PlayerEntity player) || world.isClient) {
            return;
        }

        // Only work if held in hand
        boolean isHeld = player.getMainHandStack() == stack || player.getOffHandStack() == stack;

        if (!isHeld) {
            return;
        }

        FishingBobberEntity hook = player.fishHook;

        if (hook == null || hook.isRemoved()) {
            return;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        Vec3d hookPos = hook.getPos();

        // Check if hook caught an entity
        Entity hookedEntity = hook.getHookedEntity();
        if (hookedEntity != null) {
            hookPos = hookedEntity.getPos().add(0, hookedEntity.getHeight() / 2, 0);
        }

        Vec3d playerPos = player.getPos().add(0, player.getHeight() / 2, 0);
        double distance = playerPos.distanceTo(hookPos);

        // Check if hook has landed
        boolean hasLanded = hook.isOnGround() || hook.isTouchingWater() ||
                hook.isInsideWall() || hookedEntity != null;

        if (hasLanded && distance > 1.5) {
            // Calculate pull direction
            Vec3d direction = hookPos.subtract(playerPos).normalize();
            Vec3d pullVelocity = direction.multiply(PULL_STRENGTH);

            // Apply continuous pull
            Vec3d currentVel = player.getVelocity();
            player.setVelocity(
                    currentVel.x + pullVelocity.x,
                    currentVel.y + pullVelocity.y,
                    currentVel.z + pullVelocity.z
            );
            player.velocityModified = true;

            // Particles along the rope every few ticks
            if (world.getTime() % 3 == 0) {
                Vec3d particlePos = playerPos.lerp(hookPos, 0.5);
                serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                        particlePos.x, particlePos.y, particlePos.z,
                        1, 0.1, 0.1, 0.1, 0.0);
            }

            // Damage item occasionally
            if (world.getTime() % 20 == 0) {
                stack.damage(1, serverWorld, null, item -> {});
            }
        }
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}