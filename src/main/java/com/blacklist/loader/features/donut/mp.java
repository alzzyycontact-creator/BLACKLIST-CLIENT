/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.rig.RigMode
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.c;
import com.blacklist.loader.features.donut.lh;
import com.blacklist.loader.features.donut.lm;
import com.blacklist.loader.features.donut.lw;
import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.m2;
import com.blacklist.loader.features.donut.m3;
import com.blacklist.loader.features.donut.m7;
import com.blacklist.loader.features.donut.m8;
import com.blacklist.loader.features.donut.mb;
import com.blacklist.loader.features.donut.md;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.ml;
import com.blacklist.loader.features.donut.mn;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.mz;
import com.blacklist.loader.features.donut.s;
import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class mp {
    private static final mp O = new mp();
    private final Map<String, RigTable> b = new LinkedHashMap<String, RigTable>();
    private final Map<String, Boolean> o = new HashMap<String, Boolean>();
    private String U;
    private int x = -1;
    private int G = -1;
    private int q;
    private int J = -1;
    private String V;
    private boolean P;
    private boolean W;
    private String j;

    private static Path o() {
        return com.blacklist.loader.features.donut.z.q("dispensers.properties");
    }

    private mp() {
        this.U();
    }

    public static mp c() {
        return O;
    }

    public RigTable t() {
        return this.U == null ? null : this.b.get(this.U);
    }

    public RigTable N() {
        return this.P ? RigTable.ARROW : this.t();
    }

    public boolean x() {
        return this.W;
    }

    public String d() {
        return this.U;
    }

    public int A() {
        return this.x;
    }

    public boolean t(MinecraftClient minecraftClient, RigTable rigTable) {
        String string;
        Object object;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || !((object = minecraftClient.crosshairTarget) instanceof BlockHitResult)) {
            return false;
        }
        BlockHitResult blockHitResult = (BlockHitResult)object;
        object = blockHitResult.getBlockPos().toImmutable();
        BlockState blockState = minecraftClient.world.getBlockState((BlockPos)object);
        if (!(blockState.getBlock() instanceof DispenserBlock)) {
            return false;
        }
        this.V = string = this.m(minecraftClient, (BlockPos)object);
        return this.G(string, rigTable).o();
    }

    public z F(MinecraftClient minecraftClient) {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || !((hitResult = minecraftClient.crosshairTarget) instanceof BlockHitResult) || !(minecraftClient.world.getBlockState((blockHitResult = (BlockHitResult)hitResult).getBlockPos()).getBlock() instanceof DispenserBlock)) {
            return new z(false, "Look at a dispenser first.");
        }
        return this.P(this.m(minecraftClient, blockHitResult.getBlockPos()));
    }

    public RigTable I(MinecraftClient minecraftClient) {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        if (minecraftClient == null || minecraftClient.world == null || !((hitResult = minecraftClient.crosshairTarget) instanceof BlockHitResult) || !(minecraftClient.world.getBlockState((blockHitResult = (BlockHitResult)hitResult).getBlockPos()).getBlock() instanceof DispenserBlock)) {
            return null;
        }
        return this.b.get(this.m(minecraftClient, blockHitResult.getBlockPos()));
    }

    public z I(MinecraftClient minecraftClient, RigTable rigTable) {
        BlockHitResult blockHitResult;
        Object object;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || !((object = minecraftClient.crosshairTarget) instanceof BlockHitResult) || !(minecraftClient.world.getBlockState((blockHitResult = (BlockHitResult)object).getBlockPos()).getBlock() instanceof DispenserBlock)) {
            return new z(false, "Look at a dispenser first.");
        }
        String key = this.m(minecraftClient, blockHitResult.getBlockPos());
        this.V = key;
        this.W = false;
        return this.G(key, rigTable);
    }

    public void J() {
        this.o.clear();
        this.U = null;
        this.x = -1;
        this.J = -1;
        this.q = 0;
        this.W = false;
        this.P = false;
        this.j = null;
    }

    public Map<String, RigTable> D() {
        return Collections.unmodifiableMap(this.b);
    }

    public List<String> i(RigTable rigTable) {
        ArrayList<String> arrayList = new ArrayList<String>();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null || rigTable == null) {
            return arrayList;
        }
        String string = String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + ";";
        for (Map.Entry<String, RigTable> entry : this.b.entrySet()) {
            if (entry.getValue() != rigTable || !entry.getKey().startsWith(string)) continue;
            arrayList.add(entry.getKey());
        }
        return arrayList;
    }

    public z G(String string, RigTable rigTable) {
        String string2;
        if (string == null || rigTable == null) {
            return new z(false, "Invalid dispenser assignment.");
        }
        RigTable rigTable2 = this.b.get(string);
        if (rigTable2 == rigTable) {
            boolean bl = false;
            return new z(bl, (String)((bl = this.O()) ? "This dispenser is set and saved as " + rigTable.label + "." : "This dispenser is set, but saving failed."));
        }
        this.b.put(string, rigTable);
        this.V = string;
        this.o.remove(string);
        if (!this.O()) {
            return new z(false, "Could not save dispenser assignment. Check the Blacklist log.");
        }
        String string3 = string2 = rigTable2 == null ? "Dispenser set to " + rigTable.label + "." : "Dispenser moved from " + rigTable2.label + " to " + rigTable.label + ".";
        if (mp.h(rigTable)) {
            string2 = string2 + " Open it manually to refresh all item templates.";
        }
        return new z(true, string2);
    }

    public z P(String string) {
        RigTable rigTable = this.b.remove(string);
        this.o.remove(string);
        boolean bl = this.O();
        return new z(bl, (String)(!bl ? "Could not save dispenser assignment." : (rigTable == null ? "This dispenser was not assigned." : "Removed " + rigTable.label + " dispenser.")));
    }

    public void R(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        RigTable rigTable;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || generic3x3ContainerScreenHandler == null) {
            return;
        }
        if (this.W || mt.j().e()) {
            return;
        }
        String string = this.f(minecraftClient);
        RigTable rigTable2 = rigTable = string == null ? null : this.b.get(string);
        if (rigTable == null) {
            return;
        }
        if (generic3x3ContainerScreenHandler.syncId == this.J && string.equals(this.U)) {
            return;
        }
        this.P = false;
        this.U = string;
        this.x = generic3x3ContainerScreenHandler.syncId;
        this.G = -1;
        this.J = generic3x3ContainerScreenHandler.syncId;
        this.q = mp.h(rigTable) || rigTable == RigTable.FORTY_FIVE_TEN || rigTable == RigTable.RUSSIAN || mb.b(rigTable) != null ? 0 : 20;
        switch (rigTable) {
            case BLACKJACK: 
            case BLACKJACK_FO: {
                mt.z().l(string);
                break;
            }
            case ODD_EVEN: {
                md.XL().l(string);
                break;
            }
            case HIGHER_LOWER: {
                mz.Us().l(string);
                break;
            }
            case BACCARAT_PLAYER: 
            case BACCARAT_BANKER: {
                mn.g().l(string);
                break;
            }
            case MEXICAN_JACK: {
                m3.c().l(string);
                break;
            }
            case ARROW: {
                m8.X().T(minecraftClient, generic3x3ContainerScreenHandler);
                break;
            }
        }
        this.C(minecraftClient, rigTable);
        if (!mp.h(rigTable) && rigTable != RigTable.RUSSIAN && mb.b(rigTable) == null && this.Z(minecraftClient, generic3x3ContainerScreenHandler, rigTable)) {
            this.q = 0;
        }
    }

    public void tick(MinecraftClient minecraftClient) {
        Object object;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            this.W = false;
            this.P = false;
            return;
        }
        this.r(minecraftClient);
        this.L(minecraftClient);
        if (this.W || this.b.isEmpty()) {
            return;
        }
        Object object2 = minecraftClient.player.currentScreenHandler;
        if (object2 instanceof Generic3x3ContainerScreenHandler) {
            object = (Generic3x3ContainerScreenHandler)object2;
            if (((Generic3x3ContainerScreenHandler)object).syncId != this.J) {
                this.R(minecraftClient, (Generic3x3ContainerScreenHandler)object);
            }
        } else {
            this.J = -1;
        }
        if (this.q > 0 && (object2 = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler) {
            object = (Generic3x3ContainerScreenHandler)object2;
            if (((Generic3x3ContainerScreenHandler)object).syncId == this.x) {
                object2 = this.b.get(this.U);
                if (object2 != null && !mp.h((RigTable)object2) && this.Z(minecraftClient, (Generic3x3ContainerScreenHandler)object, (RigTable)object2)) {
                    this.q = 0;
                    if (object2 == RigTable.BLACKJACK) {
                        CardEventLog.game((String)"Blackjack", (String)("Templates imported manually from " + this.U + " - registry now holds " + mt.z().countTemplates() + " cards"));
                    }
                } else {
                    --this.q;
                }
            }
        }
        object = String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + ";";
        for (Map.Entry entry : new LinkedHashMap<String, RigTable>(this.b).entrySet()) {
            BlockPos blockPos;
            String string = (String)entry.getKey();
            if (!string.startsWith((String)object) || (blockPos = this.m(string)) == null || entry.getValue() != RigTable.HIGHER_LOWER && entry.getValue() != RigTable.BLACKJACK && entry.getValue() != RigTable.BLACKJACK_FO && entry.getValue() != RigTable.BACCARAT_PLAYER && entry.getValue() != RigTable.BACCARAT_BANKER && entry.getValue() != RigTable.MEXICAN_JACK && entry.getValue() != RigTable.ODD_EVEN && !mp.h((RigTable)entry.getValue())) continue;
            this.N(minecraftClient, blockPos, minecraftClient.world.getBlockState(blockPos));
        }
    }

    private void r(MinecraftClient minecraftClient) {
        String string = minecraftClient.world.getRegistryKey().getValue().toString();
        if (!string.equals(this.j)) {
            this.o.clear();
            this.U();
            this.j = string;
        }
    }

    public void N(MinecraftClient minecraftClient, BlockPos blockPos, BlockState blockState) {
        boolean bl;
        if (minecraftClient == null || !minecraftClient.isOnThread() || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        this.r(minecraftClient);
        String string = this.m(minecraftClient, blockPos);
        RigTable rigTable = this.b.get(string);
        if (rigTable != RigTable.BLACKJACK && rigTable != RigTable.BLACKJACK_FO && rigTable != RigTable.HIGHER_LOWER && rigTable != RigTable.BACCARAT_PLAYER && rigTable != RigTable.BACCARAT_BANKER && rigTable != RigTable.MEXICAN_JACK && rigTable != RigTable.ODD_EVEN && !mp.h(rigTable)) {
            return;
        }
        boolean bl2 = bl = blockState.getBlock() instanceof DispenserBlock && this.z(blockState);
        if (!this.K(string, bl)) {
            return;
        }
        m7 m72 = m7.t();
        if (this.W || m72 == null) {
            return;
        }
        if (mp.h(rigTable)) {
            if (!m72.i() || !s.R().s) {
                return;
            }
            boolean bl3 = rigTable == RigTable.PAPER_HOST;
            CardEventLog.game((String)"Paper", (String)((bl3 ? "Host" : "Viewer") + " dispenser trigger detected at " + string));
            s.R().F(minecraftClient, bl3, blockPos);
            return;
        }
        if (rigTable == RigTable.BLACKJACK) {
            mt mt2 = mt.z();
            if (!mt2.e()) {
                mt2.l(string);
            }
            ly.P().X(minecraftClient, false);
            return;
        }
        if (rigTable == RigTable.BLACKJACK_FO) {
            mj.z().blockUpdate(blockPos, blockState);
            ly.P().X(minecraftClient, true);
            return;
        }
        if (rigTable == RigTable.BACCARAT_PLAYER || rigTable == RigTable.BACCARAT_BANKER) {
            mn mn2 = mn.g();
            if (!mn2.e()) {
                mn2.l(string);
            }
            ml.W().o(minecraftClient, mn2, rigTable == RigTable.BACCARAT_PLAYER ? ml.y.C : ml.y.W);
            return;
        }
        if (rigTable == RigTable.MEXICAN_JACK) {
            m3 m32 = m3.c();
            if (!m32.e()) {
                m32.l(string);
            }
            lh.S().w(minecraftClient, m32);
            return;
        }
        if (rigTable == RigTable.ODD_EVEN) {
            md.XL().Xq();
            return;
        }
        if (!m72.i() || !lm.o().G) {
            return;
        }
        mz mz2 = mz.Us();
        if (mz2.v()) {
            return;
        }
        mz2.l(string);
        mz2.C(minecraftClient);
    }

    public boolean p(RigTable rigTable) {
        return !this.W && !this.i(rigTable).isEmpty();
    }

    private boolean K(String string, boolean bl) {
        Boolean bl2 = this.o.put(string, bl);
        return bl && !Boolean.TRUE.equals(bl2);
    }

    /*
     * Unable to fully structure code
     */
    public String f(RigTable var1_1) {
        MinecraftClient var2_2 = MinecraftClient.getInstance();
        if (var2_2 == null || var2_2.world == null || var1_1 == null) {
            return null;
        }
        String var3_3 = String.valueOf(var2_2.world.getRegistryKey().getValue()) + ";";
        String var4_4 = null;
        Object var7_5;
        BlockHitResult var6_7;
        if (var2_2.player != null && (var7_5 = var2_2.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler) {
            Generic3x3ContainerScreenHandler var5_6 = (Generic3x3ContainerScreenHandler)var7_5;
            if (var5_6.syncId == this.x && this.b.get(this.U) == var1_1) {
                var4_4 = this.U;
            } else if ((var7_5 = var2_2.crosshairTarget) instanceof BlockHitResult && (var6_7 = (BlockHitResult)var7_5).getType() == HitResult.Type.BLOCK) {
                var4_4 = this.m(var2_2, var6_7.getBlockPos());
            }
        }
        return this.c(var1_1, var3_3, var2_2.player == null ? null : new Vec3d(var2_2.player.getX(), var2_2.player.getY(), var2_2.player.getZ()), var4_4);
    }

    String c(RigTable rigTable, String string, Vec3d vec3d, String string2) {
        String string3 = null;
        double d2 = Double.MAX_VALUE;
        for (Map.Entry<String, RigTable> entry : this.b.entrySet()) {
            double d3;
            BlockPos blockPos;
            if (entry.getValue() != rigTable || !entry.getKey().startsWith(string) || (blockPos = this.m(entry.getKey())) == null) continue;
            double d4 = d3 = vec3d == null ? 0.0 : vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos));
            if (entry.getKey().equals(string2) && d3 <= 64.0) {
                return string2;
            }
            if (string3 != null && !(d3 < d2)) continue;
            d2 = d3;
            string3 = entry.getKey();
        }
        return string3;
    }

    public BlockPos Q(String string) {
        return string == null ? null : this.m(string);
    }

    public boolean r(RigTable rigTable, double d2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || rigTable == null) {
            return false;
        }
        BlockPos blockPos = this.j(rigTable);
        if (blockPos == null) {
            return false;
        }
        double d3 = minecraftClient.player.squaredDistanceTo((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
        return d3 <= d2 * d2;
    }

    public void L(int n2) {
        mb mb2;
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        ScreenHandler screenHandler;
        MinecraftClient minecraftClient;
        block10: {
            block9: {
                minecraftClient = MinecraftClient.getInstance();
                if (minecraftClient == null || minecraftClient.player == null || n2 != this.x || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block9;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (generic3x3ContainerScreenHandler.syncId == n2) break block10;
            }
            return;
        }
        screenHandler = this.b.get(this.U);
        if (screenHandler == RigTable.FIFTY_FIFTY) {
            m2.S().t(minecraftClient, generic3x3ContainerScreenHandler, this.Q(this.U));
        }
        if ((mb2 = mb.b((RigTable)screenHandler)) != null) {
            mb2.v(minecraftClient, generic3x3ContainerScreenHandler, this.Q(this.U));
            return;
        }
        if (screenHandler == RigTable.FORTY_FIVE_TEN || screenHandler == RigTable.RUSSIAN) {
            this.Z(minecraftClient, generic3x3ContainerScreenHandler, (RigTable)screenHandler);
            return;
        }
        if (screenHandler == RigTable.ARROW) {
            m8.X().T(minecraftClient, generic3x3ContainerScreenHandler);
            return;
        }
        if (!mp.h((RigTable)screenHandler) || this.G == n2) {
            return;
        }
        this.G = n2;
        s.R().D(minecraftClient, generic3x3ContainerScreenHandler);
        if (this.Z(minecraftClient, generic3x3ContainerScreenHandler, (RigTable)screenHandler)) {
            CardEventLog.game((String)"Paper", (String)((screenHandler == RigTable.PAPER_HOST ? "Host" : "Viewer") + " templates refreshed from manually opened dispenser " + this.U));
        }
    }

    public void L(int n2, int n3) {
        m7 m72;
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        Object object;
        block5: {
            block4: {
                MinecraftClient minecraftClient = MinecraftClient.getInstance();
                if (minecraftClient == null || minecraftClient.player == null || n2 != this.x || n3 < 0 || n3 >= 9 || !((object = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block4;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)object;
                if (generic3x3ContainerScreenHandler.syncId == n2 && mp.h(this.t())) break block5;
            }
            return;
        }
        object = generic3x3ContainerScreenHandler.getSlot(n3).getStack();
        if (!((ItemStack)object).isEmpty() && s.R().l(this.t() == RigTable.PAPER_HOST, n3, (ItemStack)object) && (m72 = m7.t()) != null) {
            m72.save();
        }
    }

    private static boolean h(RigTable rigTable) {
        return rigTable == RigTable.PAPER_HOST || rigTable == RigTable.PAPER_VIEWER;
    }

    private void C(MinecraftClient minecraftClient, RigTable rigTable) {
        m7 m72 = m7.t();
        if (m72 == null || rigTable == null) {
            return;
        }
        if (!m72.i()) {
            return;
        }
        switch (rigTable) {
            case PAPER_HOST: 
            case PAPER_VIEWER: {
                m72.select(RigMode.PAPER);
                break;
            }
            case FORTY_FIVE_TEN: {
                m72.select(RigMode.FORTY_FIVE_TEN);
                break;
            }
            case FIFTY_FIFTY: {
                m72.select(RigMode.FIFTY_FIFTY);
                break;
            }
            case BLACKJACK: {
                m72.select(RigMode.BLACKJACK);
                break;
            }
            case BLACKJACK_FO: {
                m72.select(RigMode.BLACKJACK_FO);
                break;
            }
            case ODD_EVEN: {
                m72.select(RigMode.ODD_EVEN);
                break;
            }
            case HIGHER_LOWER: {
                m72.select(RigMode.HIGHER_LOWER);
                break;
            }
            case BACCARAT_PLAYER: 
            case BACCARAT_BANKER: {
                m72.select(RigMode.BACCARAT);
                break;
            }
            case MEXICAN_JACK: {
                m72.select(RigMode.MEXICAN_JACK);
                break;
            }
            case ARROW: {
                m72.select(RigMode.ARROW);
                break;
            }
            case HORSE_RACING: {
                m72.select(RigMode.HORSE_RACING);
                break;
            }
            case ARMOR_GAME: {
                m72.select(RigMode.ARMOR_GAME);
                break;
            }
            case RUSSIAN: {
                m72.select(RigMode.RUSSIAN);
            }
        }
    }

    private String f(MinecraftClient minecraftClient) {
        Object object;
        Object object2 = minecraftClient.crosshairTarget;
        if (object2 instanceof BlockHitResult) {
            object = (BlockHitResult)object2;
            object2 = this.m(minecraftClient, ((BlockHitResult)object).getBlockPos());
            if (minecraftClient.world.getBlockState(((BlockHitResult)object).getBlockPos()).getBlock() instanceof DispenserBlock) {
                return this.b.containsKey(object2) ? (String)object2 : null;
            }
        }
        if (this.V != null && this.b.containsKey(this.V)) {
            object = this.m(this.V);
            object2 = String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + ";";
            if (object != null && this.V.startsWith((String)object2) && minecraftClient.player.squaredDistanceTo((double)((Vec3i)object).getX() + 0.5, (double)((Vec3i)object).getY() + 0.5, (double)((Vec3i)object).getZ() + 0.5) <= 64.0) {
                return this.V;
            }
        }
        object = String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + ";";
        object2 = null;
        double d2 = 64.0;
        for (String string : this.b.keySet()) {
            double d3;
            BlockPos blockPos;
            if (!string.startsWith((String)object) || (blockPos = this.m(string)) == null || !((d3 = minecraftClient.player.squaredDistanceTo((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5)) < d2)) continue;
            d2 = d3;
            object2 = string;
        }
        return (String)object2;
    }

    private void L(MinecraftClient minecraftClient) {
        BlockHitResult blockHitResult;
        if (minecraftClient.currentScreen != null) {
            return;
        }
        Object object = minecraftClient.crosshairTarget;
        if (!(object instanceof BlockHitResult) || (blockHitResult = (BlockHitResult)object).getType() != HitResult.Type.BLOCK) {
            this.W = false;
            return;
        }
        object = minecraftClient.world.getBlockState(blockHitResult.getBlockPos()).getBlock();
        if (object instanceof NoteBlock) {
            this.P = true;
            this.W = false;
            return;
        }
        if (!(object instanceof DispenserBlock)) {
            this.W = false;
            return;
        }
        this.P = false;
        String string = this.m(minecraftClient, blockHitResult.getBlockPos());
        mj mj2 = mj.z();
        boolean bl = mj2.r() && mj2.G() && this.t() == RigTable.BLACKJACK_FO;
        boolean bl2 = this.W = !this.b.containsKey(string) && !bl;
        if (this.b.containsKey(string)) {
            this.V = string;
            if (!string.equals(this.U)) {
                this.U = string;
                this.x = -1;
                this.q = 0;
            }
        }
    }

    private boolean Z(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, RigTable rigTable) {
        int n2 = 0;
        switch (rigTable) {
            default: {
                throw new MatchException(null, null);
            }
            case PAPER_HOST: {
                int n3 = this.S(generic3x3ContainerScreenHandler, true);
                break;
            }
            case PAPER_VIEWER: {
                int n3 = this.S(generic3x3ContainerScreenHandler, false);
                break;
            }
            case FORTY_FIVE_TEN: {
                int n3 = this.A(generic3x3ContainerScreenHandler);
                break;
            }
            case BLACKJACK: {
                int n3 = this.c(generic3x3ContainerScreenHandler, mt.z(), new int[]{1, 3, 4, 5, 6, 7, 8, 9, 10});
                break;
            }
            case BLACKJACK_FO: {
                int n3;
                if (mj.z().hasImportedTemplates()) {
                    n3 = 0;
                    break;
                }
                n3 = this.c(generic3x3ContainerScreenHandler, mt.z(), new int[]{1, 3, 4, 5, 6, 7, 8, 9, 10});
                break;
            }
            case ODD_EVEN: {
                int n3 = this.j(generic3x3ContainerScreenHandler);
                break;
            }
            case HIGHER_LOWER: {
                int n3 = this.t(generic3x3ContainerScreenHandler, mz.Us(), 9);
                break;
            }
            case BACCARAT_PLAYER: 
            case BACCARAT_BANKER: {
                int n3 = this.t(generic3x3ContainerScreenHandler, mn.g(), 9);
                break;
            }
            case MEXICAN_JACK: {
                int n3 = this.c(generic3x3ContainerScreenHandler, m3.c(), new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9});
                break;
            }
            case RUSSIAN: {
                int n3 = this.C(generic3x3ContainerScreenHandler);
                break;
            }
            case ARROW: 
            case FIFTY_FIFTY: 
            case HORSE_RACING: 
            case ARMOR_GAME: {
                int n3 = n2 = 0;
            }
        }
        if (n2 <= 0) {
            return false;
        }
        m7 m72 = m7.t();
        if (m72 != null) {
            m72.save();
        }
        if (rigTable == RigTable.RUSSIAN) {
            lw lw2 = lw.n();
            CardEventLog.game((String)"Russian Roulette", (String)("Loaded dispenser: normal=" + new ItemStack(lw2.N).getName().getString() + ", trigger=" + new ItemStack(lw2.k).getName().getString()));
        }
        return true;
    }

    private int S(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, boolean bl) {
        Object[] objectArray = new ItemStack[9];
        Arrays.fill(objectArray, ItemStack.EMPTY);
        int n2 = 0;
        int n3 = 0;
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            if (!mp.m(slot2) || slot2.getIndex() < 0 || slot2.getIndex() > 8) continue;
            ItemStack itemStack = slot2.hasStack() ? slot2.getStack().copyWithCount(1) : ItemStack.EMPTY;
            objectArray[slot2.getIndex()] = itemStack;
            ++n2;
            if (itemStack.isEmpty()) continue;
            ++n3;
        }
        if (n2 < 9 || n3 <= 0) {
            return 0;
        }
        s s10 = s.R();
        boolean bl2 = false;
        for (int i2 = 0; i2 < objectArray.length; ++i2) {
            if (((ItemStack)objectArray[i2]).isEmpty() || !s10.l(bl, i2, (ItemStack)objectArray[i2])) continue;
            bl2 = true;
        }
        if (bl2) {
            BlacklistLog.info((String)"Rig", (String)"Paper: learned {} items from the {} table ({})", (Object[])new Object[]{n3, bl ? "host" : "viewer", s10.T() ? "shared by both tables" : "this table only"});
        }
        return bl2 ? n3 : 0;
    }

    private int A(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        return c.q().e(MinecraftClient.getInstance(), this.Q(this.U), generic3x3ContainerScreenHandler) ? 9 : 0;
    }

    private int t(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, mt mt2, int n2) {
        int n3 = 0;
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            if (!mp.m(slot2) || !slot2.hasStack() || !slot2.getStack().isOf(Items.FILLED_MAP)) continue;
            ItemStack itemStack = slot2.getStack();
            MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.MAP_ID);
            int n4 = mp.N(itemStack.getName().getString(), n2);
            if (n4 < 1 && slot2.getIndex() >= 0 && slot2.getIndex() < n2) {
                n4 = slot2.getIndex() + 1;
            }
            if (mapIdComponent == null || n4 < 1 || n4 > n2) continue;
            mt2.X(n4, mapIdComponent);
            if (mt2 instanceof mz) {
                String string = itemStack.getName().getString().replaceAll("[\\p{Cntrl}]", " ");
                CardEventLog.debug((String)("HigherLower Template import slot=" + slot2.getIndex() + " mapId=" + mapIdComponent.id() + " displayedName=" + string.substring(0, Math.min(string.length(), 120)) + " chosenValue=" + n4));
            }
            ++n3;
        }
        mt2.h(MinecraftClient.getInstance());
        return n3;
    }

    private int j(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        md md2 = md.XL();
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (i2 == 4) continue;
            Slot slot2 = null;
            for (Slot slot3 : generic3x3ContainerScreenHandler.slots) {
                if (!mp.m(slot3) || slot3.getIndex() != i2) continue;
                slot2 = slot3;
                break;
            }
            if (slot2 == null || !slot2.hasStack() || !slot2.getStack().isOf(Items.FILLED_MAP)) continue;
            MapIdComponent mapIdComponent = slot2.getStack().getComponents().get(DataComponentTypes.MAP_ID);
            int n3 = i2 + 1;
            if (mapIdComponent == null) continue;
            md2.X(n3, mapIdComponent);
            ++n2;
        }
        md2.h(MinecraftClient.getInstance());
        md2.U();
        md2.X7();
        return n2;
    }

    private int c(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, mt mt2, int[] nArray) {
        int n2 = 0;
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            MapIdComponent mapIdComponent;
            int n3;
            if (!mp.m(slot2) || !slot2.hasStack() || !slot2.getStack().isOf(Items.FILLED_MAP) || (n3 = slot2.getIndex()) < 0 || n3 >= nArray.length || (mapIdComponent = slot2.getStack().getComponents().get(DataComponentTypes.MAP_ID)) == null) continue;
            mt2.X(nArray[n3], mapIdComponent);
            ++n2;
        }
        mt2.h(MinecraftClient.getInstance());
        return n2;
    }

    private int C(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        return lw.n().u(MinecraftClient.getInstance(), this.Q(this.U), generic3x3ContainerScreenHandler) ? 9 : 0;
    }

    private static boolean m(Slot slot2) {
        return slot2 != null && !(slot2.inventory instanceof PlayerInventory);
    }

    private static int N(String string, int n2) {
        if (string == null) {
            return -1;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        if (string2.matches(".*\\b(ace|a)\\b.*")) {
            return 1;
        }
        if (string2.matches(".*\\b(jack|queen|king|j|q|k)\\b.*")) {
            return Math.min(10, n2);
        }
        Matcher matcher = Pattern.compile("(?<!\\d)(10|[1-9])(?!\\d)").matcher(string2);
        if (!matcher.find()) {
            return -1;
        }
        try {
            int n3 = Integer.parseInt(matcher.group(1));
            return n3 <= n2 ? n3 : -1;
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    private boolean z(BlockState blockState) {
        return blockState != null && blockState.contains(net.minecraft.state.property.Properties.TRIGGERED) && blockState.get(net.minecraft.state.property.Properties.TRIGGERED) != false;
    }

    public String m(MinecraftClient minecraftClient, BlockPos blockPos) {
        return String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + ";" + blockPos.getX() + ";" + blockPos.getY() + ";" + blockPos.getZ();
    }

    private BlockPos m(String string) {
        try {
            String[] stringArray = string.split(";");
            return stringArray.length == 4 ? new BlockPos(Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3])) : null;
        }
        catch (Exception exception) {
            return null;
        }
    }

    public BlockPos j(RigTable rigTable) {
        return this.Q(this.f(rigTable));
    }

    private void U() {
        if (mp.o() == null || !Files.exists(mp.o(), new LinkOption[0])) {
            return;
        }
        Properties properties = new Properties();
        try (BufferedReader bufferedReader = Files.newBufferedReader(mp.o());){
            properties.load(bufferedReader);
            LinkedHashMap<String, RigTable> linkedHashMap = new LinkedHashMap<String, RigTable>();
            for (String string : properties.stringPropertyNames()) {
                RigTable rigTable = RigTable.fromId((String)properties.getProperty(string));
                if (rigTable == null) continue;
                linkedHashMap.put(string, rigTable);
            }
            this.b.clear();
            this.b.putAll(linkedHashMap);
        }
        catch (Exception exception) {
            BlacklistLog.warn((String)"Rig", (String)"Could not load dispenser assignments from {}: {}", (Object[])new Object[]{mp.o(), exception.getMessage()});
        }
    }

    private boolean O() {
        if (mp.o() == null) {
            return false;
        }
        Properties properties = new Properties();
        for (Map.Entry<String, RigTable> object2 : this.b.entrySet()) {
            properties.setProperty(object2.getKey(), object2.getValue().id);
        }
        try {
            Object object;
            Files.createDirectories(mp.o().getParent(), new FileAttribute[0]);
            Path path = mp.o().resolveSibling(String.valueOf(mp.o().getFileName()) + ".tmp");
            try (FileChannel exception = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);){
                object = Channels.newOutputStream(exception);
                try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)object, StandardCharsets.ISO_8859_1);){
                    properties.store(outputStreamWriter, "Assigned casino game dispensers");
                    ((Writer)outputStreamWriter).flush();
                    exception.force(true);
                }
                finally {
                    if (object != null) {
                        ((OutputStream)object).close();
                    }
                }
            }
            try {
                Files.move(path, mp.o(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (Exception exception) {
                Files.move(path, mp.o(), StandardCopyOption.REPLACE_EXISTING);
            }
            Properties properties2 = new Properties();
            object = Files.newBufferedReader(mp.o());
            try {
                properties2.load((Reader)object);
            }
            finally {
                if (object != null) {
                    ((Reader)object).close();
                }
            }
            for (Map.Entry entry : this.b.entrySet()) {
                if (((RigTable)entry.getValue()).id.equalsIgnoreCase(properties2.getProperty((String)entry.getKey(), ""))) continue;
                throw new IOException("verification failed for " + (String)entry.getKey());
            }
            return true;
        }
        catch (Exception exception) {
            BlacklistLog.warn((String)"Rig", (String)"Could not save dispenser assignments to {}: {}", (Object[])new Object[]{mp.o(), exception.getMessage()});
            return false;
        }
    }

    public static final class z {
        private final boolean U;
        private final String S;

        public z(boolean bl, String string) {
            this.U = bl;
            this.S = string;
        }




        public boolean o() {
            return this.U;
        }

        public String t() {
            return this.S;
        }
    }
}

