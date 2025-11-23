package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class BubbleShieldItem extends Item {
    private static final int DURATION = 200; // 10 seconds
    private static final double RADIUS = 5.0;

    public BubbleShieldItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;

        // Grant water breathing
        user.addStatusEffect(new StatusEffectInstance(
                StatusEffects.WATER_BREATHING,
                DURATION,
                0,
                false,
                true,
                true
        ));

        // Grant night vision underwater
        user.addStatusEffect(new StatusEffectInstance(
                StatusEffects.NIGHT_VISION,
                DURATION,
                0,
                false,
                true,
                true
        ));

        // Damage nearby hostile mobs
        Box box = new Box(user.getBlockPos()).expand(RADIUS);
        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, box,
                entity -> entity != user && entity.getType().getSpawnGroup().isPeaceful() == false);

        for (LivingEntity entity : entities) {
            entity.damage(serverWorld.getDamageSources().magic(), 4.0F);

            // Push them away
            double dx = entity.getX() - user.getX();
            double dz = entity.getZ() - user.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 0) {
                entity.setVelocity(dx / distance * 0.5, 0.3, dz / distance * 0.5);
                entity.velocityModified = true;
            }
        }

        // Visual effects
        serverWorld.spawnParticles(ParticleTypes.BUBBLE,
                user.getX(), user.getY() + 1, user.getZ(),
                60, RADIUS * 0.5, RADIUS * 0.5, RADIUS * 0.5, 0.1);

        serverWorld.spawnParticles(ParticleTypes.BUBBLE_POP,
                user.getX(), user.getY() + 1, user.getZ(),
                30, RADIUS * 0.3, RADIUS * 0.3, RADIUS * 0.3, 0.05);

        serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.PLAYERS,
                1.0F, 1.5F);

        user.sendMessage(net.minecraft.text.Text.literal("§bBubble Shield activated!"), true);

        user.getItemCooldownManager().set(this, 400); // 20 second cooldown
        return TypedActionResult.success(stack);
    }
}