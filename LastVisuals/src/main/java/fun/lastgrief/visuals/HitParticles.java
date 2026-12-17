package fun.lastgrief.visuals;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;

public class HitParticles {
    public static boolean enabled = true;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (enabled && world.isClient) {
                for (int i = 0; i < 12; i++) {
                    double ox = (world.random.nextDouble() - 0.5) * 0.9;
                    double oy = world.random.nextDouble() * entity.getHeight();
                    double oz = (world.random.nextDouble() - 0.5) * 0.9;
                    world.addParticle(
                        ParticleTypes.END_ROD,
                        entity.getX() + ox,
                        entity.getY() + oy,
                        entity.getZ() + oz,
                        ox * 0.15,
                        0.08,
                        oz * 0.15
                    );
                }
            }
            return ActionResult.PASS;
        });
    }
}

