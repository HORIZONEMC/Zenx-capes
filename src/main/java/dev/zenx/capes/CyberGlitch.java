package dev.zenx.capes;

/** Deterministic pixel generator for a 64x32 cape texture atlas.
 * Renderer integration is pending. Pixels are ARGB.
 */
public final class CyberGlitch {
    private static final String[] WORDS = {"ZENX", "ACCESS", "SYSTEM", "GLITCH", "CODE", "TRACE"};
    public static int[] frame(long tick) {
        int[] pixels = new int[64 * 32];
        java.util.Arrays.fill(pixels, 0xff080308);
        long seed = 0x5EEDL ^ (tick / 4);
        java.util.Random random = new java.util.Random(seed);
        // Front and back panels of the standard cape atlas.
        for (int panel : new int[]{1, 12}) {
            for (int y = 1; y < 17; y++) {
                for (int x = 0; x < 10; x++) {
                    int brightness = 65 + random.nextInt(150);
                    if (random.nextInt(3) == 0)
                        pixels[y * 64 + panel + x] = 0xff000000 | (brightness << 16) | 0x100b;
                }
            }
        }
        return pixels;
    }
    public static String word(long tick) {
        return WORDS[(int)Math.floorMod(tick / 20, WORDS.length)];
    }
    private CyberGlitch() {}
}
