package com.example.audioaulas;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ExampleUnitTest {

    @Test
    public void formatarTempo_formataSegundosEMinutosCorretamente() {
        assertEquals("00:00", MainActivity.formatarTempo(0));
        assertEquals("00:25", MainActivity.formatarTempo(25_000));
        assertEquals("00:45", MainActivity.formatarTempo(45_000));
        assertEquals("01:20", MainActivity.formatarTempo(80_000));
        assertEquals("01:40", MainActivity.formatarTempo(100_000));
        assertEquals("00:00", MainActivity.formatarTempo(-500));
    }
}
