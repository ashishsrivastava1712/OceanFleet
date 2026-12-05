package com.oceanfleet.util;

import com.oceanfleet.model.Vessel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("VesselUtil Storage, Search & Defensive Copying Unit Tests")
class VesselUtilTest {

    private VesselUtil vesselUtil;
    private Vessel vessel1;
    private Vessel vessel2;
    private Vessel vessel3;

    @BeforeEach
    void setUp() {
        vesselUtil = new VesselUtil();

        vessel1 = new Vessel("V001", "Sea King", 25.5, "Cargo");
        vessel2 = new Vessel("V002", "Ocean Star", 18.0, "Tanker");
        vessel3 = new Vessel("V003", "Wave Rider", 22.3, "Cruise");

        vesselUtil.addVesselPerformance(vessel1);
        vesselUtil.addVesselPerformance(vessel2);
        vesselUtil.addVesselPerformance(vessel3);
    }

    @Test
    @DisplayName("Should initialize with a non-null empty vessel list")
    void testVesselListInitiallyEmpty() {
        VesselUtil emptyUtil = new VesselUtil();

        assertNotNull(emptyUtil.getVesselList());
        assertTrue(emptyUtil.getVesselList().isEmpty());
    }

    @Test
    @DisplayName("Should add a single vessel and retain object reference")
    void testAddSingleVessel() {
        VesselUtil util = new VesselUtil();
        Vessel vessel = new Vessel("V001", "Sea King", 25.5, "Cargo");

        util.addVesselPerformance(vessel);

        assertEquals(1, util.getVesselList().size());
        assertSame(vessel, util.getVesselList().get(0));
    }

    @Test
    @DisplayName("Should store multiple vessels while preserving exact insertion order")
    void testAddMultipleVesselsAndMaintainInsertionOrder() {
        List<Vessel> vessels = vesselUtil.getVesselList();

        assertEquals(3, vessels.size());
        assertEquals("V001", vessels.get(0).getVesselId());
        assertEquals("V002", vessels.get(1).getVesselId());
        assertEquals("V003", vessels.get(2).getVesselId());
    }

    @Test
    @DisplayName("Should safely reset internal list to empty when setVesselList(null) is called")
    void testSetVesselListWithNullResetsToEmptyList() {
        vesselUtil.setVesselList(null);

        assertNotNull(vesselUtil.getVesselList());
        assertTrue(vesselUtil.getVesselList().isEmpty());
        assertNull(vesselUtil.getVesselById("V001"));
    }

    @Test
    @DisplayName("Should create defensive copy on setVesselList so mutating passed-in list has no effect")
    void testMutatingPassedInListDoesNotCorruptInternalFleet() {
        List<Vessel> externalList = new ArrayList<>();
        Vessel horizon = new Vessel("V004", "Blue Horizon", 30.0, "Cargo");
        externalList.add(horizon);

        vesselUtil.setVesselList(externalList);
        assertNotSame(externalList, vesselUtil.getVesselList());

        // Mutate the caller's list with add, set, and clear
        externalList.add(new Vessel("V005", "Ghost Ship", 10.0, "Tug"));
        externalList.set(0, new Vessel("V999", "Replaced", 99.0, "Patrol"));
        externalList.clear();

        List<Vessel> internalSnapshot = vesselUtil.getVesselList();
        assertEquals(1, internalSnapshot.size());
        assertSame(horizon, internalSnapshot.get(0));
    }

    @Test
    @DisplayName("Should return defensive copy from getVesselList so mutating returned list has no effect")
    void testMutatingReturnedListDoesNotCorruptInternalFleet() {
        List<Vessel> snapshot1 = vesselUtil.getVesselList();
        List<Vessel> snapshot2 = vesselUtil.getVesselList();

        assertNotSame(snapshot1, snapshot2);

        snapshot1.add(new Vessel("V999", "Intruder", 40.0, "Naval"));
        snapshot1.remove(0);
        snapshot1.clear();

        List<Vessel> afterMutation = vesselUtil.getVesselList();
        assertEquals(3, afterMutation.size());
        assertEquals("V001", afterMutation.get(0).getVesselId());
        assertEquals("V002", afterMutation.get(1).getVesselId());
        assertEquals("V003", afterMutation.get(2).getVesselId());
    }

    @Test
    @DisplayName("Should retrieve first, middle, and last vessels by exact ID")
    void testGetVesselByIdForAllPositions() {
        assertSame(vessel1, vesselUtil.getVesselById("V001"));
        assertSame(vessel2, vesselUtil.getVesselById("V002"));
        assertSame(vessel3, vesselUtil.getVesselById("V003"));
        assertEquals("Ocean Star", vesselUtil.getVesselById("V002").getVesselName());
    }

    @ParameterizedTest(name = "Should return null for missing, case-mismatched, or blank ID: \"{0}\"")
    @ValueSource(strings = {"V004", "UNKNOWN", "v001", "v002", "V001 ", " V001", "", "   "})
    void testGetVesselByIdReturnsNullForNonMatchingIds(String queryId) {
        assertNull(vesselUtil.getVesselById(queryId));
    }

    @Test
    @DisplayName("Should return null when searching with null vessel ID")
    void testGetVesselByIdWithNullQuery() {
        assertNull(vesselUtil.getVesselById(null));
    }

    @Test
    @DisplayName("Should return null when searching inside an empty fleet")
    void testSearchInEmptyVesselList() {
        VesselUtil emptyUtil = new VesselUtil();

        assertNull(emptyUtil.getVesselById("V001"));
    }

    @Test
    @DisplayName("Should safely skip null vessel entries and vessels with null IDs during lookup")
    void testSearchSkipsNullEntriesAndNullVesselIds() {
        VesselUtil util = new VesselUtil();
        Vessel nullIdVessel = new Vessel(null, "Unregistered", 12.0, "Barge");
        Vessel validVessel = new Vessel("V007", "Silver Arrow", 28.0, "Ferry");

        util.addVesselPerformance(null);
        util.addVesselPerformance(nullIdVessel);
        util.addVesselPerformance(validVessel);

        assertSame(validVessel, util.getVesselById("V007"));
        assertNull(util.getVesselById("V008"));
        assertNull(util.getVesselById(null));
    }

    @Test
    @DisplayName("Should return the first matching vessel when duplicate IDs exist")
    void testDuplicateVesselIdReturnsFirstMatch() {
        Vessel duplicate = new Vessel("V002", "Ocean Star II", 31.0, "Cargo");
        vesselUtil.addVesselPerformance(duplicate);

        Vessel result = vesselUtil.getVesselById("V002");

        assertSame(vessel2, result);
        assertEquals("Ocean Star", result.getVesselName());
    }
}
