/*
 * The MIT License (MIT) Copyright (c) 2014 Ordinastie Permission is hereby granted, free of charge, to any person
 * obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software
 * without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions: The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software. THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE
 * AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.malisis.core.util;

import net.malisis.core.client.gui.MalisisGui;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Utility class for {@link TileEntity}.
 *
 * @author Ordinastie
 */
public class TileEntityUtils {

    /**
     * Gets the {@link TileEntity} of type <b>T</b> at the specified {@link BlockPos}.<br>
     * If no <code>TileEntity</code> was found at the coordinates, or if the <code>TileEntity</code> is not of type
     * <b>T</b>, returns <code>null</code> instead.
     *
     * @param <T>   the generic type
     * @param clazz the clazz
     * @param world the world
     * @param pos   the pos
     * @return the tile entity
     */
    public static <T> T getTileEntity(Class<T> clazz, IBlockAccess world, BlockPos pos) {
        return getTileEntity(clazz, world, pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Gets the {@link TileEntity} of type <b>T</b> at the specified coordinates.<br>
     * If no <code>TileEntity</code> was found at the coordinates, or if the <code>TileEntity</code> is not of type
     * <b>T</b>, returns <code>null</code> instead.
     *
     * @param <T>   type of TileEntity requested
     * @param clazz the class of the TileEntity
     * @param world the world
     * @param x     the x
     * @param y     the y
     * @param z     the z
     * @return the tile entity at the coordinates, or null if no tile entity, or not of type T
     */
    public static <T> T getTileEntity(Class<T> clazz, IBlockAccess world, int x, int y, int z) {
        if (world == null) return null;

        TileEntity te = world.getTileEntity(x, y, z);
        if (te == null) return null;

        try {
            return clazz.cast(te);
        } catch (ClassCastException e) {
            // MalisisCore.log.error("Tried to get {} at {},{},{}, but found {} instead.", clazz.getSimpleName(), x,
            // y, z, te.getClass()
            // .getSimpleName());
            return null;
        }
    }

    /**
     * Checks whether the player is close enough to the block to use it.
     */
    public static boolean isInReach(EntityPlayerMP player, int x, int y, int z) {
        double reach = Math.max(8, player.theItemInWorldManager.getBlockReachDistance() + 1);
        return player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) <= reach * reach;
    }

    /**
     * Same checks as a normal right click on the block.
     */
    public static boolean canInteract(EntityPlayerMP player, int x, int y, int z) {
        if (!player.worldObj.canMineBlock(player, x, y, z)) return false;

        PlayerInteractEvent event = ForgeEventFactory
            .onPlayerInteract(player, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, x, y, z, 1, player.worldObj);
        return !event.isCanceled() && event.useBlock != Event.Result.DENY;
    }

    /**
     * Notifies the currently opened {@link MalisisGui} to update.
     *
     * @param te the {@link TileEntity} linked to the MalisisGui
     */
    @SideOnly(Side.CLIENT)
    public static void updateGui(TileEntity te) {
        if (Minecraft.getMinecraft().currentScreen instanceof MalisisGui malisisGui) {
            if (malisisGui.getTileEntity() != null && malisisGui.getTileEntity() == te) {
                malisisGui.updateGui();
            }
        }
    }
}
