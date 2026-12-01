package com.blacklistclient;

import java.nio.ByteBuffer;

public final class BinaryBufferSupport448 extends RenderPipelineSupport600 {
   public BinaryBufferSupport448() {
      super("israel_flag");
   }

   @Override
   protected void write(ClientSupport417 var1, ByteBuffer var2) {
      J(var2, (float)this.T, var1.w.U(), var1.w.D$asboolean() ? 1.0F : 0.0F, 0.0F);
   }
}
