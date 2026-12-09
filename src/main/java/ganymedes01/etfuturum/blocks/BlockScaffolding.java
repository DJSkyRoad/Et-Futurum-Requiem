package ganymedes01.etfuturum.blocks;

import com.gtnewhorizon.gtnhlib.blockpos.BlockPos;
import com.gtnewhorizon.gtnhlib.blockstate.core.BlockPropertyTrait;
import com.gtnewhorizon.gtnhlib.blockstate.properties.BooleanBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.properties.IntegerBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockScaffolding extends BaseBlock {

    private IIcon topIcon;
    private IIcon sideIcon;
    private IIcon bottomIcon;

    public static final IntegerBlockProperty.IntegerMetaBlockProperty DISTANCE
        = new IntegerBlockProperty.BitPackedIntegerMetaBlockProperty("distance", 0b0111, 0);
    public final BooleanBlockProperty BOTTOM;

    private static final ForgeDirection[] HORIZONTAL = {ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST};

    public BlockScaffolding() {
        super(Material.wood);
        setNames("scaffolding");
        setCreativeTab(EtFuturum.creativeTabBlocks);
        setHardness(0);
        setBlockSound(ModSounds.soundScaffolding);

        BlockPropertyRegistry.registerProperty(this, DISTANCE);

        BOTTOM = new BooleanBlockProperty() {

            @Override
            public String getName() {
                return "bottom";
            }

            @Override
            public boolean hasTrait(BlockPropertyTrait trait) {
                return trait == BlockPropertyTrait.SupportsStacks
                        || trait == BlockPropertyTrait.SupportsWorld;
            }

            @Override
            public Boolean getValue(IBlockAccess world, int x, int y, int z) {
                return DISTANCE.getValue(world, x, y, z) != 0 && world.getBlock(x, y - 1, z) != BlockScaffolding.this;
            }

            @Override
            public Boolean getValue(ItemStack stack) {
                return false;
            }
        };

        BlockPropertyRegistry.registerProperty(this, BOTTOM);
    }

    public static int getDistance(IBlockAccess world, BlockPos pos) {
        BlockPos relativePos = new BlockPos();
        Block blockBelow = world.getBlock(pos.x, pos.y - 1, pos.z);
        int distance = 7;
        if (blockBelow instanceof BlockScaffolding) {
            distance = DISTANCE.getIntValue(world, pos.x, pos.y - 1, pos.z);
        } else if (World.doesBlockHaveSolidTopSurface(world, pos.x, pos.y - 1, pos.z)) {
            return 0;
        }

        for (ForgeDirection direction : HORIZONTAL) {
            relativePos.set(pos.x + direction.offsetX, pos.y + direction.offsetY, pos.z + direction.offsetZ);
            Block relativeState = world.getBlock(relativePos.x, relativePos.y, relativePos.z);

            if (relativeState instanceof BlockScaffolding) {
                distance = Math.min(distance, DISTANCE.getIntValue(world, relativePos.x, relativePos.y, relativePos.z) + 1);
                if (distance == 1) {
                    break;
                }
            }
        }

        return distance;
    }

    @Override
    public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
        return DISTANCE.getMetaPrimitive(getDistance(worldIn, new BlockPos(x, y, z)), 0);
    }

    @Override
    public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
        return super.canPlaceBlockAt(worldIn, x, y, z) && getDistance(worldIn, new BlockPos(x, y, z)) < 7;
    }

    @Override
    public void onBlockAdded(World worldIn, int x, int y, int z) {
        if (!worldIn.isRemote) {
            worldIn.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public void updateTick(World worldIn, int x, int y, int z, Random random) {
        int meta = worldIn.getBlockMetadata(x, y, z);
        int newDistance = getDistance(worldIn, new BlockPos(x, y, z));
        int oldDistance = DISTANCE.getValue(worldIn, x , y, z);
        if (newDistance == 7) {
            if (oldDistance == 7) {
                EntityFallingBlock scaffolding = new EntityFallingBlock(worldIn, x + 0.5, y + 0.5, z + 0.5, this, meta);
                worldIn.spawnEntityInWorld(scaffolding);
            } else {
                worldIn.func_147480_a/*destroyBlock*/(x, y, z, true);
            }
        } else if (newDistance != oldDistance) {
            worldIn.setBlockMetadataWithNotify(x, y, z, DISTANCE.getMetaPrimitive(newDistance, meta), 3);
        }
    }

    @Override
    public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
        if (!worldIn.isRemote) {
            worldIn.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 0) {
            return bottomIcon;
        }
        if (side == 1) {
            return topIcon;
        }
        return sideIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.topIcon = reg.registerIcon(getTextureName() + "_top");
        this.sideIcon = reg.registerIcon(getTextureName() + "_side");
        this.bottomIcon = reg.registerIcon(getTextureName() + "_bottom");
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }
}
