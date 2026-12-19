package com.verticamigos.companion.client;

import com.verticamigos.companion.config.CompanionConfig;
import com.verticamigos.companion.config.CompanionConfigManager;
import com.verticamigos.companion.config.SlideHudMode;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CompanionConfigScreen {
    private CompanionConfigScreen() {
    }

    public static Screen create(Screen parent) {
        CompanionConfig config = CompanionConfigManager.get();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable("verticamigoscompanion.config.title"))
                .setSavingRunnable(CompanionConfigManager::save);

        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory slideCategory = builder.getOrCreateCategory(
                Text.translatable("verticamigoscompanion.config.category.slide"));

        slideCategory.addEntry(entries.startEnumSelector(
                        Text.translatable("verticamigoscompanion.config.slideHudMode"),
                        SlideHudMode.class,
                        config.slide.hudMode)
                .setDefaultValue(SlideHudMode.CONTEXTUAL)
                .setEnumNameProvider(value -> Text.translatable(((SlideHudMode) value).translationKey()))
                .setTooltipSupplier((SlideHudMode value) -> Optional.of(new Text[] {
                        Text.translatable(value.tooltipKey())
                }))
                .setSaveConsumer(value -> config.slide.hudMode = value)
                .build());

        return builder.build();
    }
}
