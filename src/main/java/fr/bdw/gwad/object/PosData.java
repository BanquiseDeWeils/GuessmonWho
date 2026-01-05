package fr.bdw.gwad.object;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PosData {

    public transient String world;
    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;

    public PosData() {}

    public PosData(String world, Vec3d posPlayer, float yaw, float pitch) {
        this.world = world;
        this.x = posPlayer.getX();
        this.y = posPlayer.getY();
        this.z = posPlayer.getZ();
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Vec3d toPos() {
        return new Vec3d(x, y, z);
    }

    public double getZ() {
        return z;
    }

    public double getY() {
        return y;
    }

    public double getX() {
        return x;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public String getWorld() {
        return world;
    }
}
