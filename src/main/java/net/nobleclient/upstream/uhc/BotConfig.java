/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.Boolean;
import java.lang.CharSequence;
import java.lang.Double;
import java.lang.IllegalArgumentException;
import java.lang.Math;
import java.lang.NumberFormatException;
import java.lang.Object;
import java.lang.ReflectiveOperationException;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.System;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.nobleclient.upstream.uhc.HeuristicPolicy;
import net.nobleclient.upstream.uhc.Skill;
import net.nobleclient.upstream.uhc.Style;
import net.nobleclient.upstream.uhc.UhcBotMod;
import org.lwjgl.glfw.GLFW;

public class BotConfig {
    public static final Map<String, String> TRICKS = new LinkedHashMap();
    private Path file;
    public final Set<String> allies = new LinkedHashSet();
    public Skill skill;
    public Style style;
    public boolean enabled;
    public double[] center;
    public int toggleKey;
    public int skillKey;
    public int styleKey;
    public int menuKey;
    public String toggleKeyName;
    public String skillKeyName;
    public String styleKeyName;
    public String menuKeyName;
    public String logDir;
    public String paramsFile;
    public final Map<String, String> tricks = new LinkedHashMap();

    public static BotConfig load(Path gameDir) {
        Path file;
        Properties props;
        block10: {
            props = new Properties();
            file = gameDir.resolve("config").resolve("nobleclient-uhc.properties");
            try {
                if (!Files.exists((Path)file, (LinkOption[])new LinkOption[0])) break block10;
                try (BufferedReader r = Files.newBufferedReader((Path)file, (Charset)StandardCharsets.UTF_8);){
                    props.load((Reader)r);
                }
            }
            catch (IOException | IllegalArgumentException e) {
                UhcBotMod.LOG.warn("Cannot read config, using defaults: {}", (Object)e.toString());
                props.clear();
            }
        }
        BotConfig c = new BotConfig();
        c.file = file;
        c.setAllies(BotConfig.get(props, "allies", ""));
        c.skill = Skill.parse(BotConfig.get(props, "skill", "pro"));
        c.style = Style.parse(BotConfig.get(props, "style", "balanced"));
        c.enabled = Boolean.parseBoolean((String)BotConfig.get(props, "enabled", "true"));
        c.setCenter(BotConfig.get(props, "center", "0,0"));
        c.toggleKeyName = BotConfig.get(props, "toggleKey", "K");
        c.skillKeyName = BotConfig.get(props, "skillKey", "J");
        c.styleKeyName = BotConfig.get(props, "styleKey", "H");
        c.menuKeyName = BotConfig.get(props, "menuKey", "RIGHT_SHIFT");
        c.toggleKey = BotConfig.keyCode(c.toggleKeyName, 75);
        c.skillKey = BotConfig.keyCode(c.skillKeyName, 74);
        c.styleKey = BotConfig.keyCode(c.styleKeyName, 72);
        c.menuKey = BotConfig.keyCode(c.menuKeyName, 344);
        c.logDir = BotConfig.get(props, "logDir", "");
        c.paramsFile = BotConfig.get(props, "params", "");
        Iterator iterator = TRICKS.keySet().iterator();
        while (iterator.hasNext()) {
            String t;
            String string = t = (String)iterator.next();
            String v = BotConfig.get(props, "trick." + string, "auto").toLowerCase(Locale.ROOT);
            c.tricks.put((Object)t, (Object)(v.equals((Object)"on") || v.equals((Object)"off") ? v : "auto"));
        }
        if (!Files.exists((Path)file, (LinkOption[])new LinkOption[0])) {
            c.save();
        }
        return c;
    }

    public void setAllies(String list) {
        this.allies.clear();
        for (String a : list.split(",")) {
            if (a.isBlank()) continue;
            this.allies.add((Object)a.trim().toLowerCase(Locale.ROOT));
        }
    }

    public void setCenter(String xz) {
        this.center = null;
        try {
            if (xz.contains((CharSequence)",")) {
                String[] p = xz.split(",");
                this.center = new double[]{Double.parseDouble((String)p[0].trim()), Double.parseDouble((String)p[1].trim())};
            }
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }

    public String centerText() {
        String string;
        if (this.center == null) {
            string = "";
        } else {
            String string2 = BotConfig.fmt(this.center[1]);
            String string3 = BotConfig.fmt(this.center[0]);
            string = string3 + "," + string2;
        }
        return string;
    }

    private static String fmt(double d) {
        return d == Math.rint((double)d) ? String.valueOf((long)((long)d)) : String.valueOf((double)d);
    }

    public void applyTricks(HeuristicPolicy.Params p) {
        for (Map.Entry e : this.tricks.entrySet()) {
            if (((String)e.getValue()).equals((Object)"auto")) continue;
            try {
                Field f = HeuristicPolicy.Params.class.getField((String)e.getKey());
                f.setBoolean((Object)p, ((String)e.getValue()).equals((Object)"on"));
            }
            catch (ReflectiveOperationException reflectiveOperationException) {}
        }
    }

    public void save() {
        StringBuilder sb = new StringBuilder();
        sb.append("# UHC Bot settings (also editable in game: ").append(this.menuKeyName).append(")\n");
        sb.append("# Player names the bot never attacks (comma separated)\n");
        sb.append("allies=").append(BotConfig.esc(String.join((CharSequence)",", this.allies))).append('\n');
        sb.append("# How good the bot is: noob, average, good, pro\n");
        sb.append("skill=").append(this.skill.label()).append('\n');
        sb.append("# How it plays: balanced, aggressive, defensive, archer, trapper\n");
        sb.append("style=").append(this.style.label()).append('\n');
        sb.append("# Start fighting as soon as you join a world\n");
        sb.append("enabled=").append(this.enabled).append('\n');
        sb.append("# Walk to this x,z when nobody is around, e.g. 0,0 (empty = stay)\n");
        sb.append("center=").append(this.centerText()).append('\n');
        sb.append("# Keys (GLFW names like K, J, H, F8, RIGHT_SHIFT)\n");
        sb.append("toggleKey=").append(this.toggleKeyName).append('\n');
        sb.append("skillKey=").append(this.skillKeyName).append('\n');
        sb.append("styleKey=").append(this.styleKeyName).append('\n');
        sb.append("menuKey=").append(this.menuKeyName).append('\n');
        sb.append("# Tricks: auto = what the skill knows, on = always, off = never\n");
        for (Map.Entry e : this.tricks.entrySet()) {
            sb.append("trick.").append((String)e.getKey()).append('=').append((String)e.getValue()).append('\n');
        }
        sb.append("# Folder for the fight logs (empty = .minecraft/nobleclient-uhc-logs/<date>)\n");
        sb.append("logDir=").append(BotConfig.esc(this.logDir)).append('\n');
        sb.append("# JSON file with tuned strategy values, e.g. from the trainer (empty = built-in values)\n");
        sb.append("params=").append(BotConfig.esc(this.paramsFile)).append('\n');
        try {
            Files.createDirectories((Path)this.file.getParent(), (FileAttribute[])new FileAttribute[0]);
            Files.writeString((Path)this.file, (CharSequence)sb.toString(), (Charset)StandardCharsets.UTF_8, (OpenOption[])new OpenOption[0]);
        }
        catch (IOException e) {
            UhcBotMod.LOG.warn("Cannot save config: {}", (Object)e.toString());
        }
    }

    private static String esc(String v) {
        return v.replace('\\', '/');
    }

    private static String get(Properties props, String key, String def) {
        String string = key;
        String sys = System.getProperty((String)("nobleclient.uhc." + string));
        if (sys != null) {
            return sys;
        }
        return props.getProperty(key, def).trim();
    }

    private static int keyCode(String name, int def) {
        try {
            String string = name.toUpperCase(Locale.ROOT);
            return GLFW.class.getField("GLFW_KEY_" + string).getInt(null);
        }
        catch (ReflectiveOperationException e) {
            return def;
        }
    }

    static {
        TRICKS.put((Object)"useBow", (Object)"Bow");
        TRICKS.put((Object)"useCrossbow", (Object)"Crossbow");
        TRICKS.put((Object)"jumpReset", (Object)"Jump reset");
        TRICKS.put((Object)"useLava", (Object)"Lava");
        TRICKS.put((Object)"pickupLava", (Object)"Pick up lava");
        TRICKS.put((Object)"useWater", (Object)"Water (fire/webs)");
        TRICKS.put((Object)"useWeb", (Object)"Cobwebs");
        TRICKS.put((Object)"doubleWeb", (Object)"Double cobweb");
        TRICKS.put((Object)"useDrain", (Object)"Steal water");
        TRICKS.put((Object)"breakWebs", (Object)"Cut webs (sword)");
        TRICKS.put((Object)"useShield", (Object)"Shield");
        TRICKS.put((Object)"useAxe", (Object)"Axe vs shield");
        TRICKS.put((Object)"useTower", (Object)"Tower heal");
        TRICKS.put((Object)"fastHeal", (Object)"Golden heads in fight");
    }
}
