package io.earthplatform.minecraft.cubic;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Server-thread record of the vertical ranges Earth keeps loaded for each forced chunk. */
public final class ForcedHeights extends SavedData {
    static final String NAME = "earthplatform_forced_heights";
    static final int MAX_PER_CHUNK = 4;
    public static final int GROUND = Integer.MIN_VALUE;

    public record Height(int y, long seq) {}

    private final Long2ObjectOpenHashMap<List<Height>> heights = new Long2ObjectOpenHashMap<>();
    private long nextSeq;
    private int version;

    private static final Codec<ForcedHeights> CODEC = Codec.LONG_STREAM.fieldOf("data").codec()
            .xmap(ForcedHeights::decode, ForcedHeights::encode);
    private static final SavedDataType<ForcedHeights> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("earthplatform", NAME), ForcedHeights::new, CODEC, DataFixTypes.LEVEL);

    public static ForcedHeights of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    @Nullable public List<Height> of(long chunk) {
        List<Height> kept = heights.get(chunk);
        return kept == null ? null : List.copyOf(kept);
    }

    public long nextSeq() {
        setDirty();
        return nextSeq++;
    }

    public void ensure(long chunk) {
        if (heights.containsKey(chunk)) return;
        heights.put(chunk, new ArrayList<>(List.of(new Height(GROUND, nextSeq()))));
        changed();
    }

    public void set(long chunk, int y) {
        List<Height> had = heights.get(chunk);
        long seq = had != null && !had.isEmpty() ? had.get(0).seq() : nextSeq();
        heights.put(chunk, new ArrayList<>(List.of(new Height(y, seq))));
        changed();
    }

    public boolean add(long chunk, int y) {
        List<Height> had = heights.get(chunk);
        if (had == null || had.size() >= MAX_PER_CHUNK) return false;
        for (Height kept : had) {
            if (kept.y() == GROUND || Math.abs((kept.y() >> 4) - (y >> 4)) <= Cubic.VERTICAL_RADIUS) return false;
        }
        had.add(new Height(y, nextSeq()));
        had.sort(java.util.Comparator.comparingInt(Height::y));
        changed();
        return true;
    }

    public void clear(long chunk) {
        if (heights.remove(chunk) != null) changed();
    }

    public int retain(LongSet forced) {
        int before = heights.size();
        if (heights.keySet().removeIf((long chunk) -> !forced.contains(chunk))) changed();
        return before - heights.size();
    }

    public Iterable<Long2ObjectMap.Entry<List<Height>>> all() { return heights.long2ObjectEntrySet(); }
    public boolean has(long chunk) { return heights.containsKey(chunk); }
    public int size() { return heights.size(); }
    public int version() { return version; }

    private void changed() {
        version++;
        setDirty();
    }

    private static ForcedHeights decode(LongStream stream) {
        ForcedHeights loaded = new ForcedHeights();
        long[] values = stream.toArray();
        if (values.length == 0) return loaded;
        loaded.nextSeq = Math.max(0L, values[0]);
        if (values.length < 2) return loaded;
        int cursor = 2;
        long chunks = Math.max(0L, values[1]);
        for (long c = 0; c < chunks && cursor + 1 < values.length; c++) {
            long chunk = values[cursor++];
            int count = (int) Math.clamp(values[cursor++], 0L, MAX_PER_CHUNK);
            List<Height> kept = new ArrayList<>(count);
            for (int i = 0; i < count && cursor + 1 < values.length; i++) {
                int y = (int) values[cursor++];
                long seq = Math.max(0L, values[cursor++]);
                kept.add(new Height(y, seq));
                loaded.nextSeq = Math.max(loaded.nextSeq, seq + 1);
            }
            if (!kept.isEmpty()) loaded.heights.put(chunk, kept);
        }
        return loaded;
    }

    private LongStream encode() {
        LongStream.Builder builder = LongStream.builder();
        builder.add(nextSeq).add(heights.size());
        for (Long2ObjectMap.Entry<List<Height>> entry : heights.long2ObjectEntrySet()) {
            builder.add(entry.getLongKey()).add(entry.getValue().size());
            for (Height height : entry.getValue()) builder.add(height.y()).add(height.seq());
        }
        return builder.build();
    }
}
