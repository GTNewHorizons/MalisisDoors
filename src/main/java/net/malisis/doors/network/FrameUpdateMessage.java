package net.malisis.doors.network;

import net.malisis.core.network.MalisisMessage;
import net.malisis.core.util.BlockState;
import net.malisis.core.util.TileEntityUtils;
import net.malisis.doors.MalisisDoors;
import net.malisis.doors.door.tileentity.MultiTile;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

@MalisisMessage
public class FrameUpdateMessage implements IMessageHandler<FrameUpdateMessage.Packet, IMessage> {

    public FrameUpdateMessage() {
        MalisisDoors.network.registerMessage(this, FrameUpdateMessage.Packet.class, Side.SERVER);
    }

    @Override
    public IMessage onMessage(FrameUpdateMessage.Packet message, MessageContext ctx) {
        EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        if (!TileEntityUtils.isInReach(player, message.blockX, message.blockY, message.blockZ)) return null;

        World world = player.worldObj;
        TileEntity tileEntity = world.getTileEntity(message.blockX, message.blockY, message.blockZ);
        if (tileEntity instanceof MultiTile bigDoorTE && canInteract(player, message)) {
            ItemStack held = player.getHeldItem();
            if (held == null) return null;
            Block block = Block.getBlockFromItem(held.getItem());
            if (block == Blocks.air) return null;

            bigDoorTE.setFrameState(
                new BlockState(message.blockX, message.blockY, message.blockZ, block, held.getItemDamage()));
        }
        return null;
    }

    /** Same checks as a normal right click on the door. */
    private static boolean canInteract(EntityPlayerMP player, Packet message) {
        if (!player.worldObj.canMineBlock(player, message.blockX, message.blockY, message.blockZ)) return false;

        PlayerInteractEvent event = ForgeEventFactory.onPlayerInteract(
            player,
            PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK,
            message.blockX,
            message.blockY,
            message.blockZ,
            1,
            player.worldObj);
        return !event.isCanceled() && event.useBlock != Event.Result.DENY;
    }

    public static void SendFrameUpdateMessage(TileEntity te) {
        MalisisDoors.network.sendToServer(new FrameUpdateMessage.Packet(te.xCoord, te.yCoord, te.zCoord));
    }

    public static class Packet implements IMessage {

        private int blockX;
        private int blockY;
        private int blockZ;

        public Packet() {}

        public Packet(int x, int y, int z) {
            this.blockX = x;
            this.blockY = y;
            this.blockZ = z;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.blockX = buf.readInt();
            this.blockY = buf.readInt();
            this.blockZ = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(this.blockX);
            buf.writeInt(this.blockY);
            buf.writeInt(this.blockZ);
        }
    }
}
