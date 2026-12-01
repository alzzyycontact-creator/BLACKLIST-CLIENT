package com.blacklistclient;

import java.nio.ByteBuffer;

public final class BinaryBufferSupport474 extends RenderPipelineSupport600 {
   public BinaryBufferSupport474() {
      super("caustics");
   }

   @Override
   protected void write(ClientSupport417 var1, ByteBuffer var2) {
      this.J(var1, var2);
      J(var2, var1.w.p(), var1.w.t(), var1.w.B(), 0.0F);
   }
}
