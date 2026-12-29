package com.berkayinan.birlesme;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Comparator;

public class Karakter extends PathfinderMob {
    public Karakter(EntityType<? extends Karakter> tip, Level dunya) {
        super(tip, dunya);
    }

    public static AttributeSupplier.Builder ozellikler() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8f));
    }

    public int seviye() {
        for (int i = 0; i < BirlesmeMod.KARAKTERLER.size(); i++) {
            if (BirlesmeMod.KARAKTERLER.get(i).get() == getType()) return i;
        }
        return 0;
    }

    @Override
    public boolean removeWhenFarAway(double mesafe) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive() || tickCount < 20) return;
        int s = seviye();
        if (s >= BirlesmeMod.KARAKTERLER.size() - 1) return; // son seviye

        Karakter es = level().getEntitiesOfClass(Karakter.class, getBoundingBox().inflate(12),
                        o -> o != this && o.isAlive() && o.getType() == getType() && o.tickCount >= 20)
                .stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
        if (es == null) return;

        if (getBoundingBox().inflate(0.25).intersects(es.getBoundingBox())) {
            birles(es, s + 1);
        } else if (tickCount % 10 == 0) {
            getNavigation().moveTo(es, 1.1);
        }
    }

    private void birles(Karakter es, int yeniSeviye) {
        ServerLevel dunya = (ServerLevel) level();
        double x = (getX() + es.getX()) / 2;
        double y = Math.min(getY(), es.getY());
        double z = (getZ() + es.getZ()) / 2;

        Karakter yeni = BirlesmeMod.KARAKTERLER.get(yeniSeviye).get().create(dunya);
        if (yeni == null) return;
        yeni.moveTo(x, y, z, getYRot(), 0);
        es.discard();
        discard();
        dunya.addFreshEntity(yeni);

        dunya.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y + 1, z, 1, 0, 0, 0, 0);
        dunya.sendParticles(ParticleTypes.FIREWORK, x, y + 1, z, 60, 0.5, 0.5, 0.5, 0.2);
        dunya.playSound(null, x, y, z, SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL,
                1f, 1.4f - 0.12f * yeniSeviye);
    }
}
