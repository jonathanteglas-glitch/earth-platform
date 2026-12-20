package io.earthplatform.minecraft.cubic.play.client;

/** Volumetric clouds are disabled until migrated to Minecraft 26.2's RenderPipeline/RenderPass API. */
final class CloudVolume {
    private CloudVolume() {}
    static boolean draw(net.minecraft.client.multiplayer.ClientLevel level, org.joml.Matrix4f view,
                        org.joml.Matrix4f projection, float partialTick, double camX, double camY,
                        double camZ, int height) { return false; }
    static int steps(String quality) {
        return switch (quality.toLowerCase(java.util.Locale.ROOT)) {
            case "low" -> 8;
            case "medium" -> 16;
            case "high" -> 32;
            default -> 24;
        };
    }
    static float opacity(String value) {
        try {
            double parsed = Double.parseDouble(value);
            return Double.isFinite(parsed) ? (float) Math.clamp(parsed, .2, .98) : .72f;
        } catch (NumberFormatException | NullPointerException invalid) { return .72f; }
    }
}
