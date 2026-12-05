package com.oceanfleet.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Vessel Entity Model Unit Tests")
class VesselTest {

    @Test
    @DisplayName("Should initialize default null strings and 0.0 speed in no-arg constructor")
    void testNoArgumentConstructor() {
        Vessel vessel = new Vessel();

        assertNull(vessel.getVesselId());
        assertNull(vessel.getVesselName());
        assertEquals(0.0, vessel.getAverageSpeed(), 1e-9);
        assertNull(vessel.getVesselType());
    }

    @Test
    @DisplayName("Should populate all attributes via fully-parameterized constructor")
    void testParameterizedConstructor() {
        Vessel vessel = new Vessel("V001", "Sea King", 25.5, "Cargo");

        assertEquals("V001", vessel.getVesselId());
        assertEquals("Sea King", vessel.getVesselName());
        assertEquals(25.5, vessel.getAverageSpeed(), 1e-9);
        assertEquals("Cargo", vessel.getVesselType());
    }

    @Test
    @DisplayName("Should update and retrieve all attributes via getters and setters")
    void testSettersAndGetters() {
        Vessel vessel = new Vessel();

        vessel.setVesselId("V002");
        vessel.setVesselName("Ocean Star");
        vessel.setAverageSpeed(18.0);
        vessel.setVesselType("Tanker");

        assertEquals("V002", vessel.getVesselId());
        assertEquals("Ocean Star", vessel.getVesselName());
        assertEquals(18.0, vessel.getAverageSpeed(), 1e-9);
        assertEquals("Tanker", vessel.getVesselType());
    }

    @Test
    @DisplayName("Should selectively mutate fields without corrupting unchanged attributes")
    void testUpdateExistingVesselDetailsPreservesOtherFields() {
        Vessel vessel = new Vessel("V001", "Sea King", 25.5, "Cargo");

        vessel.setVesselName("Sea King Updated");
        vessel.setAverageSpeed(30.0);

        assertEquals("V001", vessel.getVesselId());
        assertEquals("Sea King Updated", vessel.getVesselName());
        assertEquals(30.0, vessel.getAverageSpeed(), 1e-9);
        assertEquals("Cargo", vessel.getVesselType());
    }

    @ParameterizedTest(name = "Should accurately store speed value: {0} knots")
    @ValueSource(doubles = {0.0, 0.001, 14.25, 19.875, 32.456789, 100.0, -5.5})
    void testDecimalZeroAndEdgeSpeeds(double speed) {
        Vessel vessel = new Vessel("V010", "Precision Craft", speed, "Research");

        assertEquals(speed, vessel.getAverageSpeed(), 1e-12);

        vessel.setAverageSpeed(0.0);
        assertEquals(0.0, vessel.getAverageSpeed(), 1e-12);
    }

    @ParameterizedTest(name = "id=\"{0}\", name=\"{1}\", type=\"{2}\"")
    @CsvSource({
            "'', '', ''",
            "'   ', '   ', '   '",
            "'MV-007', 'Atlantic Star #7', 'Bulk Carrier / Panamax'",
            "'V999', 'SS Poseidon (Refit)', 'Ultra Large Crude Carrier'"
    })
    @DisplayName("Should preserve empty, whitespace, and special-character edge strings")
    void testEdgeStringAttributes(String id, String name, String type) {
        Vessel vessel = new Vessel(id, name, 21.75, type);

        assertEquals(id, vessel.getVesselId());
        assertEquals(name, vessel.getVesselName());
        assertEquals(type, vessel.getVesselType());
    }

    @Test
    @DisplayName("Should allow resetting string fields to null via setters")
    void testSettingFieldsToNull() {
        Vessel vessel = new Vessel("V001", "Sea King", 25.5, "Cargo");

        vessel.setVesselId(null);
        vessel.setVesselName(null);
        vessel.setVesselType(null);

        assertNull(vessel.getVesselId());
        assertNull(vessel.getVesselName());
        assertNull(vessel.getVesselType());
        assertEquals(25.5, vessel.getAverageSpeed(), 1e-9);
    }

    @Test
    @DisplayName("Should keep separate Vessel instances completely independent")
    void testInstanceIndependence() {
        Vessel first = new Vessel("V001", "Sea King", 25.5, "Cargo");
        Vessel second = new Vessel("V002", "Ocean Star", 18.0, "Tanker");

        first.setAverageSpeed(40.0);

        assertNotSame(first, second);
        assertEquals(40.0, first.getAverageSpeed(), 1e-9);
        assertEquals(18.0, second.getAverageSpeed(), 1e-9);
    }
}
