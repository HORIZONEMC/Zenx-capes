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
        // Draw a compact 3x5 glyph label on the back panel.
        String label = word(tick);
        int start = 22 - (int)Math.floorMod(tick / 2, label.length() * 4 + 10);
        for (int i = 0; i < label.length(); i++) {
            int[] glyph = glyph(label.charAt(i));
            for (int y = 0; y < 5; y++) for (int x = 0; x < 3; x++) {
                int px = start + i * 4 + x;
                if (px >= 12 && px < 22 && (glyph[y] & (1 << (2 - x))) != 0)
                    pixels[(6 + y) * 64 + px] = 0xffff2525;
            }
        }
        return pixels;
    }
    public static String word(long tick) {
        return WORDS[(int)Math.floorMod(tick / 20, WORDS.length)];
    }
    private static int[] glyph(char c) {
        return switch (c) {
            case 'A' -> new int[]{2,5,7,5,5};
            case 'C' -> new int[]{7,4,4,4,7};
            case 'D' -> new int[]{6,5,5,5,6};
            case 'E' -> new int[]{7,4,6,4,7};
            case 'G' -> new int[]{7,4,5,5,7};
            case 'L' -> new int[]{4,4,4,4,7};
            case 'M' -> new int[]{5,7,7,5,5};
            case 'N' -> new int[]{5,7,7,7,5};
            case 'O' -> new int[]{7,5,5,5,7};
            case 'R' -> new int[]{6,5,6,5,5};
            case 'S' -> new int[]{7,4,7,1,7};
            case 'T' -> new int[]{7,2,2,2,2};
            case 'X' -> new int[]{5,5,2,5,5};
            case 'Y' -> new int[]{5,5,2,2,2};
            case 'Z' -> new int[]{7,1,2,4,7};
            default -> new int[]{0,0,0,0,0};
        };
    }
    private CyberGlitch() {}
}
