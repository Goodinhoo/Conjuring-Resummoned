package com.glisco.conjuring.compat.guideme;

import com.glisco.conjuring.Conjuring;
import guideme.Guide;

/**
 * Registers the Enchiridion guidebook with GuideME. This must only run on the client: GuideME's static
 * guide builder eagerly loads client-only rendering extensions.
 */
public final class ConjuringGuides {

    public static final String ENCHIRIDION_PATH = "enchiridion";

    private ConjuringGuides() {}

    public static void register() {
        Guide.builder(Conjuring.id(ENCHIRIDION_PATH)).build();
    }
}
