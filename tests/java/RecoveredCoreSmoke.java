import com.blacklistclient.FramebufferCaptureState;
import com.blacklistclient.module.NumericSetting;

public final class RecoveredCoreSmoke {
   private static void require(boolean ok, String message) {
      if (!ok) throw new AssertionError(message);
   }

   public static void main(String[] args) {
      FramebufferCaptureState state = new FramebufferCaptureState();
      require(!state.isColorCurrent() && !state.isDepthCurrent(), "Initial capture state");
      state.beginFrame();
      state.H();
      state.L();
      require(state.isColorCurrent() && state.isDepthCurrent(), "Capture stamps");
      state.N();
      require(!state.isColorCurrent() && state.isDepthCurrent(), "Color invalidation");
      state.markDepthChanged();
      require(!state.isDepthCurrent(), "Depth invalidation");
      state.H();
      state.L();
      state.beginFrame();
      require(!state.isColorCurrent() && !state.isDepthCurrent(), "New frame invalidation");
      state.H();
      state.L();
      state.D();
      require(!state.isColorCurrent() && !state.isDepthCurrent(), "Explicit invalidation");

      NumericSetting number = new NumericSetting("Test", "", 3, 0, 10, 0.25);
      require(!number.usesCompactNotation(), "Plain numeric setting");
      number.q(20.0);
      require(number.getValue() == 10.0 && number.L() == 1.0, "Upper bound and normalized slider");
      number.q(-20.0);
      require(number.getValue() == 0.0 && number.L() == 0.0, "Lower bound");
      number.q(3.13);
      require(number.getValue() == 3.25, "Step snapping");
      try { number.q(Double.NaN); throw new AssertionError("NaN accepted"); }
      catch (IllegalArgumentException expected) { }
      NumericSetting compact = new NumericSetting("Money", "", 1, 0, 1_000_000, 1).j();
      compact.setFromEditString("2.5K");
      require(compact.usesCompactNotation() && compact.getValue() == 2500.0, "Compact editing");
      require(compact.getValueAsString().equals("2.5K"), "Compact display");
      System.out.println("PASS: recovered capture-state and numeric-setting APIs compile and retain behavior");
   }
}
