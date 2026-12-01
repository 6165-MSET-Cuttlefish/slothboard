package com.acmerobotics.dashboard;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class TelemetryBatch {
    private static final List<String> BARE_FRAME = new ArrayList<>();

    private TelemetryBatch() {}

    /**
     * The Telemetry view groups a batch by shape (see buildFrame.ts): each shape keeps its first
     * position and shows its newest values. Displays between the two are never shown, so they are
     * dropped.
     */
    static void dropRepeatedDisplays(List<TelemetryPacket> packets) {
        Map<Long, Integer> bareAt = new HashMap<>();
        for (TelemetryPacket packet : packets) {
            if (isBarePacket(packet)) {
                bareAt.merge(packet.getTimestamp(), 1, Integer::sum);
            }
        }

        List<Object> keys = new ArrayList<>();
        Map<Object, Integer> last = new HashMap<>();
        for (int i = 0; i < packets.size(); i++) {
            Object key = keyOf(packets.get(i), bareAt);
            keys.add(key);
            if (key != null) {
                last.put(key, i);
            }
        }

        Set<Object> seen = new HashSet<>();
        for (int i = 0; i < packets.size(); i++) {
            Object key = keys.get(i);
            if (key == null
                    || seen.add(key)
                    || last.get(key) == i
                    || packets.get(i) == packets.get(last.get(key))) {
                continue;
            }
            packets.get(i).dropDisplay();
        }
    }

    // Null for a packet that has to stay: it shows nothing, or the view tells it apart from its
    // neighbours by its place among the bare packets of one instant.
    private static Object keyOf(TelemetryPacket packet, Map<Long, Integer> bareAt) {
        if (packet.getItems().isEmpty()) {
            return null;
        }
        List<String> captions = captionsOf(packet);
        if (!captions.isEmpty()) {
            return captions;
        }
        if (packet.isTelemetryFrame()) {
            return BARE_FRAME;
        }
        return bareAt.get(packet.getTimestamp()) == 1 ? "bare" : null;
    }

    private static boolean isBarePacket(TelemetryPacket packet) {
        return !packet.getItems().isEmpty()
                && !packet.isTelemetryFrame()
                && captionsOf(packet).isEmpty();
    }

    private static List<String> captionsOf(TelemetryPacket packet) {
        List<String> captions = new ArrayList<>();
        for (TelemetryPacket.Item item : packet.getItems()) {
            if (item.getCaption() != null) {
                captions.add(item.getCaption());
            }
        }
        return captions;
    }
}
