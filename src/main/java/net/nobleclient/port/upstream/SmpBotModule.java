package net.nobleclient.port.upstream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Minimal logger bridge required by Noble's self-contained SMP configuration class. */
public final class SmpBotModule {
    public static final Logger LOG = LoggerFactory.getLogger("BlackList Noble SMP Bot");
    private SmpBotModule() {}
}
