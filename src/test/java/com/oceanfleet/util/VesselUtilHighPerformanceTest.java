package com.oceanfleet.util;

import com.oceanfleet.model.Vessel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("VesselUtil High-Performance Benchmarking Unit Tests")
class VesselUtilHighPerformanceTest {

    private VesselUtil vesselUtil;

    @BeforeEach
    void setUp() {
        vesselUtil = new VesselUtil();
        vesselUtil.addVesselPerformance(new Vessel("V001", "Sea King", 25.5, "Cargo"));
        vesselUtil.addVesselPerformance(new Vessel("V002", "Ocean Star", 18.0, "Tanker"));
        vesselUtil.addVesselPerformance(new Vessel("V003", "Wave Rider", 22.3, "Cruise"));
    }

    @Test
    @DisplayName("Should return single highest-speed vessel when maximum is at index 0")
    void testGetSingleHighPerformanceVesselAtStart() {
        List<Vessel> result = vesselUtil.getHighPerformanceVessels();

        assertEquals(1, result.size());
        assertEquals("V001", result.get(0).getVesselId());
        assertEquals(25.5, result.get(0).getAverageSpeed(), 1e-9);
    }

    @Test
    @DisplayName("Should return single highest-speed vessel when maximum is in the middle")
    void testHighestSpeedIsInMiddlePosition() {
        VesselUtil util = new VesselUtil();
        util.addVesselPerformance(new Vessel("V001", "Sea King", 19.0, "Cargo"));
        util.addVesselPerformance(new Vessel("V002", "Swift Current", 31.4, "Container"));
        util.addVesselPerformance(new Vessel("V003", "Wave Rider", 22.3, "Cruise"));

        List<Vessel> result = util.getHighPerformanceVessels();

        assertEquals(1, result.size());
        assertEquals("V002", result.get(0).getVesselId());
        assertEquals(31.4, result.get(0).getAverageSpeed(), 1e-9);
    }

    @Test
    @DisplayName("Should return single highest-speed vessel when maximum is at the last position")
    void testHighestSpeedIsAtLastPosition() {
        vesselUtil.addVesselPerformance(new Vessel("V004", "Blue Horizon", 30.0, "Cargo"));

        List<Vessel> result = vesselUtil.getHighPerformanceVessels();

        assertEquals(1, result.size());
        assertEquals("V004", result.get(0).getVesselId());
        assertEquals(30.0, result.get(0).getAverageSpeed(), 1e-9);
    }

    @Test
    @DisplayName("Should return all tied vessels in insertion order when multiple vessels share peak speed")
    void testGetMultipleTiedHighPerformanceVessels() {
        vesselUtil.addVesselPerformance(new Vessel("V004", "Blue Horizon", 25.5, "Cruise"));
        vesselUtil.addVesselPerformance(new Vessel("V005", "Nordic Wind", 25.5, "Container"));

        List<Vessel> result = vesselUtil.getHighPerformanceVessels();

        assertEquals(3, result.size());
        assertEquals("V001", result.get(0).getVesselId());
        assertEquals("V004", result.get(1).getVesselId());
        assertEquals("V005", result.get(2).getVesselId());
    }

    @Test
    @DisplayName("Should return sole vessel when fleet contains only one vessel")
    void testSingleVesselFleet() {
        VesselUtil singleUtil = new VesselUtil();
        Vessel sole = new Vessel("V001", "Lone Voyager", 14.8, "Research");
        singleUtil.addVesselPerformance(sole);

        List<Vessel> result = singleUtil.getHighPerformanceVessels();

        assertEquals(1, result.size());
        assertSame(sole, result.get(0));
    }

    @Test
    @DisplayName("Should return non-null empty list when fleet is empty")
    void testGetHighPerformanceVesselsFromEmptyList() {
        VesselUtil emptyUtil = new VesselUtil();

        List<Vessel> result = emptyUtil.getHighPerformanceVessels();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return all vessels when every vessel has equal speed")
    void testAllVesselsHaveSameSpeed() {
        VesselUtil util = new VesselUtil();
        util.addVesselPerformance(new Vessel("V001", "Sea King", 20.0, "Cargo"));
        util.addVesselPerformance(new Vessel("V002", "Ocean Star", 20.0, "Tanker"));
        util.addVesselPerformance(new Vessel("V003", "Wave Rider", 20.0, "Cruise"));

        List<Vessel> result = util.getHighPerformanceVessels();

        assertEquals(3, result.size());
        assertEquals("V001", result.get(0).getVesselId());
        assertEquals("V002", result.get(1).getVesselId());
        assertEquals("V003", result.get(2).getVesselId());
    }

    @Test
    @DisplayName("Should handle all-zero speeds accurately")
    void testAllVesselsWithZeroSpeed() {
        VesselUtil util = new VesselUtil();
        util.addVesselPerformance(new Vessel("V001", "Docked Alpha", 0.0, "Barge"));
        util.addVesselPerformance(new Vessel("V002", "Docked Beta", 0.0, "Tug"));

        List<Vessel> result = util.getHighPerformanceVessels();

        assertEquals(2, result.size());
        assertEquals(0.0, result.get(0).getAverageSpeed(), 1e-12);
        assertEquals(0.0, result.get(1).getAverageSpeed(), 1e-12);
    }

    @Test
    @DisplayName("Should distinguish fine-grained floating-point speed differences via Double.compare")
    void testFloatingPointSpeedPrecision() {
        VesselUtil util = new VesselUtil();
        util.addVesselPerformance(new Vessel("V001", "Close One", 25.5000000, "Cargo"));
        util.addVesselPerformance(new Vessel("V002", "Slightly Faster", 25.5000001, "Cargo"));
        util.addVesselPerformance(new Vessel("V003", "Close Tie", 25.5000001, "Tanker"));

        List<Vessel> result = util.getHighPerformanceVessels();

        assertEquals(2, result.size());
        assertEquals("V002", result.get(0).getVesselId());
        assertEquals("V003", result.get(1).getVesselId());
    }

    @Test
    @DisplayName("Should return original Vessel instances and isolate returned list from internal fleet")
    void testResultReferencesAndListIsolation() {
        List<Vessel> result = vesselUtil.getHighPerformanceVessels();

        assertSame(vesselUtil.getVesselList().get(0), result.get(0));

        result.clear();
        assertEquals(3, vesselUtil.getVesselList().size());
        assertEquals(1, vesselUtil.getHighPerformanceVessels().size());
    }
}
