package io.earthplatform.minecraft.cubic.mixin;

import java.lang.reflect.Field;
import net.minecraft.server.level.Ticket;

/**
 * Reads the legacy per-ticket payload when the loader's Minecraft version has one.
 *
 * <p>Minecraft 26.2 removed the payload from {@link Ticket}; tickets now contain only their
 * type, level and timeout. Returning {@code null} lets the caller use a chunk-ground fallback
 * for portal tickets and ignore legacy mod-owner tickets. Reflection keeps this shared source
 * compatible with the separate 1.21.1 NeoForge build without registering a stale 26.2 mixin.
 */
public final class TicketAccess {
    private static final Field KEY = findKeyField();

    private TicketAccess() {}

    private static Field findKeyField() {
        try {
            Field field = Ticket.class.getDeclaredField("key");
            if (!field.trySetAccessible()) {
                throw new IllegalStateException("Ticket.key exists but is not accessible");
            }
            return field;
        } catch (NoSuchFieldException removedInThisVersion) {
            return null;
        }
    }

    /** Returns the 1.21.x ticket payload, or {@code null} on 26.2 where it no longer exists. */
    public static Object key(Ticket ticket) {
        if (KEY == null) return null;
        try {
            return KEY.get(ticket);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Could not read the legacy Ticket.key payload", failure);
        }
    }
}
