/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;

/**
 * TTL 74x126: quad bus buffer, three-state outputs
 *
 * <p>Model based on the
 * <a href="https://www.ti.com/lit/ds/symlink/sn74ls126a.pdf">74LS126 datasheet</a>.
 * These bus buffers feature three-state outputs that, when enabled, have the low
 * impedance characteristics of a TTL output with additional drive capability at high
 * logic levels to permit driving heavily loaded bus lines without external pullup
 * resistors. When disabled, both output transistors are turned off, presenting a
 * high-impedance state to the bus so the output will act neither as a significant
 * load nor as a driver. The outputs are disabled when G is low.
 */
public class Ttl74126 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74126";

  public static final int PORT_INDEX_1G = 0;
  public static final int PORT_INDEX_1A = 1;
  public static final int PORT_INDEX_1Y = 2;
  public static final int PORT_INDEX_2G = 3;
  public static final int PORT_INDEX_2A = 4;
  public static final int PORT_INDEX_2Y = 5;
  public static final int PORT_INDEX_3Y = 6;
  public static final int PORT_INDEX_3A = 7;
  public static final int PORT_INDEX_3G = 8;
  public static final int PORT_INDEX_4Y = 9;
  public static final int PORT_INDEX_4A = 10;
  public static final int PORT_INDEX_4G = 11;

  private static final byte[] OUTPUT_PINS = {3, 6, 8, 11};

  public Ttl74126() {
    super(_ID, (byte) 14, new byte[] {3, 6, 8, 11}, true, null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    final var portwidth = 15;
    final var portheight = 8;
    final var youtput = y + (up ? 20 : 40);
    Drawgates.paintBuffer(g, x + 50, youtput, portwidth, portheight);
    // output line
    Drawgates.paintOutputgate(g, x + 50, y, x + 45, youtput, up, height);
    // input line
    Drawgates.paintSingleInputgate(g, x + 30, y, x + 35, youtput, up, height);
    // enable line
    if (!up) {
      Drawgates.paintSingleInputgate(g, x + 10, y, x + 41, youtput - 7, up, height);
      g.drawLine(x + 41, youtput - 2, x + 41, youtput - 7);
    } else {
      Drawgates.paintSingleInputgate(g, x + 10, y, x + 41, youtput + 7, up, height);
      g.drawLine(x + 41, youtput + 2, x + 41, youtput + 7);
    }
  }

  @Override
  public void propagateTtl(InstanceState state) {
    for (var i = 2; i < 6; i += 3) {

      if (state.getPortValue(i - 2) == Value.TRUE) state.setPort(i, state.getPortValue(i - 1), 1);
      else state.setPort(i, Value.UNKNOWN, 1);
    }
    for (var i = 6; i < 11; i += 3) {
      if (state.getPortValue(i + 2) == Value.TRUE) state.setPort(i, state.getPortValue(i + 1), 1);
      else state.setPort(i, Value.UNKNOWN, 1);
    }
  }
}
