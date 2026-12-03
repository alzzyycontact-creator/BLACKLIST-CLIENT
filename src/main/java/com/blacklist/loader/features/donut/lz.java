/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.HashSet;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.PlainTextContent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;

final class lz {
    private static final Pattern u = Pattern.compile("\\$(?:[0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)(?:\\.[0-9]+)?[kKmMbB]?(?![\\w.,])");
    private static final Pattern d = Pattern.compile("Worth: " + u.pattern());
    private static final Pattern T = Pattern.compile("~" + u.pattern().replace("\\$", "\\$ "));

    lz() {
    }

    static boolean h(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack.isEmpty() || itemStack2.isEmpty() || !itemStack.isOf(Items.field_8204) || !itemStack2.isOf(Items.field_8204) || itemStack.get(DataComponentTypes.field_49646) == null || !Objects.equals(itemStack.get(DataComponentTypes.field_49646), itemStack2.get(DataComponentTypes.field_49646))) {
            return false;
        }
        return lz.y(itemStack, itemStack2);
    }

    static boolean y(ItemStack itemStack, ItemStack itemStack2) {
        ComponentType<?> componentType;
        if (itemStack.isEmpty() || itemStack2.isEmpty() || itemStack.getItem() != itemStack2.getItem()) {
            return false;
        }
        HashSet hashSet = new HashSet(itemStack.getComponents().getTypes());
        hashSet.addAll(itemStack2.getComponents().getTypes());
        for (ComponentType<?> componentType : hashSet) {
            if (componentType == DataComponentTypes.field_49632 || Objects.equals(itemStack.getComponents().get(componentType), itemStack2.getComponents().get(componentType))) continue;
            return false;
        }
        LoreComponent loreComponent = itemStack.get(DataComponentTypes.field_49632);
        componentType = itemStack2.get(DataComponentTypes.field_49632);
        if (loreComponent == null || componentType == null || loreComponent.comp_2400().equals(((LoreComponent)((Object)componentType)).comp_2400()) || loreComponent.comp_2400().size() != ((LoreComponent)((Object)componentType)).comp_2400().size() || loreComponent.comp_2400().size() > 32 || loreComponent.comp_2401().size() != loreComponent.comp_2400().size() || ((LoreComponent)((Object)componentType)).comp_2401().size() != ((LoreComponent)((Object)componentType)).comp_2400().size()) {
            return false;
        }
        for (int i2 = 0; i2 < loreComponent.comp_2400().size(); ++i2) {
            if (lz.H(loreComponent.comp_2400().get(i2), ((LoreComponent)((Object)componentType)).comp_2400().get(i2)) && lz.H(loreComponent.comp_2401().get(i2), ((LoreComponent)((Object)componentType)).comp_2401().get(i2))) continue;
            return false;
        }
        return true;
    }

    static boolean H(Text text, Text text2) {
        if (text.equals(text2)) {
            return true;
        }
        String string = text.getString();
        String string2 = text2.getString();
        return string.length() <= 512 && string2.length() <= 512 && (d.matcher(string).matches() && d.matcher(string2).matches() || T.matcher(string).matches() && T.matcher(string2).matches()) && lz.j(text, text2, 0, false);
    }

    private static boolean j(Text text, Text text2, int n2, boolean bl) {
        boolean bl2;
        Object object;
        block7: {
            PlainTextContent.Literal literal;
            TextContent textContent;
            block9: {
                block8: {
                    if (text.equals(text2)) {
                        return true;
                    }
                    if (n2 > 16 || !text.getStyle().equals(text2.getStyle()) || text.getSiblings().size() != text2.getSiblings().size() || text.getSiblings().size() > 32) {
                        return false;
                    }
                    if (text.getContent().equals(text2.getContent())) break block7;
                    textContent = text.getContent();
                    if (!(textContent instanceof PlainTextContent.Literal)) break block8;
                    literal = (PlainTextContent.Literal)textContent;
                    textContent = text2.getContent();
                    if (textContent instanceof PlainTextContent.Literal) break block9;
                }
                return false;
            }
            object = (PlainTextContent.Literal)textContent;
            boolean bl3 = bl2 = bl && u.matcher("$" + literal.string()).matches() && u.matcher("$" + ((PlainTextContent.Literal)object).string()).matches();
            if (!bl2 && !lz.z(literal.string(), ((PlainTextContent.Literal)object).string())) {
                return false;
            }
        }
        for (int i2 = 0; i2 < text.getSiblings().size(); ++i2) {
            PlainTextContent.Literal literal2;
            TextContent textContent2;
            object = i2 == 0 ? null : text.getSiblings().get(i2 - 1);
            boolean bl4 = bl2 = object != null && object.getSiblings().isEmpty() && (textContent2 = object.getContent()) instanceof PlainTextContent.Literal && ((literal2 = (PlainTextContent.Literal)textContent2).string().equals("$") || literal2.string().equals("$ ")) && object.equals(text2.getSiblings().get(i2 - 1));
            if (lz.j(text.getSiblings().get(i2), text2.getSiblings().get(i2), n2 + 1, bl2)) continue;
            return false;
        }
        return true;
    }

    private static boolean z(String string, String string2) {
        if (string.length() > 512 || string2.length() > 512) {
            return false;
        }
        Matcher matcher = u.matcher(string);
        Matcher matcher2 = u.matcher(string2);
        int n2 = 0;
        int n3 = 0;
        boolean bl = false;
        while (matcher.find()) {
            if (!matcher2.find() || !string.substring(n2, matcher.start()).equals(string2.substring(n3, matcher2.start()))) {
                return false;
            }
            if (!matcher.group().equals(matcher2.group())) {
                bl = true;
            }
            n2 = matcher.end();
            n3 = matcher2.end();
        }
        return bl && !matcher2.find() && string.substring(n2).equals(string2.substring(n3));
    }

    static String d(ItemStack itemStack) {
        LoreComponent loreComponent = itemStack.get(DataComponentTypes.field_49632);
        if (loreComponent == null) {
            return "absent";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Text text : loreComponent.comp_2400().stream().limit(8L).toList()) {
            String string = text.toString().replace('\n', ' ').replace('\r', ' ');
            stringBuilder.append('[').append(string, 0, Math.min(string.length(), 256)).append(']');
        }
        return "lines=" + loreComponent.comp_2400().size() + String.valueOf(stringBuilder);
    }
}

