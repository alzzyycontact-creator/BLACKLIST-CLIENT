package com.blacklist.render.vamp;

import com.blacklist.module.Module;
import com.blacklist.module.Category;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.*;
import com.blacklist.render.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/** Owner-supplied Vamp visual renderers, adapted to native BlackList modules/profiles.
 * There is one registry entry per feature: existing Wings/JumpFX/etc own the extra options.
 * Default backends remain Classic, preserving the look of old configurations.
 */
public final class ExpandedVisuals {
    private record Binding(Module host, VisualModule visual, BooleanSupplier selected, Map<String,Setting<?>> settings) {
        boolean active() { return host.isRuntimeActive() && selected.getAsBoolean(); }
        void pull() {
            for (var e : settings.entrySet()) {
                VSetting v=visual.settings.get(e.getKey()); Object value=e.getValue().getValue();
                if (value instanceof Boolean b) v.value=b?1:0;
                else if (value instanceof Number n) v.value=n.doubleValue();
                else if (e.getValue() instanceof ModeSetting m) v.value=m.getModes().indexOf(value);
            }
            if (host.getName().equals("Wings")) {
                String style=(String)find(host,"Style").getValue();
                visual.settings.get("Style").value=List.of("Angel","Demon","Energy").indexOf(style);
                visual.settings.get("Self").value=(Boolean)find(host,"Self").getValue()?1:0;
                visual.settings.get("Others").value=1; // filtered per wearer, including friends/elytra
                visual.settings.get("Size").value=((Number)find(host,"Size").getValue()).doubleValue();
            }
            Setting<?> cm=find(host,"Expanded Color Mode"), color=find(host,"Expanded Color");
            if(cm!=null) { visual.colorMode=cm.getValue().equals("Rainbow")?2:cm.getValue().equals("Custom")?0:1;visual.customRgb=(Integer)color.getValue()&0xFFFFFF; }
        }
    }
    private static final List<Binding> BINDINGS=new ArrayList<>();
    private static final Map<Module,Map<String,Setting<?>>> SETTING_INDEX=new IdentityHashMap<>();
    private static final Map<String,String> HOSTS=Map.of("Wings","Wings","Shockwave","JumpFX","China Hat","ChinaHat","Block Overlay","Block Overlay","Hit Particles","HitFX","Kill Effects","Finisher","Trails","Player Trail","Target Reticle","TargetAura");
    private static Object world;
    private static float partial;
    private static final Set<VisualModule> running=new HashSet<>();
    private static int generation=-1;
    private static final Set<VisualModule> reviewed=new HashSet<>();
    private ExpandedVisuals() { }
    public static Setting<?> find(Module host,String name) {
        if (host == null) return null;
        Map<String,Setting<?>> index = SETTING_INDEX.computeIfAbsent(host, key -> new HashMap<>());
        Setting<?> setting = index.get(name);
        if (setting != null) return setting;
        // Settings are appended during install; do not cache misses.
        for (Setting<?> candidate : host.getSettings()) if (candidate.getName().equals(name)) {
            index.put(name, candidate); return candidate;
        }
        return null;
    }
    public static void install(List<Module> hosts, Consumer<Module> register) {
        BINDINGS.clear();
        SETTING_INDEX.clear();
        for (VisualModule visual:Modules.ALL) {
            String hostName=HOSTS.get(visual.name);
            Module host=hostName==null?null:hosts.stream().filter(m->m.getName().replace(" ","").equals(hostName.replace(" ",""))).findFirst().orElse(null);
            if(hostName!=null && host==null) throw new IllegalStateException("Missing visual host "+hostName);
            boolean existing=host!=null;
            if(!existing) { host=new VisualEntry(visual.name,visual.description);register.accept(host); }
            BooleanSupplier selected=()->true;
            if(existing && visual.name.equals("Wings")) {
                ModeSetting style=(ModeSetting)find(host,"Style");
                List<String> modes=new ArrayList<>(style.getModes());modes.addAll(List.of("Angel","Demon","Energy"));style.replaceModes(modes);
                selected=()->List.of("Angel","Demon","Energy").contains(style.getValue());
            } else if(existing) {
                List<Setting<?>> classic=List.copyOf(host.getSettings());
                ModeSetting backend=host.addSetting(new ModeSetting("Visual Source","Classic retains the previous design; Expanded uses the supplied visual renderer","Classic","Classic","Expanded"));
                selected=()->backend.is("Expanded");
                for(Setting<?> old:classic) if(old!=host.keybindMode()) old.visibleAlsoWhen(()->!backend.is("Expanded"));
            }
            BooleanSupplier on=selected;
            Map<String,Setting<?>> settings=new LinkedHashMap<>();
            for (VSetting v:visual.settings.values()) {
                if(visual.name.equals("Wings") && List.of("Self","Others","Style","Size").contains(v.name))continue;
                String name=(existing?"Expanded ":"")+v.name;Setting<?> s;
                if(v.options!=null) s=new ModeSetting(name,visual.description,v.options[(int)v.value],v.options);
                else if(v.toggle) s=new BooleanSetting(name,visual.description,v.on());
                else s=new NumberSetting(name,visual.description,v.value,v.min,v.max,v.step);
                s.visibleWhen(()-> {
                    if(!on.getAsBoolean())return false;
                    if(v.requires==null)return true;
                    Setting<?> dep=settings.get(v.requires);if(dep==null)return true;
                    if(!dep.isVisible())return false;
                    if(dep instanceof BooleanSetting b)return v.requiresValue==0?!b.getValue():b.getValue();
                    if(dep instanceof ModeSetting m)return v.requiresValue<0 || m.getModes().indexOf(m.getValue())==v.requiresValue;
                    return true;
                });
                host.addSetting(s);settings.put(v.name,s);
            }
            if(visual.hasColor()) {
                ModeSetting mode=host.addSetting(new ModeSetting("Expanded Color Mode","Shared theme, custom colour, or rainbow","Theme","Theme","Custom","Rainbow"));mode.visibleWhen(on);
                ColorSetting color=host.addSetting(new ColorSetting("Expanded Color","Custom expanded visual colour",0xFF000000|visual.defaultRgb));color.visibleWhen(()->on.getAsBoolean()&&mode.is("Custom"));
            }
            Binding binding=new Binding(host,visual,selected,settings);visual.active=binding::active;BINDINGS.add(binding);
        }
    }
    public static boolean usesExpanded(Module host) { if(host==null)return false;return BINDINGS.stream().anyMatch(b->b.host==host&&b.selected.getAsBoolean()); }
    public static void hit(net.minecraft.entity.LivingEntity target) {
        for(Binding b:BINDINGS) if(b.active()&&b.visual instanceof HitParticlesModule hits) { b.pull();hits.attacked(target); }
    }
    public static void tick(MinecraftClient mc) {
        if(world!=mc.world || generation!=PostEffects.resourceGeneration) {
            for(Binding b:BINDINGS)b.visual.reset();
            running.clear();Modules.resetTracking();AttackTracker.clear();
            world=mc.world;generation=PostEffects.resourceGeneration;
        }
        for(Binding b:BINDINGS) if(!b.active()&&running.remove(b.visual)) b.visual.reset();
        if(mc.world==null||mc.player==null||mc.isPaused())return;
        boolean active = false;
        for (Binding b : BINDINGS) if (b.active()) { active = true; break; }
        if (!active) return; // no player traversal for disabled expanded visuals
        Modules.trackYaws(mc.world);
        for(Binding b:BINDINGS) if(b.active()) VisualRuntime.stage("Expanded "+b.visual.name,()->{running.add(b.visual);b.pull();b.visual.tick(mc,mc.world,mc.player);});
    }
    public static void render(Render3D render) {
        MinecraftClient mc=MinecraftClient.getInstance();if(mc.world==null||mc.player==null||EffectOff())return;
        partial=mc.getRenderTickCounter().getTickProgress(false);
        for(Binding b:BINDINGS) if(b.active()) VisualRuntime.stage("Expanded "+b.visual.name,()->{
            b.pull();Gfx.begin(render.worldViewMatrix());
            long cpu = RenderProfiler.begin();
            try { b.visual.render(mc,mc.world,mc.player,partial,VisualClock.time()); }
            finally { Gfx.end(); RenderProfiler.end("Expanded " + b.visual.name + " CPU", cpu); }
            if(Boolean.getBoolean("blacklist.smoke.vampTour"))reviewed.add(b.visual);
        });
    }
    private static boolean EffectOff() { return com.blacklist.render.effect.EffectBudgets.quality==PostEffects.Quality.Off; }
    public static boolean allowWings(PlayerEntity p,PlayerEntity me) {
        Binding b=BINDINGS.stream().filter(x->x.visual.name.equals("Wings")).findFirst().orElse(null);if(b==null)return false;
        if(p!=me) {
            var friends=com.blacklist.control.ControlServices.module(com.blacklist.module.modules.player.MiddleClickFriend.class);
            boolean friend=friends!=null&&friends.isFriend(p.getName().getString());
            if(!(Boolean)find(b.host,friend?"Friends":"Others").getValue())return false;
        }
        return (Boolean)find(b.host,"Replace Elytra").getValue() || !p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(net.minecraft.item.Items.ELYTRA);
    }
    public static boolean menuCosmeticsActive() {
        return BINDINGS.stream().anyMatch(b->b.active() && (b.visual instanceof WingsModule || b.visual instanceof ChinaHatModule || b.visual instanceof HaloModule));
    }
    public static double menuHalfSpan() {
        double span=0;
        for(Binding b:BINDINGS) if(b.active()) {
            b.pull();
            if(b.visual instanceof WingsModule)span=Math.max(span,2.3*b.visual.v("Size"));
            if(b.visual instanceof ChinaHatModule)span=Math.max(span,b.visual.v("Size")+.15);
            if(b.visual instanceof HaloModule)span=Math.max(span,.34*b.visual.v("Size")+3*b.visual.v("Width"));
        }
        return span;
    }
    public static double menuRise() {
        double rise=0;
        for(Binding b:BINDINGS) if(b.active()) {
            b.pull();
            if(b.visual instanceof WingsModule)rise=Math.max(rise,1.4*b.visual.v("Size"));
            if(b.visual instanceof ChinaHatModule)rise=Math.max(rise,b.visual.v("Height")+b.visual.v("Offset")+.15);
            if(b.visual instanceof HaloModule)rise=Math.max(rise,b.visual.v("Height")+.2);
        }
        return rise;
    }
    /** Original cosmetic geometry converted from Y-up to native menu model coordinates. */
    public static List<float[]> captureCosmetics() {
        List<float[]> quads=new ArrayList<>();
        for(Binding b:BINDINGS) if(b.active()) {
            if(!(b.visual instanceof WingsModule || b.visual instanceof ChinaHatModule || b.visual instanceof HaloModule))continue;
            Setting<?> wearer=b.visual instanceof WingsModule?find(b.host,"Self"):b.settings.get("Self");
            if(wearer instanceof BooleanSetting self && !self.getValue())continue;
            b.pull();Gfx.beginCapture(0,1.2,10);
            try {
                if(b.visual instanceof WingsModule wing)wing.previewPair(VisualClock.time());
                if(b.visual instanceof ChinaHatModule hat)hat.preview(VisualClock.time());
                if(b.visual instanceof HaloModule halo)halo.preview(VisualClock.time());
            } finally { quads.addAll(Gfx.endCapture()); }
        }
        for(float[] q:quads)for(int i=0;i<4;i++){q[i*4]=-q[i*4];q[i*4+1]=1.5f-q[i*4+1];q[i*4+2]=-q[i*4+2];}
        return quads;
    }
    public static void clear() {
        for(Binding b:BINDINGS)b.visual.reset();
        running.clear();Modules.resetTracking();AttackTracker.clear();world=null;
    }
    /** Disposable-world review only. These methods never run in a normal client. */
    public static void reviewSelect(int batch) {
        if(!Boolean.getBoolean("blacklist.smoke.vampTour"))throw new IllegalStateException("Review is opt-in");
        for(int i=0;i<BINDINGS.size();i++) {
            Binding b=BINDINGS.get(i);b.host.setEnabled(false);
            if(i/2!=batch)continue;
            if(find(b.host,"Visual Source") instanceof ModeSetting source)source.setValue("Expanded");
            if(b.visual instanceof WingsModule)((ModeSetting)find(b.host,"Style")).setValue("Angel");
            b.host.setEnabled(true);
            com.blacklist.render.BlacklistLog.info("ExpandedReview","Testing {} via {}",b.visual.name,b.host.getName());
        }
    }
    public static void reviewPerformanceScene(boolean enabled) {
        if (!com.blacklist.gui.QualityReview.enabled()) throw new IllegalStateException("Review only");
        for (Binding b : BINDINGS) {
            if (!List.of("Grid", "Constellation", "Mist").contains(b.visual.name)) continue;
            for (String key : List.of("Radius", "Amount")) {
                if (b.settings.get(key) instanceof NumberSetting n)
                    n.setValue(key.equals("Amount") ? 20.0 : b.visual.name.equals("Grid") ? 24.0 : 40.0);
            }
            b.host.setEnabled(enabled);
        }
    }

    public static String reviewTerrainCache(MinecraftClient mc) {
        if (!com.blacklist.gui.QualityReview.enabled()) throw new IllegalStateException("Review only");
        return GridModule.reviewTerrain(mc.world, mc.player);
    }

    public static void reviewVerify() {
        for(Binding b:BINDINGS)if(!reviewed.contains(b.visual))throw new IllegalStateException("Renderer not exercised: "+b.visual.name);
        if(!Modules.lastError.equals("none"))throw new IllegalStateException(Modules.lastError);
        com.blacklist.render.BlacklistLog.info("ExpandedReview","PASS: all {} supplied renderers invoked in real world; event-only effects require their normal triggers",BINDINGS.size());
    }
    public static final class VisualEntry extends Module {
        VisualEntry(String name,String description) { super(name,description,Category.VISUALS,-1); }
        @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
    }
}
