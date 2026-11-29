/* GPLv3; feed type 0x51 based on Nezumi v1.8.1 FeedAds.java; see NOTICE. */
package tp75.extension.zalo.ads;

import java.util.ArrayList;
import java.util.List;

/** Android-free filtering policy: unknown objects and ordinary content are kept. */
public final class AdPolicy {
    private AdPolicy() { }

    public static List<?> filterFeed(List<?> items, boolean enabled) {
        if (!enabled || items == null || items.isEmpty()) return items;
        ArrayList<Object> result = new ArrayList<>(items.size());
        for (Object item : items) {
            boolean ad = false;
            try { ad = item != null && item.getClass().getField("c").getInt(item) == 0x51; }
            catch (ReflectiveOperationException | RuntimeException unknownType) { }
            if (!ad) result.add(item);
        }
        return result;
    }

    public static boolean isVideoSection(Object holder, boolean enabled) {
        if (!enabled || holder == null) return false;
        try { return holder.getClass().getField("u1").get(holder) != null; }
        catch (ReflectiveOperationException | RuntimeException unknownType) { return false; }
    }
}
