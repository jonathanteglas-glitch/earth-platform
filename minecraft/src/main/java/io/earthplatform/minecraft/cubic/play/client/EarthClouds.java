package io.earthplatform.minecraft.cubic.play.client;

import io.earthplatform.minecraft.cubic.Cubic;
import io.earthplatform.minecraft.cubic.client.LevelPasses;
import io.earthplatform.minecraft.cubic.play.EarthConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;

/** Earth sky helpers with vanilla clouds used during the initial 26.2 render-pipeline migration. */
public final class EarthClouds {
    private static final double SEA = 63.0;
    public static final double HORIZON_Y = SEA - 1000.0;
    private EarthClouds() {}

    public static double horizon() {
        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        if (camera.isInitialized() && camera.getFluidInCamera() == FogType.WATER) {
            return Math.min(HORIZON_Y, camera.position().y - 1.0);
        }
        return HORIZON_Y;
    }

    public static boolean earthSky(Object level) {
        return level instanceof ClientLevel client && Cubic.isCubic(client.dimension());
    }

    public static boolean layered() {
        return Boolean.getBoolean("earthplatform.clouds.layered") && EarthConfig.CLOUD_HEIGHT.get() > 0;
    }

    public static boolean layeredDrawing() { return false; }

    static boolean drewLately(boolean drew, int drawn, int now) {
        return drew && now - drawn >= 0 && now - drawn <= LevelPasses.TRACKED;
    }

    /** Return false so Minecraft's regular cloud renderer draws this frame. */
    public static boolean render(ClientLevel level, Matrix4f view, Matrix4f projection,
                                 float partialTick, double camX, double camY, double camZ) { return false; }

    public static void forget() {}
}
