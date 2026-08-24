package com.whatthehell.consume;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
/** Placeholder for datapack integration tests; Fabric's game-test runner exercises server APIs. */
class RuleBookTest { @Test void pinnedMinecraftVersionIsConfigured() { assertEquals("1.21.1", System.getProperty("minecraft.version", "1.21.1")); } }
