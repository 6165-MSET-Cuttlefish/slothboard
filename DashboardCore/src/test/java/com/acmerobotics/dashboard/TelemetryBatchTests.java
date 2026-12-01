package com.acmerobotics.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class TelemetryBatchTests {
    private static TelemetryPacket captioned(String value, String... captions) {
        TelemetryPacket packet = new TelemetryPacket(false);
        for (String caption : captions) {
            packet.put(caption, value);
        }
        return packet;
    }

    private static TelemetryPacket bare(String line, long millis) throws Exception {
        TelemetryPacket packet = new TelemetryPacket(false);
        packet.addLine(line);
        java.lang.reflect.Field timestamp = TelemetryPacket.class.getDeclaredField("timestamp");
        timestamp.setAccessible(true);
        timestamp.setLong(packet, millis);
        return packet;
    }

    private static List<Integer> shown(List<TelemetryPacket> packets) {
        TelemetryBatch.dropRepeatedDisplays(packets);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < packets.size(); i++) {
            if (!packets.get(i).getItems().isEmpty()) {
                out.add(i);
            }
        }
        return out;
    }

    @Test
    public void oneShapeKeepsItsFirstAndNewestDisplays() {
        List<TelemetryPacket> batch = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            batch.add(captioned("" + i, "x", "y"));
        }
        assertEquals(java.util.Arrays.asList(0, 4), shown(batch));
        assertEquals("2", batch.get(2).getData().get("x"));
    }

    @Test
    public void interleavedShapesKeepTheirOrderAndNewestValues() {
        List<TelemetryPacket> batch = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            batch.add(captioned("" + i, "x"));
            batch.add(captioned("" + i, "x", "y"));
        }
        assertEquals(java.util.Arrays.asList(0, 1, 4, 5), shown(batch));
    }

    @Test
    public void barePacketsCollapseByInstant() throws Exception {
        List<TelemetryPacket> batch = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            batch.add(bare("loop " + i, 100 + i));
        }
        assertEquals(java.util.Arrays.asList(0, 3), shown(batch));
    }

    @Test
    public void barePacketsSharingAnInstantAllStay() throws Exception {
        List<TelemetryPacket> batch = new ArrayList<>();
        batch.add(bare("a", 100));
        batch.add(bare("b", 101));
        batch.add(bare("c", 101));
        batch.add(bare("d", 102));
        assertEquals(java.util.Arrays.asList(0, 1, 2, 3), shown(batch));
    }

    @Test
    public void aDroppedTelemetryFrameNoLongerCountsAsOne() {
        List<TelemetryPacket> batch = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            TelemetryPacket packet = captioned("" + i, "x");
            packet.markTelemetryFrame();
            batch.add(packet);
        }
        TelemetryBatch.dropRepeatedDisplays(batch);
        assertFalse(batch.get(1).isTelemetryFrame());
        assertTrue(batch.get(2).isTelemetryFrame());
    }

    @Test
    public void htmlIsSentUnescaped() {
        TelemetryPacket packet = new TelemetryPacket(false);
        packet.addLine("<b>x</b>='1'");
        assertTrue(DashboardCore.GSON.toJson(packet).contains("<b>x</b>='1'"));
    }

    @Test
    public void aMessageIsSerializedOnceForEveryClient() {
        com.acmerobotics.dashboard.message.Message message =
                new com.acmerobotics.dashboard.message.redux.ReceiveTelemetry(
                        new ArrayList<>(java.util.Arrays.asList(captioned("1", "x"))));
        String first = message.toJson(DashboardCore.GSON);
        assertTrue(first == message.toJson(DashboardCore.GSON));
        assertEquals(DashboardCore.GSON.toJson(message), first);
    }
}
