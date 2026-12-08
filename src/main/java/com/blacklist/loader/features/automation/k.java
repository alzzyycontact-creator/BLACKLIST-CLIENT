/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.features.automation.m;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public final class k {
    public static final int F = 4000000;

    private k() {
    }

    public static String Q(String string) {
        return string + ".order.txt";
    }

    public static void B(Path path, String string, List<int[]> list) throws IOException {
        StringBuilder stringBuilder = new StringBuilder("# Blacklist build order for ").append(string).append(", ").append(list.size()).append(" cells in the order they were placed: x y z in the schematic's own coordinates\n");
        for (int[] nArray : list) {
            stringBuilder.append(nArray[0]).append(' ').append(nArray[1]).append(' ').append(nArray[2]).append('\n');
        }
        Files.createDirectories(path.toAbsolutePath().getParent(), new FileAttribute[0]);
        Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
        Files.writeString(path2, (CharSequence)stringBuilder, StandardCharsets.UTF_8, new OpenOption[0]);
        try {
            Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static List<int[]> H(Path path) throws IOException {
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return List.of();
        }
        return k.J(Files.readAllLines(path, StandardCharsets.UTF_8));
    }

    public static List<int[]> J(List<String> list) {
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        HashSet<Long> hashSet = new HashSet<Long>();
        for (String string : list) {
            String[] stringArray;
            String string2 = string.strip();
            if (string2.isEmpty() || string2.startsWith("#") || (stringArray = string2.toLowerCase(Locale.ROOT).split("\\s+")).length != 3) continue;
            try {
                int n2 = Integer.parseInt(stringArray[0]);
                int n3 = Integer.parseInt(stringArray[1]);
                int n4 = Integer.parseInt(stringArray[2]);
                if (hashSet.add(m.L(n2, n3, n4))) {
                    arrayList.add(new int[]{n2, n3, n4});
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            if (arrayList.size() < 4000000) continue;
            break;
        }
        return arrayList;
    }
}

