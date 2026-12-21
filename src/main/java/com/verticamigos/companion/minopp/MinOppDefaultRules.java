package com.verticamigos.companion.minopp;

import cn.zbx1425.minopp.game.TableRuleConfig;

public final class MinOppDefaultRules {
    private MinOppDefaultRules() {
    }

    public static TableRuleConfig create() {
        TableRuleConfig defaults = TableRuleConfig.DEFAULT;
        return new TableRuleConfig(
                defaults.stackingEnabled(),
                defaults.jumpInEnabled(),
                defaults.sevenRuleEnabled(),
                defaults.zeroRuleEnabled(),
                defaults.drawUntilMatch(),
                defaults.forcePlay(),
                true);
    }
}
