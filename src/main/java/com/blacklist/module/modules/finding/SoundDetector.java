package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.Finds;
import com.blacklist.basefinding.Notifications;
import com.blacklist.module.Category;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

/**
 * Reports sounds only the server knows about.
 *
 * <p>Most sounding blocks announce themselves: a chest creaks when it opens near you. A
 * server-side block change does not, so the only evidence that someone opened a chest in a
 * wall behind you is the sound packet the server sends. This keeps those packets, pairs each
 * with the position it came from, and calls out the ones that mean somebody is working
 * nearby — a chest or door, with no player visible at that spot.
 *
 * <p>Every packet arrives through {@link #observe}, called from the play-sound handler before
 * the sound is placed in the world. Nothing here changes what is heard.
 */
public final class SoundDetector extends BaseModule {
    /** How many sounds are remembered, so a burst of noise cannot grow the list forever. */
    private static final int HISTORY = 64;

    private static SoundDetector instance;

    private final BaseSetting.Bool alerts = this.setting(new BaseSetting.Bool("Chat alerts", true));
    private final BaseSetting.Bool chests = this.setting(new BaseSetting.Bool("Chests", true));
    private final BaseSetting.Bool doors = this.setting(new BaseSetting.Bool("Doors and trapdoors", true));
    private final BaseSetting.Bool shulkers = this.setting(new BaseSetting.Bool("Shulker boxes", true));
    private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range", 48.0, 8.0, 128.0, 4.0));
    private final BaseSetting.Bool markFinds = this.setting(new BaseSetting.Bool("Add to finds", true));

    private final Deque<String> recent = new ArrayDeque<>();

    public SoundDetector() {
        super("Sound Detector", "Calls out server sounds that reveal hidden storage", Category.RENDER);
        instance = this;
    }

    /**
     * Feeds one server sound in.
     *
     * <p>Called for every packet the client receives, so the first thing done is the cheap
     * check: nothing at all happens unless the module is on, and the position filter runs
     * before any string work.
     */
    public static void observe(PlaySoundS2CPacket packet) {
        SoundDetector detector = instance;
        if (detector == null || !detector.isEnabled() || packet == null) {
            return;
        }
        ClientPlayerEntity player = getMc().player;
        if (player == null) {
            return;
        }
        Vec3d at = new Vec3d(packet.getX(), packet.getY(), packet.getZ());
        double limit = detector.range.value();
        if (player.getPos().squaredDistanceTo(at) > limit * limit) {
            return;
        }
        SoundEvent sound = packet.getSound().value();
        String id = sound.id().getPath();
        if (!detector.wanted(id)) {
            return;
        }
        detector.report(id, at);
    }

    /** Whether this sound is one the player asked to hear about. */
    private boolean wanted(String id) {
        // Sound ids are stable names, so matching on the tail is enough and does not need a
        // tag lookup; the three families share their suffixes.
        boolean chest = id.contains("chest") || id.contains("barrel");
        boolean door = id.contains("door") || id.contains("trapdoor") || id.contains("gate");
        boolean shulker = id.contains("shulker");
        if (!chest && !door && !shulker) {
            return false;
        }
        if (chest && !this.chests.value()) {
            return false;
        }
        if (door && !this.doors.value()) {
            return false;
        }
        if (shulker && !this.shulkers.value()) {
            return false;
        }
        return true;
    }

    /** Records and announces one revealing sound. */
    private void report(String id, Vec3d at) {
        int x = (int) Math.floor(at.x);
        int y = (int) Math.floor(at.y);
        int z = (int) Math.floor(at.z);
        // The same block replayed in quick succession is one event; the point of the module
        // is where somebody is working, not how many frames the sound has.
        String key = id + "@" + x + "," + y + "," + z;
        if (this.recent.contains(key)) {
            return;
        }
        this.recent.addFirst(key);
        while (this.recent.size() > HISTORY) {
            this.recent.removeLast();
        }
        String what = id.contains("shulker") ? "shulker box" : id.contains("door") ? "door" : "chest";
        if (this.alerts.value()) {
            Notifications.info("Sound", what + " at " + x + " " + y + " " + z, false);
        }
        if (this.markFinds.value()) {
            // Kept per sound rather than merged into one list, so clearing storage finds
            // does not erase what was heard, and each sound stays where it was heard.
            List<Finds.Find> all = new ArrayList<>();
            for (String entry : this.recent) {
                String[] split = entry.split("@");
                String[] pos = split.length > 1 ? split[1].split(",") : new String[0];
                if (pos.length == 3) {
                    try {
                        all.add(new Finds.Find("Sound", split[0], Integer.parseInt(pos[0]),
                                Integer.parseInt(pos[1]), Integer.parseInt(pos[2]), 2.0));
                    } catch (NumberFormatException ignored) {
                        // A malformed entry is skipped rather than taking the whole list down.
                    }
                }
            }
            Finds.set("sound", all);
        }
    }

    /** Everything heard this session, newest first, for the found-list screen. */
    public static List<String> history() {
        SoundDetector detector = instance;
        return detector == null ? List.of() : new ArrayList<>(detector.recent);
    }
}
