package com.blacklist.control;
import net.minecraft.client.option.Perspective;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CameraPerspectiveTest {
    @Test void preservesOrSelectsValidPerspective() {
        assertEquals(Perspective.THIRD_PERSON_BACK, CameraState.cameraPerspective(CameraState.Owner.FREECAM, Perspective.FIRST_PERSON, true));
        assertEquals(Perspective.FIRST_PERSON, CameraState.cameraPerspective(CameraState.Owner.FREECAM, Perspective.FIRST_PERSON, false));
        assertEquals(Perspective.THIRD_PERSON_FRONT, CameraState.cameraPerspective(CameraState.Owner.FREECAM, Perspective.THIRD_PERSON_FRONT, true));
        assertEquals(Perspective.THIRD_PERSON_BACK, CameraState.cameraPerspective(CameraState.Owner.FREELOOK, Perspective.FIRST_PERSON, false));
    }
}
