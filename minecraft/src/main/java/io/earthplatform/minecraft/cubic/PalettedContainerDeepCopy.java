package io.earthplatform.minecraft.cubic;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import net.minecraft.core.IdMap;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;

/**
 * Shared non-mixin helpers for fast {@link PalettedContainer} deep copying with an independent
 * {@code PaletteResize} bound to the new copy (including third-party palettes such as Lithium's).
 *
 * <p>The constructor and palette storage changed in Minecraft 26.2. Resolve both supported layouts
 * reflectively so this source can still be compiled by the separate legacy NeoForge 1.21.1 build.
 */
public final class PalettedContainerDeepCopy {
    private PalettedContainerDeepCopy() {}

    /** Implemented by {@link PalettedContainer} via {@code PalettedContainerMixin}. */
    public interface ContainerHook<T> {
        PalettedContainer<T> earthplatform$deepCopy();
    }

    /** Resolved accessors for the private PalettedContainer data and the active version's copy constructor. */
    public static final class Handles {
        public final MethodHandle dataGetter;
        public final MethodHandle configGetter;
        public final MethodHandle storageGetter;
        public final MethodHandle paletteGetter;
        public final MethodHandle strategyGetter;
        /** Null on 26.2, where the registry is no longer stored on the container. */
        public final MethodHandle registryGetter;
        /** Non-null on 1.21.x. */
        public final MethodHandle fiveArgCtor;
        /** Non-null on 26.2. */
        public final MethodHandle fourArgCtor;
        /** Configuration.createPalette(Strategy, List), present on 26.2. */
        public final MethodHandle paletteFactory;

        private Handles(MethodHandle dataGetter, MethodHandle configGetter, MethodHandle storageGetter,
                        MethodHandle paletteGetter, MethodHandle strategyGetter, MethodHandle registryGetter,
                        MethodHandle fiveArgCtor, MethodHandle fourArgCtor, MethodHandle paletteFactory) {
            this.dataGetter = dataGetter;
            this.configGetter = configGetter;
            this.storageGetter = storageGetter;
            this.paletteGetter = paletteGetter;
            this.strategyGetter = strategyGetter;
            this.registryGetter = registryGetter;
            this.fiveArgCtor = fiveArgCtor;
            this.fourArgCtor = fourArgCtor;
            this.paletteFactory = paletteFactory;
        }

        /** Resolves all handles using a {@link MethodHandles.Lookup} created inside {@link PalettedContainer}. */
        public static Handles resolve(MethodHandles.Lookup lookup) {
            try {
                Field dataField = null;
                for (Field field : PalettedContainer.class.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    Class<?> type = field.getType();
                    if (type.isRecord() && type.getEnclosingClass() == PalettedContainer.class
                            && hasFieldOfType(type, BitStorage.class) && hasFieldOfType(type, Palette.class)) {
                        dataField = field;
                        break;
                    }
                }
                if (dataField == null) throw new IllegalStateException("PalettedContainer.data field not found");

                Class<?> dataClass = dataField.getType();
                Field storageField = null, paletteField = null, configField = null;
                for (Field field : dataClass.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    Class<?> type = field.getType();
                    if (type == BitStorage.class) storageField = field;
                    else if (type == Palette.class) paletteField = field;
                    else configField = field;
                }
                if (storageField == null || paletteField == null || configField == null) {
                    throw new IllegalStateException("PalettedContainer$Data fields incomplete");
                }

                Field strategyField = null, registryField = null;
                for (Field field : PalettedContainer.class.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    if (field.getType().getName().equals("net.minecraft.world.level.chunk.Strategy")) {
                        strategyField = field;
                    } else if (IdMap.class.isAssignableFrom(field.getType())) {
                        registryField = field;
                    }
                }
                if (strategyField == null) throw new NoSuchFieldException("PalettedContainer.strategy field not found");

                Constructor<?> legacyCtor = null, currentCtor = null;
                for (Constructor<?> candidate : PalettedContainer.class.getDeclaredConstructors()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (parameters.length == 5 && parameters[0] == IdMap.class
                            && parameters[1] == strategyField.getType()
                            && parameters[2] == configField.getType()
                            && parameters[3] == BitStorage.class && parameters[4] == List.class) {
                        legacyCtor = candidate;
                        break;
                    }
                    if (parameters.length == 4 && parameters[0] == strategyField.getType()
                            && parameters[1] == configField.getType()
                            && parameters[2] == BitStorage.class && parameters[3] == Palette.class) {
                        currentCtor = candidate;
                    }
                }
                if (legacyCtor == null && currentCtor == null) {
                    throw new NoSuchMethodException("Supported PalettedContainer copy constructor not found");
                }
                if (legacyCtor != null && registryField == null) {
                    throw new NoSuchFieldException("Legacy PalettedContainer.registry field not found");
                }

                MethodHandle dataGetter = lookup.unreflectGetter(dataField)
                        .asType(MethodType.methodType(Object.class, Object.class));
                MethodHandle configGetter = lookup.unreflectGetter(configField)
                        .asType(MethodType.methodType(Object.class, Object.class));
                MethodHandle storageGetter = lookup.unreflectGetter(storageField)
                        .asType(MethodType.methodType(BitStorage.class, Object.class));
                MethodHandle paletteGetter = lookup.unreflectGetter(paletteField)
                        .asType(MethodType.methodType(Palette.class, Object.class));
                MethodHandle strategyGetter = lookup.unreflectGetter(strategyField)
                        .asType(MethodType.methodType(Object.class, Object.class));
                MethodHandle registryGetter = registryField == null ? null : lookup.unreflectGetter(registryField)
                        .asType(MethodType.methodType(Object.class, Object.class));

                MethodHandle fiveArgCtor = legacyCtor == null ? null
                        : lookup.unreflectConstructor(legacyCtor)
                                .asType(MethodType.methodType(PalettedContainer.class,
                                        IdMap.class, strategyField.getType(), Object.class, BitStorage.class, List.class));
                MethodHandle fourArgCtor = null, paletteFactory = null;
                if (currentCtor != null) {
                    Method factory = configField.getType().getMethod(
                            "createPalette", strategyField.getType(), List.class);
                    fourArgCtor = lookup.unreflectConstructor(currentCtor)
                            .asType(MethodType.methodType(PalettedContainer.class,
                                    strategyField.getType(), Object.class, BitStorage.class, Palette.class));
                    paletteFactory = lookup.unreflect(factory)
                            .asType(MethodType.methodType(Palette.class, Object.class, Object.class, List.class));
                }
                return new Handles(dataGetter, configGetter, storageGetter, paletteGetter,
                        strategyGetter, registryGetter, fiveArgCtor, fourArgCtor, paletteFactory);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Could not resolve PalettedContainer deep-copy handles", failure);
            }
        }

        private static boolean hasFieldOfType(Class<?> owner, Class<?> wanted) {
            for (Field field : owner.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && field.getType() == wanted) return true;
            }
            return false;
        }
    }
}
