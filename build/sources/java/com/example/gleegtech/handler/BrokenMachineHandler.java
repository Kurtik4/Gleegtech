package com.example.gleegtech.handler;

import com.example.gleegtech.BrokenMachines;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class BrokenMachineHandler {

    /** A broken machine can't be placed in the world (block interaction like opening chests still works). */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack held = event.entityPlayer.getHeldItem();
        if (BrokenMachines.isBroken(held)) {
            event.useItem = Event.Result.DENY;
        }
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (BrokenMachines.isBroken(event.itemStack)) {
            event.toolTip.add(EnumChatFormatting.RED + StatCollector.translateToLocal("gleegtech.tooltip.broken"));
            event.toolTip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("gleegtech.tooltip.repair"));
        }
    }
}
