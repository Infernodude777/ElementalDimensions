package net.infernodude777.elementaldimensions.item.custom;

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
import net.minecraft.world.World;

public class GustBoosterItem extends Item {

    public GustBoosterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;

        // Give upward boost
        user.setVelocity(user.getVelocity().x, 1.2, user.getVelocity().z);
        user.velocityModified = true;

        // Visual effects
        serverWorld.spawnParticles(ParticleTypes.CLOUD,
                user.getX(), user.getY(), user.getZ(),
                30, 0.3, 0.1, 0.3, 0.1);

        serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK,
                user.getX(), user.getY(), user.getZ(),
                3, 0.5, 0.1, 0.5, 0.0);

        serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_BREEZE_WIND_BURST, SoundCategory.PLAYERS,
                1.0F, 1.5F);

        user.sendMessage(net.minecraft.text.Text.literal("§fGust Boost!"), true);

        user.getItemCooldownManager().set(this, 20); // 1 second cooldown
        stack.damage(1, user, LivingEntity.getSlotForHand(hand));

        return TypedActionResult.success(stack);
    }
}