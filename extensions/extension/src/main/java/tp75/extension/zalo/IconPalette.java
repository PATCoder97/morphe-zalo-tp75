/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

/** Picks the colored native leading icon, excluding its black/white background. */
public final class IconPalette {
    private IconPalette() { }

    public static int leadingColor(int[] pixels, int fallback) {
        java.util.HashMap<Integer, Integer> counts = new java.util.HashMap<>();
        int chosen = fallback;
        int largest = 0;
        for (int pixel : pixels) {
            if ((pixel >>> 24) < 128) continue;
            int red = (pixel >>> 16) & 255;
            int green = (pixel >>> 8) & 255;
            int blue = pixel & 255;
            if (Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue)) < 24) continue;
            int color = pixel | 0xff000000;
            int count = counts.containsKey(color) ? counts.get(color) + 1 : 1;
            counts.put(color, count);
            if (count > largest) { largest = count; chosen = color; }
        }
        return chosen;
    }
}
