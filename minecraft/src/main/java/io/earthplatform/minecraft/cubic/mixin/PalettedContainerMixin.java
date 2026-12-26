package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.PalettedContainerDeepCopy;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.GlobalPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Fast deep copy for {@link PalettedContainer} that gives the new palette its own resize handler. */
@Mixin(PalettedContainer.class)
abstract class PalettedContainerMixin<T> implements PalettedContainerDeepCopy.ContainerHook<T> {
    @Unique private static volatile PalettedContainerDeepCopy.Handles earthplatform$handles;

    @Unique
    private static PalettedContainerDeepCopy.Handles earthplatform$resolveHandles() {
        PalettedContainerDeepCopy.Handles handles = earthplatform$handles;
        if (handles == null) {
            handles = PalettedContainerDeepCopy.Handles.resolve(MethodHandles.lookup());
            earthplatform$handles = handles;
        }
        return handles;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PalettedContainer<T> earthplatform$deepCopy() {
        PalettedContainerDeepCopy.Handles h = earthplatform$resolveHandles();
        try {
            Object data = h.dataGetter.invokeExact((Object) this);
            BitStorage storage = (BitStorage) h.storageGetter.invokeExact(data);
            Palette<T> palette = (Palette<T>) (Palette<?>) h.paletteGetter.invokeExact(data);
            List<T> values;
            if (storage instanceof ZeroBitStorage) {
                values = List.of(palette.valueFor(0));
            } else if (palette instanceof GlobalPalette<?>) {
                values = List.of();
            } else {
                int size = palette.getSize();
                ArrayList<T> list = new ArrayList<>(size);
                for (int i = 0; i < size; i++) list.add(palette.valueFor(i));
                values = list;
            }

            Object config = h.configGetter.invokeExact(data);
            Object strategy = h.strategyGetter.invokeExact((Object) this);
            BitStorage storageCopy = storage.copy();

            // 1.21.x keeps an IdMap and a five-argument constructor. Minecraft 26.2 moved the
            // palette factory onto Configuration and the container's constructor now takes a Palette.
            if (h.fiveArgCtor != null) {
                Object registry = h.registryGetter.invokeExact((Object) this);
                return (PalettedContainer<T>) h.fiveArgCtor.invokeExact(
                        registry, strategy, config, storageCopy, (List<?>) values);
            }

            Palette<?> freshPalette = (Palette<?>) h.paletteFactory.invokeExact(
                    config, strategy, (List<?>) values);
            return (PalettedContainer<T>) h.fourArgCtor.invokeExact(
                    strategy, config, storageCopy, freshPalette);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("PalettedContainer fast deep copy failed", failure);
        }
    }
}
