/* SPDX-License-Identifier: GPL-3.0-only */
import tp75.extension.zalo.ads.AdPolicy;
import java.util.Arrays;
import java.util.List;

public final class AdPolicyChecks {
    public static final class Item { public int c; Item(int type) { c = type; } }
    public static final class Holder { public Object u1; public Object v1; }
    public static final class Unknown { public String c = "not a numeric feed type"; }
    private static void check(boolean condition) { if (!condition) throw new AssertionError(); }
    public static void main(String[] args) {
        Item normal = new Item(1);
        Item ad = new Item(0x51);
        Unknown unknown = new Unknown();
        List<?> source = Arrays.asList(normal, ad, unknown, null);
        check(AdPolicy.filterFeed(source, false) == source);
        List<?> filtered = AdPolicy.filterFeed(source, true);
        check(filtered.size() == 3 && filtered.get(0) == normal && filtered.get(1) == unknown && filtered.get(2) == null);
        check(source.size() == 4 && source.get(1) == ad); // Never mutate the host feed/pagination list.
        check(AdPolicy.filterFeed(null, true) == null);
        Holder holder = new Holder();
        holder.v1 = new Object(); // An ad holder must not be hidden by the video-only switch.
        check(!AdPolicy.isVideoSection(holder, true));
        holder.u1 = new Object();
        check(AdPolicy.isVideoSection(holder, true));
        check(!AdPolicy.isVideoSection(holder, false));
        check(!AdPolicy.isVideoSection(new Object(), true));
        holder.u1 = null;
        check(!AdPolicy.isVideoSection(holder, true)); // A recycled holder with ordinary content.
        System.out.println("PASS ad policy: switch off preserves list identity, filters only declared ads, keeps unknown/ordinary items and video-only holder rules");
    }
}
