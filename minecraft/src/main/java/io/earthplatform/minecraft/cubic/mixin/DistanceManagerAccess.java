package io.earthplatform.minecraft.cubic.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.lang.reflect.Field;
import net.minecraft.server.level.DistanceManager;

/**
 * Access to active chunk tickets across the 1.21.x and 26.2 layouts.
 *
 * <p>In 1.21.x DistanceManager owns the {@code tickets} map. In 26.2 that map moved into
 * {@code DistanceManager.ticketStorage.tickets}. Reflection avoids binding this shared code
 * to either private field layout; the result remains the common fastutil map interface.
 */
public final class DistanceManagerAccess {
    private static final Field LEGACY_TICKETS = field(DistanceManager.class, "tickets");
    private static final Field TICKET_STORAGE = field(DistanceManager.class, "ticketStorage");

    private DistanceManagerAccess() {}

    public static Long2ObjectMap<?> earthplatform$tickets(DistanceManager manager) {
        try {
            if (LEGACY_TICKETS != null) {
                return (Long2ObjectMap<?>) LEGACY_TICKETS.get(manager);
            }
            if (TICKET_STORAGE == null) {
                throw new IllegalStateException("DistanceManager has neither tickets nor ticketStorage");
            }
            Object storage = TICKET_STORAGE.get(manager);
            if (storage == null) throw new IllegalStateException("DistanceManager.ticketStorage is null");
            Field active = field(storage.getClass(), "tickets");
            if (active == null) throw new IllegalStateException("TicketStorage.tickets field not found");
            return (Long2ObjectMap<?>) active.get(storage);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Could not read Minecraft's active chunk ticket storage", failure);
        }
    }

    private static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            if (!field.trySetAccessible()) {
                throw new IllegalStateException("Field " + owner.getName() + "." + name + " is not accessible");
            }
            return field;
        } catch (NoSuchFieldException absentInThisVersion) {
            return null;
        }
    }
}
