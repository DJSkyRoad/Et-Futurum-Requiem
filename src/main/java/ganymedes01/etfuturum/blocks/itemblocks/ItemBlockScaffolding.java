package ganymedes01.etfuturum.blocks.itemblocks;

import com.gtnewhorizon.gtnhlib.blockpos.BlockPos;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.util.DirectionUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockScaffolding extends ItemBlock {

    public ItemBlockScaffolding(Block block) {
        super(block);
        BlockPropertyRegistry.registerProperty(this, ((BlockScaffolding) block).BOTTOM);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean /*canBlockBePlacedOnSide*/func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack itemStack) {
        if (world.getBlock(x, y, z) instanceof BlockScaffolding) {
            return true;
        }
        return super.func_150936_a(world, x, y, z, side, player, itemStack);
    }

    @Override
    public boolean onItemUse(ItemStack itemStack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        BlockPos pos = new BlockPos(x, y, z);
        Block block = world.getBlock(x, y, z);
        if (!(block instanceof BlockScaffolding)) {
            return super.onItemUse(itemStack, player, world, x, y, z, side, hitX, hitY, hitZ);
        }

        ForgeDirection direction;
        ForgeDirection sideDirection = ForgeDirection.getOrientation(side);

        if (player.isSneaking()) {
            direction = /*context.isInside()*/ false ? sideDirection.getOpposite() : sideDirection;
        } else {
            direction = sideDirection == ForgeDirection.UP ? DirectionUtil.yawToDirection(player.rotationYaw).getOpposite() : ForgeDirection.UP;
        }

        int horizontalDistance = 0;
        BlockPos placementPos = pos.offset(direction);

        while (horizontalDistance < 7) {
            if (placementPos.y < 0 || placementPos.y >= world.getHeight()) {
                if (!world.isRemote && placementPos.y >= world.getHeight()) {
                    player.addChatMessage(new ChatComponentTranslation("build.tooHigh", world.getHeight()));
                }
                break;
            }

            Block replace = world.getBlock(placementPos.x, placementPos.y, placementPos.z);
            if (!(replace instanceof BlockScaffolding)) {
                if (replace.isReplaceable(world, placementPos.x, placementPos.y, placementPos.z)) {
                    return placeAt(itemStack, player, world, placementPos.x, placementPos.y, placementPos.z,
                            direction.ordinal(), hitX, hitY, hitZ);
                }
                break;
            }

            placementPos.set(placementPos.x + direction.offsetX, placementPos.y + direction.offsetY, placementPos.z + direction.offsetZ);
            if (direction.offsetY == 0) {
                horizontalDistance++;
            }
        }

        return false;
    }

    private boolean placeAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (stack.stackSize == 0 || !player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }
        int meta = field_150939_a.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, getMetadata(stack.getItemDamage()));
        
        if (placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, meta)) {
            Block.SoundType soundType = field_150939_a.stepSound;
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, soundType.func_150496_b(),
                    (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            --stack.stackSize;
        }
        return true;
    }
}
