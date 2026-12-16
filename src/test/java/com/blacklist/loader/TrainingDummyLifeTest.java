package com.blacklist.loader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TrainingDummyLifeTest {
    @Test void immortalDoesNotDieOrDispatchDeath(){var h=TrainingDummyLife.hit(2,0,100,true,false);assertEquals(.5f,h.health());assertFalse(h.died());assertFalse(h.popTotem());}
    @Test void mortalCanReachZero(){var h=TrainingDummyLife.hit(2,0,2,false,false);assertEquals(0,h.health());assertTrue(h.died());}
    @Test void totemProtectsMortalExactlyOnceWhenConsumed(){var h=TrainingDummyLife.hit(2,0,5,false,true);assertTrue(h.popTotem());assertFalse(h.died());assertEquals(12,h.absorption());assertTrue(TrainingDummyLife.hit(h.health(),h.absorption(),100,false,false).died());}
    @Test void absorptionIsConsumedBeforeHealth(){var h=TrainingDummyLife.hit(10,4,6,false,false);assertEquals(8,h.health());assertEquals(0,h.absorption());assertFalse(h.died());}
    @Test void nonLethalDamageWorksInBothModes(){for(boolean immortal:new boolean[]{false,true}){var h=TrainingDummyLife.hit(20,0,3,immortal,false);assertEquals(17,h.health());assertFalse(h.died());}}
    @Test void negativeDamageDoesNotHeal(){assertEquals(12,TrainingDummyLife.hit(12,4,-5,false,false).health());}
    @Test void fakeEntityAttackIsInterceptedBeforeNetworkSend() throws Exception {
        String s=java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/blacklist/mixin/AttackRangeMixin.java"));
        assertTrue(s.contains("cancellable=true"));assertFalse(s.contains("sendPacket"));
        assertTrue(s.indexOf("FakePlayer.onAttack(entity)")<s.indexOf("InteractionController.beforeAttack(entity)"));
    }
}
