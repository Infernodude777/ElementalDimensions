package net.infernodude777.elementaldimensions.item.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TornadoBottleItem extends Item {
    private static final double RADIUS = 5.0;
    private static final int DURATION = 100; // 5 seconds (100 ticks)
    private static final float DAMAGE_PER_SECOND = 1.0F;

    // Track entities hit per second by each tornado
    private static final Map<UUID, Map<Integer, Set<UUID>>> tornadoHitTracking = new HashMap<>();

    public TornadoBottleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerWorld serverWorld = (ServerWorld) world;
        BlockPos centerPos = user.getBlockPos().up(2);

        // Create unique ID for this tornado
        UUID tornadoId = UUID.randomUUID();
        tornadoHitTracking.put(tornadoId, new HashMap<>());

        // Start tornado effect
        createTornado(serverWorld, centerPos, 0, user, tornadoId);

        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_BREEZE_WIND_BURST, SoundCategory.PLAYERS, 2.0F, 0.5F);

        user.sendMessage(net.minecraft.text.Text.literal("§fTornado released!"), true);

        // Replace with empty bottle
        if (!user.getAbilities().creativeMode) {
            stack.decrement(1);
            ItemStack glassBottle = new ItemStack(Items.GLASS_BOTTLE);
            if (!user.getInventory().insertStack(glassBottle)) {
                user.dropItem(glassBottle, false);
            }
        }

        return TypedActionResult.success(stack);
    }

    private void createTornado(ServerWorld world, BlockPos center, int tick, PlayerEntity user, UUID tornadoId) {
        if (tick >= DURATION) {
            // Clean up tracking data
            tornadoHitTracking.remove(tornadoId);
            return;
        }

        int currentSecond = tick / 20; // Which second we're in (0-4)

        // Create spiral particle rings
        int numRings = 4;
        double heightProgress = tick / (double) DURATION;

        for (int ring = 0; ring < numRings; ring++) {
            double ringHeight = ring * 2.0; // Fixed heights at 0, 2, 4, 6 blocks
            double ringRadius = RADIUS * (1.0 - (ringHeight / 10.0));

            for (int angle = 0; angle < 360; angle += 15) {
                double radians = Math.toRadians(angle + (tick * 15)); // Faster rotation
                double x = center.getX() + Math.cos(radians) * ringRadius;
                double z = center.getZ() + Math.sin(radians) * ringRadius;
                double y = center.getY() + ringHeight;

                world.spawnParticles(ParticleTypes.CLOUD,
                        x, y, z, 1, 0, 0, 0, 0.0);

                if (tick % 2 == 0) {
                    world.spawnParticles(ParticleTypes.SWEEP_ATTACK,
                            x, y, z, 1, 0, 0, 0, 0.0);
                }
            }
        }

        // Pick up items and entities
        Box box = new Box(center).expand(RADIUS, 8, RADIUS);

        // Pick up items
        List<ItemEntity> items = world.getEntitiesByClass(ItemEntity.class, box,
                e -> e.squaredDistanceTo(Vec3d.ofCenter(center)) <= RADIUS * RADIUS);
        for (ItemEntity item : items) {
            Vec3d toCenter = new Vec3d(center.getX(), center.getY() + 6, center.getZ())
                    .subtract(item.getPos()).normalize();
            item.setVelocity(toCenter.multiply(0.4).add(0, 0.3, 0));
            item.velocityModified = true;
        }

        // Lift and damage entities
        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, box,
                e -> e != user && e.squaredDistanceTo(Vec3d.ofCenter(center)) <= RADIUS * RADIUS);

        Map<Integer, Set<UUID>> secondTracking = tornadoHitTracking.get(tornadoId);
        Set<UUID> hitThisSecond = secondTracking.computeIfAbsent(currentSecond, k -> new HashSet<>());

        for (LivingEntity entity : entities) {
            // Pull toward center and up
            Vec3d toCenter = new Vec3d(center.getX(), center.getY() + 6, center.getZ())
                    .subtract(entity.getPos()).normalize();
            entity.setVelocity(toCenter.multiply(0.3).add(0, 0.25, 0));
            entity.velocityModified = true;

            // Damage once per second
            if (!hitThisSecond.contains(entity.getUuid())) {
                entity.damage(world.getDamageSources().magic(), DAMAGE_PER_SECOND);
                hitThisSecond.add(entity.getUuid());
            }
        }

        // Sound effects
        if (tick % 15 == 0) {
            world.playSound(null, center.getX(), center.getY(), center.getZ(),
                    SoundEvents.ENTITY_BREEZE_IDLE_GROUND, SoundCategory.PLAYERS, 0.8F, 0.6F);
        }

        // Schedule next tick (every tick for smooth effect)
        world.getServer().execute(() -> createTornado(world, center, tick + 1, user, tornadoId));
    }
}