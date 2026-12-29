package dev.zenx.capes;

import java.util.Arrays;
import java.util.Random;

/**
 * Low-cost 64x32 cape atlas generator.
 * Frames are deterministic for a given cape id and tick bucket, so clients
 * don't allocate a different random pattern every render call.
 */
public final class CyberGlitch {
    private static final int WIDTH = 64;
    private static final int HEIGHT = 32;
    private static final String[] WORDS = {"ZENX", "ACCESS", "SYSTEM", "GLITCH", "CODE", "TRACE"};

    public static int[] frame(long tick) {
        return frame("cyber_glitch", tick);
    }

    public static int[] frame(String capeId, long tick) {
        int[] pixels = new int[WIDTH * HEIGHT];
        int background;
        int primary;
        int accent;
        switch (capeId == null ? "" : capeId) {
            case "violet_pulse" -> {
                background = 0xff09051b;
                primary = 0xff8c35ff;
                accent = 0xffe4aaff;
            }
            case "crimson" -> {
                background = 0xff170307;
                primary = 0xffc20b24;
                accent = 0xffff6478;
            }
            default -> {
                background = 0xff080308;
                primary = 0xffe01832;
                accent = 0xffff6b78;
            }
        }
        Arrays.fill(pixels, background);
        long phase = Math.floorDiv(tick, 4);
        Random random = new Random(0x5EEDL ^ phase ^ capeId.hashCode());

        // Standard 64x32 cape atlas: front and back cloth panels.
        for (int panel : new int[]{1, 12}) {
            for (int y = 1; y < 17; y++) {
                for (int x = 0; x < 10; x++) {
                    int roll = random.nextInt(100);
                    if (roll < 18) {
                        pixels[y * WIDTH + panel + x] = accent;
                    } else if (roll < 43) {
                        pixels[y * WIDTH + panel + x] = primary;
                    }
                }
            }
            // Thin animated scan lines; sparse to keep the cape readable.
            int scanY = 1 + (int)Math.floorMod(tick / 2, 16);
            for (int x = 0; x < 10; x++) {
                if ((x + tick / 3) % 3 == 0)
                    pixels[scanY * WIDTH + panel + x] = accent;
            }
        }

        if (!"crimson".equals(capeId)) {
            String label = WORDS[(int)Math.floorMod(tick / 20, WORDS.length)];
            drawLabel(pixels, label, 13, 6, accent);
        } else {
            // Crimson gets a centered angular insignia instead of scrolling text.
            for (int y = 0; y < 7; y++) {
                int left = 16 + y;
                int right = 25 - y;
                pixels[(5 + y) * WIDTH + left] = accent;
                pixels[(5 + y) * WIDTH + right] = accent;
            }
            for (int x = 18; x <= 23; x++)
                pixels[11 * WIDTH + x] = primary;
        }
        return pixels;
    }

    private static void drawLabel(int[] pixels, String label, int startX, int startY, int color) {
        int x = startX;
        for (int i = 0; i < label.length(); i++) {
            int[] glyph = glyph(label.charAt(i));
            for (int y = 0; y < 5; y++) {
                for (int col = 0; col < 3; col++) {
                    if ((glyph[y] & (1 << (2 - col))) != 0) {
                        int px = x + col;
                        int py = startY + y;
                        if (px >= 12 && px < 22 && py >= 1 && py < 17)
                            pixels[py * WIDTH + px] = color;
                    }
                }
            }
            x += 4;
            if (x >= 22) break;
        }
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
