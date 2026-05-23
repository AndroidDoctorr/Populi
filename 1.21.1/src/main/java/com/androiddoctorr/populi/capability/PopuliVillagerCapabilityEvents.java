package com.androiddoctorr.populi.capability;

import com.androiddoctorr.populi.Populi;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Attaches the Populi capability to vanilla villagers only (Phase A).
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PopuliVillagerCapabilityEvents {

    private PopuliVillagerCapabilityEvents() {
    }

    @SubscribeEvent
    public static void onAttachEntity(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Villager) {
            event.addCapability(
                    PopuliCapabilities.villagerCapabilityKey(),
                    new PopuliVillagerCapabilityProvider()
            );
        }
    }
}
