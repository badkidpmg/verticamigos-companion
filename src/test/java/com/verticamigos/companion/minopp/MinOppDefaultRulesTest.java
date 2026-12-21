package com.verticamigos.companion.minopp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.zbx1425.minopp.game.TableRuleConfig;
import org.junit.jupiter.api.Test;

class MinOppDefaultRulesTest {
    @Test
    void keepsMinoppDefaultsAndEnablesWildDrawFourFreeUse() {
        TableRuleConfig upstream = TableRuleConfig.DEFAULT;
        TableRuleConfig actual = MinOppDefaultRules.create();

        assertTrue(actual.wildDrawFourFreeUse());
        assertEquals(upstream.stackingEnabled(), actual.stackingEnabled());
        assertEquals(upstream.jumpInEnabled(), actual.jumpInEnabled());
        assertEquals(upstream.sevenRuleEnabled(), actual.sevenRuleEnabled());
        assertEquals(upstream.zeroRuleEnabled(), actual.zeroRuleEnabled());
        assertEquals(upstream.drawUntilMatch(), actual.drawUntilMatch());
        assertEquals(upstream.forcePlay(), actual.forcePlay());
    }
}
