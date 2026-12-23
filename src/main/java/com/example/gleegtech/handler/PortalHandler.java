package com.example.gleegtech.handler;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.example.gleegtech.BetweenlandsCompat;
import com.example.gleegtech.ModItems;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Right-click any sapling with a bucket of liquid shit: opens a portal to The Betweenlands (the same portal tree
 * the Swamp Talisman creates) and uses up the shit.
 */
public class PortalHandler {

    /** A bucket click sends two packets (block click, then "use item"); this stops the 2nd one from spilling. */
    private final Map<UUID, Long> clientSuppress = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, Long> serverSuppress = new ConcurrentHashMap<UUID, Long>();

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (!BetweenlandsCompat.isLoaded()) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != ModItems.bucketShit) {
            return;
        }
        World world = player.worldObj;
        Map<UUID, Long> suppress = world.isRemote ? clientSuppress : serverSuppress;
        long now = world.getTotalWorldTime();

        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
            Long until = suppress.get(player.getUniqueID());
            if (until != null && now <= until.longValue()) {
                event.useItem = Event.Result.DENY;
                event.setCanceled(true);
            }
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!BetweenlandsCompat.isSapling(world, event.x, event.y, event.z)) {
            return;
        }

        suppress.put(player.getUniqueID(), Long.valueOf(now + 3L));
        if (world.isRemote) {
            return; // the server decides; the client keeps its normal flow so the click packet is still sent
        }
        event.setCanceled(true);
        openPortal(player, world, event.x, event.y, event.z, event.face, held);
    }

    private void openPortal(EntityPlayer player, World world, int x, int y, int z, int face, ItemStack held) {
        if (!player.canPlayerEdit(x, y, z, face, held)) {
            return;
        }
        if (!BetweenlandsCompat.createPortalTree(world, x, y, z)) {
            player.addChatMessage(new ChatComponentTranslation("talisman.noplace"));
            return;
        }
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "thebetweenlands:portalActivate", 1.0F,
                world.rand.nextFloat() * 0.1F + 0.9F);

        // same as the Swamp Talisman: lift nearby players so they are not buried by the growing tree
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - 9, y, z - 9, x + 9, y + 16, z + 9);
        List nearby = world.getEntitiesWithinAABB(EntityPlayer.class, box);
        for (Object o : nearby) {
            EntityPlayer p = (EntityPlayer) o;
            p.mountEntity(null);
            if (p instanceof EntityPlayerMP) {
                ((EntityPlayerMP) p).playerNetServerHandler.setPlayerLocation(x + 0.5D, y + 2.0D, z + 0.5D,
                        p.rotationYaw, p.rotationPitch);
            }
        }

        // use up the shit
        if (!player.capabilities.isCreativeMode) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
            player.inventoryContainer.detectAndSendChanges();
        }
    }
}
