/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cburch.logisim.comp.EndData;
import com.cburch.logisim.data.Location;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.Instance;
import org.junit.jupiter.api.Test;

/** Tests for the TTL 74126 quad 2-input open-collector NAND gate. */
class Ttl74126Test {
  /** {input A, input B, output Y} port indexes for each gate. */
  private static final int[][] GATES = {
    {Ttl74126.PORT_INDEX_1G, Ttl74126.PORT_INDEX_1A, Ttl74126.PORT_INDEX_1Y},
    {Ttl74126.PORT_INDEX_2G, Ttl74126.PORT_INDEX_2A, Ttl74126.PORT_INDEX_2Y},
    {Ttl74126.PORT_INDEX_3G, Ttl74126.PORT_INDEX_3A, Ttl74126.PORT_INDEX_3Y},
    {Ttl74126.PORT_INDEX_4G, Ttl74126.PORT_INDEX_4A, Ttl74126.PORT_INDEX_4Y}
  };

  @Test
  void usesPhysicalPinoutAndKeepsPowerPortsLast() {
    final var gate = new Ttl74126();
    final var hiddenPower = TtlTestInstanceState.createInstance(gate, false);

    assertEquals(12, hiddenPower.getPorts().size());
    // Bottom row, pins 1-6: the output is the first pin of each gate.
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_1G, 10, 30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_1A, 30, 30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_1Y, 50, 30, EndData.OUTPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_2G, 70, 30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_2A, 90, 30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_2Y, 110, 30, EndData.OUTPUT_ONLY);
    // Top row, pins 8-13.
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_3Y, 130, -30, EndData.OUTPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_3A, 110, -30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_3G, 90, -30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_4Y, 70, -30, EndData.OUTPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_4A, 50, -30, EndData.INPUT_ONLY);
    assertPort(hiddenPower, Ttl74126.PORT_INDEX_4G, 30, -30, EndData.INPUT_ONLY);

    final var shownPower = TtlTestInstanceState.createInstance(gate, true);
    assertEquals(14, shownPower.getPorts().size());
    assertPort(shownPower, 12, 130, 30, EndData.INPUT_ONLY); // Physical pin 7: GND
    assertPort(shownPower, 13, 10, -30, EndData.INPUT_ONLY); // Physical pin 14: VCC
  }

  @Test
  void eachGateDrivesLowOnlyWhenBothInputsAreHigh() {
    final var gate = new Ttl74126();
    final var state = new TtlTestInstanceState(gate, false);
    final var levels = new Value[] {Value.FALSE, Value.TRUE};

    for (final var pins : GATES) {
      for (final var g : levels) {
        for (final var a : levels) {
          driveAllLow(state);
          state.setPortValue(pins[0], g);
          state.setPortValue(pins[1], a);
          gate.propagate(state);
          final var expected = (g == Value.FALSE) ? Value.UNKNOWN : a;
          assertEquals(expected, state.getPortValue(pins[2]));
          assertOtherOutputs(state, pins[2], Value.UNKNOWN);
        }
      }
    }
  }

  @Test
  void unsettledInputThatDecidesTheOutputMakesItError() {
    final var gate = new Ttl74126();
    final var state = new TtlTestInstanceState(gate, false);

    for (final var unsettled : new Value[] {Value.UNKNOWN, Value.ERROR}) {
      driveAllLow(state);
      state.setPortValue(Ttl74126.PORT_INDEX_1G, Value.TRUE);
      state.setPortValue(Ttl74126.PORT_INDEX_1A, unsettled);
      gate.propagate(state);
      assertEquals(Value.ERROR, state.getPortValue(Ttl74126.PORT_INDEX_1Y));
      assertOtherOutputs(state, Ttl74126.PORT_INDEX_1Y, Value.UNKNOWN);
    }
  }

  @Test
  void invalidExposedPowerInputsMakeOutputsUnknown() {
    final var gate = new Ttl74126();
    final var state = new TtlTestInstanceState(gate, true);
    state.setPortValue(12, Value.FALSE);
    state.setPortValue(13, Value.TRUE);
    driveFirstGateHigh(state);
    gate.propagate(state);
    assertEquals(Value.TRUE, state.getPortValue(Ttl74126.PORT_INDEX_1Y));

    state.setPortValue(13, Value.FALSE);
    gate.propagate(state);
    assertUnknownOutputs(state);

    state.setPortValue(13, Value.TRUE);
    driveFirstGateHigh(state);
    gate.propagate(state);
    assertEquals(Value.TRUE, state.getPortValue(Ttl74126.PORT_INDEX_1Y));

    state.setPortValue(12, Value.TRUE);
    gate.propagate(state);
    assertUnknownOutputs(state);
  }

  private static void assertPort(Instance instance, int index, int x, int y, int type) {
    assertEquals(Location.create(x, y, false), instance.getPortLocation(index));
    assertEquals(type, instance.getPorts().get(index).getType());
  }

  private static void driveAllLow(TtlTestInstanceState state) {
    for (final var pins : GATES) {
      state.setPortValue(pins[0], Value.FALSE);
      state.setPortValue(pins[1], Value.FALSE);
    }
  }

  private static void driveFirstGateHigh(TtlTestInstanceState state) {
    driveAllLow(state);
    state.setPortValue(Ttl74126.PORT_INDEX_1G, Value.TRUE);
    state.setPortValue(Ttl74126.PORT_INDEX_1A, Value.TRUE);
  }

  private static void assertOtherOutputs(TtlTestInstanceState state, int driven, Value expected) {
    for (final var pins : GATES) {
      if (pins[2] != driven) {
        assertEquals(expected, state.getPortValue(pins[2]));
      }
    }
  }

  private static void assertUnknownOutputs(TtlTestInstanceState state) {
    for (final var pins : GATES) {
      assertEquals(Value.UNKNOWN, state.getPortValue(pins[2]));
    }
  }
}