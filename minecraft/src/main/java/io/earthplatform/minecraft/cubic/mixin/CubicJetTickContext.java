package io.earthplatform.minecraft.cubic.mixin;

import net.minecraft.world.entity.Entity;

/**
 * The entity currently inside ServerLevel's entity-tick callback. Thread-local and restored in
 * finally so nested calls cannot leak one entity's eligibility to another.
 */
final class CubicJetTickContext {
    private static final ThreadLocal<Entity> CURRENT = new ThreadLocal<>();

    private CubicJetTickContext() {}

    static Entity enter(Entity entity) {
        Entity previous = CURRENT.get();
        CURRENT.set(entity);
        return previous;
    }

    static void leave(Entity previous) {
        if (previous == null) CURRENT.remove();
        else CURRENT.set(previous);
    }

    static Entity current() {
        return CURRENT.get();
    }
}
