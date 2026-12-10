/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.Boolean;
import java.lang.CharSequence;
import java.lang.Double;
import java.lang.Float;
import java.lang.Math;
import java.lang.Number;
import java.lang.Object;
import java.lang.String;
import java.lang.StringBuilder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import net.nobleclient.upstream.uhc.UhcBotMod;

public class FightLog {
    private BufferedWriter out;
    public int round;

    public FightLog(Path dir, String name) {
        try {
            Files.createDirectories((Path)dir, (FileAttribute[])new FileAttribute[0]);
            String string = name;
            this.out = Files.newBufferedWriter((Path)dir.resolve(string + ".jsonl"), (Charset)StandardCharsets.UTF_8, (OpenOption[])new OpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.APPEND});
        }
        catch (IOException e) {
            UhcBotMod.LOG.warn("Cannot open log: {}", (Object)e.toString());
        }
    }

    public void log(int tick, String ev, Object ... fields) {
        this.write(tick, ev, false, fields);
    }

    public void logExact(int tick, String ev, Object ... fields) {
        this.write(tick, ev, true, fields);
    }

    private void write(int tick, String ev, boolean exact, Object ... fields) {
        if (this.out == null) {
            return;
        }
        StringBuilder sb = new StringBuilder(96);
        sb.append("{\"t\":").append(tick).append(",\"r\":").append(this.round).append(",\"ev\":\"").append(ev).append('\"');
        int i = 0;
        while (i + 1 < fields.length) {
            sb.append(",\"").append(fields[i]).append("\":");
            FightLog.append(sb, fields[i + 1], exact);
            i += 2;
        }
        sb.append("}\n");
        try {
            this.out.write(sb.toString());
        }
        catch (IOException e) {
            this.out = null;
        }
    }

    private static void append(StringBuilder sb, Object v, boolean exact) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof Double || v instanceof Float) {
            double d = ((Number)v).doubleValue();
            if (!Double.isFinite((double)d)) {
                sb.append("null");
            } else if (exact) {
                sb.append(d);
            } else {
                sb.append((double)Math.round((double)(d * 1000.0)) / 1000.0);
            }
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v);
        } else {
            sb.append('\"').append(v.toString().replace((CharSequence)"\\", (CharSequence)"\\\\").replace((CharSequence)"\"", (CharSequence)"\\\"")).append('\"');
        }
    }

    public void flush() {
        try {
            if (this.out != null) {
                this.out.flush();
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public void close() {
        try {
            if (this.out != null) {
                this.out.close();
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
        this.out = null;
    }
}
