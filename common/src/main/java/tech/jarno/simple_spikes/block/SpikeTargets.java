package tech.jarno.simple_spikes.block;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.tag.ModTags;

/**
 * Who spikes hurt, as the config and the {@link ModTags#IMMUNE_TO_SPIKES} tag set it.
 */
public final class SpikeTargets {

    private SpikeTargets() {
    }

    /** Whether spikes hurt this entity at all, sneaking aside. */
    public static boolean canHurt(Entity entity) {
        if (entity.getType().is(ModTags.IMMUNE_TO_SPIKES)) {
            return false;
        }
        SimpleSpikesConfig.Targets targets = SimpleSpikesConfig.get().targets;
        if (entity instanceof Player) {
            return targets.hurtPlayers;
        }
        if (isPet(entity)) {
            return targets.hurtPets;
        }
        if (isVillager(entity)) {
            return targets.hurtVillagers;
        }
        return true;
    }

    /** Whether spikes hurt this entity right now: {@link #canHurt}, and not protected by sneaking. */
    public static boolean shouldHurt(Entity entity) {
        if (entity.isSteppingCarefully() && SimpleSpikesConfig.get().targets.sneakingProtects) {
            return false;
        }
        return canHurt(entity);
    }

    /**
     * A tamed animal: wolves, cats, parrots and the like, and tamed horses, donkeys, mules and llamas. Not while a
     * hostile mob rides it: Minecraft counts the horses of a skeleton trap as tamed, but they are no one's pets.
     */
    public static boolean isPet(Entity entity) {
        if (entity.getFirstPassenger() instanceof Enemy) {
            return false;
        }
        return entity instanceof TamableAnimal tamable && tamable.isTame()
                || entity instanceof AbstractHorse horse && horse.isTamed();
    }

    /**
     * A villager, a wandering trader, or a villager-like mob from another mod, such as a MineColonies citizen or visitor.
     * They all share Minecraft's {@link Npc} interface. Hostile ones don't count.
     */
    public static boolean isVillager(Entity entity) {
        return entity instanceof Npc && !(entity instanceof Enemy);
    }
}
