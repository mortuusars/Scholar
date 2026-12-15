package io.github.mortuusars.scholar.neoforge;

import io.github.mortuusars.scholar.Config;
import io.github.mortuusars.scholar.Scholar;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(Scholar.ID)
public class ScholarNeoForge {
    public ScholarNeoForge(ModContainer container) {
        Scholar.init();

        container.registerConfig(ModConfig.Type.LOCAL, Config.Common.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, Config.Client.SPEC);

        if (FMLEnvironment.getDist().isClient()) {
            ScholarNeoForgeClient.init(container);
        }
    }
}
