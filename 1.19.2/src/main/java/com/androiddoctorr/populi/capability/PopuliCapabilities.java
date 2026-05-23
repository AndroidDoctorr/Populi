package com.androiddoctorr.populi.capability;

import com.androiddoctorr.populi.Populi;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Holds the capability token after Forge registers {@link IPopuliVillagerData}.
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PopuliCapabilities {

    public static final Capability<IPopuliVillagerData> POPULI_VILLAGER =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private PopuliCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(IPopuliVillagerData.class);
    }

    public static ResourceLocation villagerCapabilityKey() {
        return ResourceLocation.fromNamespaceAndPath(Populi.MODID, "populi_villager");
    }
}
