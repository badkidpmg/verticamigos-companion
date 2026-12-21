package com.verticamigos.companion.client.sound;

public final class AirPufferSoundLogic {
    private static final String AIR_PUFFERS_NAMESPACE = "air_puffers";
    private static final float VOLUME_MULTIPLIER = 0.65f;

    private AirPufferSoundLogic() {
    }

    public static boolean isAirPufferSound(String namespace) {
        return AIR_PUFFERS_NAMESPACE.equals(namespace);
    }

    public static float scaleVolume(float volume) {
        return volume * VOLUME_MULTIPLIER;
    }
}
