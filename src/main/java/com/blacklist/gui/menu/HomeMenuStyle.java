package com.blacklist.gui.menu;

import com.blacklist.render.*;
import net.minecraft.client.gui.DrawContext;

/** Screenshot-reference home controls, using the existing native button input. */
public final class HomeMenuStyle {
    private HomeMenuStyle() { }
    public static void action(DrawContext ctx, int x, int y, int w, int h, String label, String icon, double hover, boolean accent, double opacity) {
        int rim = ColorUtil.alpha(accent ? 0xFF796293 : 0xFF515158, opacity * (.55 + .4 * hover));
        GlassUi.round(ctx, x, y, w, h, 6, ColorUtil.alpha(accent ? 0xD52F2B38 : 0xB51C1C20, opacity));
        RoundedUi.rim(ctx, x, y, w, h, 6, rim, ColorUtil.alpha(0xFF25242C, opacity));
        if (accent) Render2D.rect(ctx, x + 16, y + h - 1, w - 32, 1, ColorUtil.alpha(0xFFAA6DEF, opacity * (.4 + .4 * hover)));
        int ink = ColorUtil.alpha(accent ? 0xFFC497FF : 0xFFC3C0CD, opacity);
        if (icon.equals("box") || icon.equals("servers") || icon.equals("crown")) glyph(ctx, x + 11, y + (h - 14) / 2, icon, ink);
        else UiIcons.draw(ctx, UiIcons.named(icon), x + 10, y + (h - 14) / 2, 14, ink);
        FontManager.uiDraw(ctx, FontManager.uiEllipsis(label, w - 38, FontManager.Role.MODULE), x + 34, y + (h - 10) / 2, ColorUtil.alpha(0xFFF3F0F8, opacity), FontManager.Role.MODULE);
    }
    private static void line(DrawContext c, float x, float y, float a, float b, int ink) { Render2D.line(c, x, y, a, b, 1.1f, ink); }
    private static void glyph(DrawContext c, int x, int y, String kind, int ink) {
        if (kind.equals("box")) {
            line(c,x+7,y,x+13,y+4,ink);line(c,x+13,y+4,x+13,y+11,ink);line(c,x+13,y+11,x+7,y+15,ink);
            line(c,x+7,y+15,x+1,y+11,ink);line(c,x+1,y+11,x+1,y+4,ink);line(c,x+1,y+4,x+7,y,ink);
            line(c,x+1,y+4,x+7,y+8,ink);line(c,x+7,y+8,x+13,y+4,ink);line(c,x+7,y+8,x+7,y+15,ink);
        } else if (kind.equals("servers")) {
            for(int row=0;row<2;row++) { RoundedUi.rim(c,x,y+row*8,14,5,2,ink,ink); Render2D.rect(c,x+3,y+row*8+2,2,1,ink); }
        } else {
            line(c,x,y+3,x+3,y+11,ink);line(c,x+3,y+11,x+12,y+11,ink);line(c,x+12,y+11,x+15,y+3,ink);
            line(c,x+15,y+3,x+10,y+6,ink);line(c,x+10,y+6,x+7,y,ink);line(c,x+7,y,x+5,y+6,ink);line(c,x+5,y+6,x,y+3,ink);
            line(c,x+3,y+14,x+12,y+14,ink);
        }
    }
    public static void account(DrawContext c,int x,int y,int w,int h,String name,double hover,double opacity) {
        GlassUi.round(c,x,y,w,h,6,ColorUtil.alpha(0xDD26252D,opacity));
        RoundedUi.rim(c,x,y,w,h,6,ColorUtil.alpha(0xFF64606D,opacity),ColorUtil.alpha(0xFF37343F,opacity));
        FontManager.uiDraw(c,FontManager.uiEllipsis(name,w-26,FontManager.Role.BODY),x+8,y+(h-10)/2,ColorUtil.alpha(0xFFF0EDF5,opacity),FontManager.Role.BODY);
        UiIcons.draw(c,UiIcons.named("chevron-down"),x+w-16,y+(h-9)/2,9,ColorUtil.alpha(0xFFC3BBCE,opacity));
    }
    public static void platform(DrawContext c,float x,int floor,float radius,double opacity) {
        c.getMatrices().pushMatrix();
        try {
            c.getMatrices().translate(x,floor+3);
            c.getMatrices().scale(1,.20f);
            float w=radius*2;
            RoundedUi.round(c,-radius,8,w, radius*1.2f,radius*.6f,ColorUtil.alpha(0xFF14131B,opacity));
            RoundedUi.round(c,-radius,-radius*.6f,w,radius*1.2f,radius*.6f,ColorUtil.alpha(0xFF33303D,opacity));
            RoundedUi.rim(c,-radius,-radius*.6f,w,radius*1.2f,radius*.6f,ColorUtil.alpha(0xFFBC86FA,opacity),ColorUtil.alpha(0xFF6C4B8B,opacity));
            RoundedUi.rim(c,-radius+4,-radius*.6f+4,w-8,radius*1.2f-8,radius*.6f,ColorUtil.alpha(0xFF8D62B5,opacity*.6),ColorUtil.alpha(0xFF302A3B,opacity));
        } finally { c.getMatrices().popMatrix(); }
    }
}
