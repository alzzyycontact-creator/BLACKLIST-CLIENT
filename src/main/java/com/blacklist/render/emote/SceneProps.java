package com.blacklist.render.emote;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Authored, readable geometry for the ten Blacklist emote scenes (coordinates in blocks). */
public final class SceneProps {
    public static final Set<String> NAMES = Set.of("bl_throne", "cloud_sleep", "hover", "chill_bench", "bl_wings", "moon_seat", "desk_vibe", "portal_lean", "floating_crown", "campfire_rest");
    private static final int BLACK = 0xff1d1826, EDGE = 0xff4b365d, PURPLE = 0xff9d62db,
            LIGHT = 0xffeee9fa, GOLD = 0xffffc865, WOOD = 0xff835333, RED = 0xffe56a42;
    private SceneProps() {}

    public static boolean isScene(String name) { return name != null && NAMES.contains(name); }

    public static PropMesh.Data build(String name) {
        if (!isScene(name)) throw new IllegalArgumentException("Unknown scene prop " + name);
        Mesh m = new Mesh();
        switch (name) {
            case "bl_throne" -> {
                chair(m, BLACK, PURPLE);
                m.box(-.55,.70,.20,.55,2.15,.32, BLACK); // high back
                m.box(-.59,2.06,.18,.59,2.18,.35, PURPLE);
                m.box(-.58,.65,-.37,-.47,1.02,.25, EDGE); m.box(.47,.65,-.37,.58,1.02,.25, EDGE);
                // Pixel relief sampled from the bundled authentic BL logo alpha mask.
                logo(m, -.31, 1.79, .174, .62, .23);

            }
            case "cloud_sleep" -> {
                m.box(-.8,.42,-.42,.8,.58,.42,LIGHT);
                for (int i=0;i<7;i++) { double x = -.65 + i*.22; m.box(x,.52,-.34,x+.28,.72,.34, i%2==0?0xfff7f8ff:0xffd2dcf4); }
                m.box(-.6,.40,-.52,.48,.47,-.40,0xffa9bee5);
                sparkle(m,-.82,.75,.15,PURPLE); sparkle(m,.81,.38,.15,LIGHT);
            }
            case "hover" -> {
                ring(m,0,.12,0,.72,.035,PURPLE,32);
                for(int i=0;i<8;i++){ double a=i*Math.PI/4; sparkle(m,Math.cos(a)*.7,.24+(i%3)*.13,Math.sin(a)*.7, i%2==0?PURPLE:LIGHT); }
            }
            case "chill_bench" -> {
                m.box(-.82,.53,-.30,.82,.65,.27,WOOD); m.box(-.82,.98,.20,.82,1.09,.30,WOOD);
                m.box(-.70,.04,-.24,-.58,.55,.20,BLACK); m.box(.58,.04,-.24,.70,.55,.20,BLACK);
                m.box(-.70,.55,.20,-.59,1.00,.28,BLACK); m.box(.59,.55,.20,.70,1.00,.28,BLACK);
                for(int i=0;i<4;i++) m.box(-.76,.58,-.27+i*.14,.76,.66,-.23+i*.14,0xffb98455);
            }
            case "bl_wings" -> {
                m.box(-.12,.80,.16,.12,1.40,.29,BLACK);
                for(int side:new int[]{-1,1}) {
                    for(int i=0;i<5;i++) {
                        double x1=side*.12, x2=side*(.52+i*.13), y2=1.63-i*.20;
                        m.bar(x1,1.32,x2,y2,.10,.16,.27,i%2==0?PURPLE:0xff6c45a3);
                    }
                    sparkle(m,side*1.06,1.35,.22,LIGHT);
                }
            }
            case "moon_seat" -> {
                // Crescent of gold blocks, with an actual seat at its inner lower edge.
                for(int i=0;i<15;i++){double a=Math.toRadians(105+i*12); double x=Math.cos(a)*.65, y=1.02+Math.sin(a)*.65; m.box(x-.10,y-.10,.15,x+.10,y+.10,.36, GOLD);}
                m.box(-.30,.62,-.22,.48,.72,.22,GOLD); sparkle(m,.72,1.48,.1,LIGHT);
            }
            case "desk_vibe" -> {
                chair(m, BLACK, EDGE);
                m.box(-.75,.82,-.78,.75,.94,-.38,WOOD); m.box(-.65,.02,-.70,-.56,.82,-.60,BLACK); m.box(.56,.02,-.70,.65,.82,-.60,BLACK);
                m.box(-.34,.94,-.65,.34,1.30,-.61,BLACK); m.box(-.29,.99,-.66,.29,1.26,-.65,PURPLE);
                m.box(-.28,.96,-.48,.28,.98,-.39,0xffb2a0c7);
            }
            case "portal_lean" -> {
                for(int i=0;i<24;i++){double a=i*Math.PI*2/24, b=(i+1)*Math.PI*2/24; m.bar(Math.cos(a)*.72,1.05+Math.sin(a)*.95,Math.cos(b)*.72,1.05+Math.sin(b)*.95,.12,.31,.42,i%3==0?LIGHT:PURPLE);}
                m.box(-.55,.13,.36,.55,1.91,.39,0xff3f205e); sparkle(m,-.8,1.4,.1,LIGHT); sparkle(m,.8,.72,.1,PURPLE);
            }
            case "floating_crown" -> {
                ring(m,0,2.35,0,.31,.07,GOLD,16);
                for(int i=0;i<8;i++){double a=i*Math.PI/4; double x=Math.cos(a)*.29,z=Math.sin(a)*.29; m.box(x-.045,2.34,z-.045,x+.045,2.49+(i%2)*.08,z+.045,GOLD);}
                for(int i=0;i<5;i++){double a=i*Math.PI*2/5; sparkle(m,Math.cos(a)*.64,1.05+i*.12,Math.sin(a)*.55,PURPLE);}
            }
            case "campfire_rest" -> {
                m.box(-.42,.05,-.32,.42,.18,-.18,WOOD); m.box(-.32,.05,.12,.32,.18,.26,WOOD); m.box(-.14,.06,-.44,.14,.20,.40,0xffa46a40);
                for(int i=0;i<4;i++) {double x=(i-1.5)*.11; m.box(x-.05,.18,-.08,x+.05,.44+(i%2)*.14,.08,i%2==0?RED:GOLD);}
                for(int i=0;i<8;i++){double a=i*Math.PI/4; double x=Math.cos(a)*.48,z=Math.sin(a)*.48; m.box(x-.09,.02,z-.09,x+.09,.14,z+.09,0xff707078);}
                // Fire is to the side of the seated player.
                m.translate(0.72,0,0);
            }
        }
        return new PropMesh.Data(List.of(m.part(), new PropMesh.Part(new float[0], new int[0])));
    }
    private static void logo(Mesh m, double x, double y, double z, double width, double height) {
        String[] rows = {
            ".....###############.#######........", ".....#..............########........",
            "......#..............######.........", "......#....######....######.........",
            ".....#....#.....#...######..........", ".....#....######...#.#####..........",
            "....#.............#..#####..........", "....#.............#.#####...........",
            "...#....##....#....######...........", "...#....#.....#....#####............",
            "..#....#######.....#################", "..#...............#################.",
            ".#..............##################..", "################..###############..."};
        for (int row=0; row<rows.length; row++) for (int col=0; col<rows[row].length();) {
            if (rows[row].charAt(col) != '#') { col++; continue; }
            int end=col+1; while(end<rows[row].length() && rows[row].charAt(end)=='#') end++;
            m.box(x+width*col/36, y+height*(13-row)/14, z, x+width*end/36, y+height*(14-row)/14, z+.006, LIGHT);
            col=end;
        }
    }
    private static void chair(Mesh m,int base,int accent) {
        m.box(-.42,.55,-.31,.42,.68,.26,base); m.box(-.36,.64,-.27,.36,.70,.20,accent);
        for(int x:new int[]{-1,1}) for(int z:new int[]{-1,1}) m.box(x*.34-.055,.03,z*.23-.055,x*.34+.055,.55,z*.23+.055,base);
    }
    private static void ring(Mesh m,double cx,double y,double cz,double radius,double w,int c,int n) {
        for(int i=0;i<n;i++){double a=i*Math.PI*2/n; double x=cx+Math.cos(a)*radius,z=cz+Math.sin(a)*radius; m.box(x-w,y-w,z-w,x+w,y+w,z+w,c);}
    }
    private static void sparkle(Mesh m,double x,double y,double z,int color) {
        m.box(x-.025,y-.085,z-.025,x+.025,y+.085,z+.025,color); m.box(x-.075,y-.025,z-.025,x+.075,y+.025,z+.025,color);
    }
    private static final class Mesh {
        final ArrayList<Float> v=new ArrayList<>(); final ArrayList<Integer> c=new ArrayList<>();
        void translate(double x,double y,double z){for(int i=0;i<v.size();i+=5){v.set(i,v.get(i)+(float)x);v.set(i+1,v.get(i+1)+(float)y);v.set(i+2,v.get(i+2)+(float)z);}}
        void box(double x,double y,double z,double X,double Y,double Z,int color){
            prism(new double[][]{{x,y},{X,y},{X,Y},{x,Y}},z,Z,color);
        }
        void bar(double x,double y,double X,double Y,double width,double z,double Z,int color){
            double dx=X-x,dy=Y-y, len=Math.hypot(dx,dy); if(len<1e-6)return; double a=-dy/len*width/2,b=dx/len*width/2;
            prism(new double[][]{{x+a,y+b},{x-a,y-b},{X-a,Y-b},{X+a,Y+b}},z,Z,color);
        }
        void prism(double[][] p,double z,double Z,int color){
            quad(p[0],p[3],p[2],p[1],z,z,z,z,color);
            quad(p[0],p[1],p[2],p[3],Z,Z,Z,Z,color);
            for(int i=0;i<4;i++){int j=(i+1)%4; quad(p[i],p[j],p[j],p[i],z,z,Z,Z,color);}
        }
        void quad(double[] a,double[] b,double[] d,double[] e,double za,double zb,double zd,double ze,int color){
            point(a,za,color);point(b,zb,color);point(d,zd,color); point(a,za,color);point(d,zd,color);point(e,ze,color);
        }
        void point(double[] p,double z,int color){v.add((float)p[0]);v.add((float)p[1]);v.add((float)z);v.add(.5f);v.add(.5f);c.add(color);}
        PropMesh.Part part(){float[] f=new float[v.size()];int[] colors=new int[c.size()];for(int i=0;i<f.length;i++)f[i]=v.get(i);for(int i=0;i<colors.length;i++)colors[i]=c.get(i);return new PropMesh.Part(f,colors);}
    }
}
