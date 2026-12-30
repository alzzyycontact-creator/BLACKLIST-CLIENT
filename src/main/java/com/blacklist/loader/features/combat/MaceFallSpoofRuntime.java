package com.blacklist.loader.features.combat;

import com.blacklist.loader.MaceFallSpoof;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class MaceFallSpoofRuntime
implements MaceFallSpoof {
    public static final MaceFallSpoofRuntime s = new MaceFallSpoofRuntime();

    public void beforeAttack(MinecraftClient minecraftClient, Entity entity, String string, String string2, String string3, double d2, double d3, float f2) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        ClientWorld clientWorld = minecraftClient.world;
        ClientPlayNetworkHandler clientPlayNetworkHandler = minecraftClient.getNetworkHandler();
        if (clientPlayerEntity == null || clientWorld == null || clientPlayNetworkHandler == null) {
            return;
        }
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        if (!itemStack.isOf(Items.MACE) && !itemStack.getName().getString().contains("1.21 Mace")) {
            return;
        }
        int n2 = MaceFallSpoofRuntime.i(clientPlayerEntity, clientWorld, d2);
        if (n2 <= 0) {
            BlacklistLog.debug((String)"MaceExploit", (String)"Skipped: no free space above the player", (Object[])new Object[0]);
            return;
        }
        List<h> list = MaceFallSpoofRuntime.g(string, clientPlayerEntity.getY(), n2, clientPlayerEntity.isOnGround(), (int)Math.round(d3), f2);
        float[] fArray = string2.equals("Full") ? MaceFallSpoofRuntime.b(clientPlayerEntity, entity, string3) : null;
        for (h h2 : list) {
            MaceFallSpoofRuntime.I(clientPlayNetworkHandler, clientPlayerEntity, h2, fArray);
        }
        BlacklistLog.debug((String)"MaceExploit", (String)"{} sent {} {} packets for {} blocks", (Object[])new Object[]{string, list.size(), string2, n2});
    }

    private static int i(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, double d2) {
        Box box = clientPlayerEntity.getBoundingBox();
        int n2 = (int)Math.round(d2);
        int n3 = 0;
        int n4 = 1;
        while (n4 <= n2 && clientWorld.isBlockSpaceEmpty(clientPlayerEntity, box.offset(0.0, n4, 0.0))) {
            n3 = n4++;
        }
        return n3;
    }

    private static float[] b(ClientPlayerEntity clientPlayerEntity, Entity entity, String string) {
        if (string.equals("Previous")) {
            return new float[]{clientPlayerEntity.lastYaw, clientPlayerEntity.lastPitch};
        }
        if (string.equals("Aura Target") && entity != null) {
            Vec3d vec3d = entity.getBoundingBox().getCenter().subtract(clientPlayerEntity.getEyePos());
            double d2 = Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
            return new float[]{(float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0f, (float)(-Math.toDegrees(Math.atan2(vec3d.y, d2)))};
        }
        return new float[]{clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch()};
    }

    private static void I(ClientPlayNetworkHandler clientPlayNetworkHandler, ClientPlayerEntity clientPlayerEntity, h h2, float[] fArray) {
        if (fArray == null) {
            clientPlayNetworkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(clientPlayerEntity.getX(), h2.p(), clientPlayerEntity.getZ(), h2.e(), false));
        } else {
            clientPlayNetworkHandler.sendPacket(new PlayerMoveC2SPacket.Full(clientPlayerEntity.getX(), h2.p(), clientPlayerEntity.getZ(), fArray[0], fArray[1], h2.e(), false));
        }
    }

    public static List<h> g(String string, double d2, int n2, boolean bl, int n3, float f2) {
        ArrayList<h> arrayList = new ArrayList<h>();
        arrayList.add(new h(d2, bl));
        switch (string) {
            case "Custom": {
                MaceFallSpoofRuntime.i(arrayList, d2, n2, bl, n3);
                break;
            }
            case "Calculate": {
                MaceFallSpoofRuntime.i(arrayList, d2, n2, bl, MaceFallSpoofRuntime.F(n2));
                break;
            }
            case "Sample": {
                MaceFallSpoofRuntime.i(arrayList, d2, n2, bl, Math.max(1, MaceFallSpoofRuntime.F(n2) - 1));
                break;
            }
            case "Matrix": {
                MaceFallSpoofRuntime.D(arrayList, d2, n2, bl);
                break;
            }
            case "Matrix NCP": {
                MaceFallSpoofRuntime.D(arrayList, d2, n2, f2);
                break;
            }
            default: {
                arrayList.add(new h(d2 + (double)n2, false));
                arrayList.add(new h(d2, false));
            }
        }
        return arrayList;
    }

    private static int F(int n2) {
        if (n2 < 11) {
            return 1;
        }
        return n2 < 31 ? 2 : (int)Math.ceil((double)n2 / 10.0);
    }

    private static void i(List<h> list, double d2, int n2, boolean bl, int n3) {
        int n4;
        double d3 = d2 + (bl ? 0.5 : 0.0);
        for (n4 = 0; n4 < n3; ++n4) {
            list.add(new h(d3, false));
        }
        list.add(new h(d2 + (double)n2, false));
        for (n4 = 0; n4 < n3; ++n4) {
            list.add(new h(d3, false));
        }
        list.add(new h(d2, false));
    }

    private static void D(List<h> list, double d2, int n2, boolean bl) {
        int n3 = n2 > 10 ? (int)Math.ceil((double)n2 / 10.0) : 2;
        for (int i2 = 0; i2 < n3; ++i2) {
            list.add(new h(d2, bl));
        }
        list.add(new h(d2 + (double)n2, false));
        list.add(new h(d2, false));
    }

    private static void D(List<h> list, double d2, int n2, float f2) {
        int n3;
        int n4 = Math.max(1, (int)Math.ceil((float)n2 / Math.max(0.1f, f2)));
        double d3 = (double)n2 / (double)n4;
        for (n3 = 1; n3 <= n4; ++n3) {
            list.add(new h(d2 + d3 * (double)n3, false));
        }
        for (n3 = n4 - 1; n3 >= 0; --n3) {
            list.add(new h(d2 + d3 * (double)n3, false));
        }
    }

    public static final class h {
        private final double k;
        private final boolean S;

        public h(double d2, boolean bl) {
            this.k = d2;
            this.S = bl;
        }




        public double p() {
            return this.k;
        }

        public boolean e() {
            return this.S;
        }
    }
}

