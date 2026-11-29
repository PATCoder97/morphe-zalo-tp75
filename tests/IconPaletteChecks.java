/* SPDX-License-Identifier: GPL-3.0-only */
import tp75.extension.zalo.IconPalette;

public final class IconPaletteChecks {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        int lightBlue = 0xff176c9f;
        int darkBlue = 0xff204b9b;
        int fallback = 0xff0068ff;
        check(IconPalette.leadingColor(new int[] {0xffffffff, 0xffffffff, 0xff202020, lightBlue, lightBlue}, fallback) == lightBlue);
        check(IconPalette.leadingColor(new int[] {0xff161616, 0xff161616, 0xffeeeeee, darkBlue, darkBlue}, fallback) == darkBlue);
        check(IconPalette.leadingColor(new int[] {0x00176c9f, 0x40176c9f, 0xff000000}, fallback) == fallback);
        check(IconPalette.leadingColor(new int[] {0xff222222, 0xffeeeeee}, fallback) == fallback);
        check(IconPalette.leadingColor(new int[0], fallback) == fallback);
        System.out.println("PASS leading icon palette: light/dark backgrounds, transparent/neutral pixels and visible fallback");
    }
}
