package ganymedes01.etfuturum.blocks;

import com.gtnewhorizon.gtnhlib.blockstate.core.BlockPropertyTrait;
import com.gtnewhorizon.gtnhlib.blockstate.properties.BooleanBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockScaffolding extends BaseBlock {

    private IIcon topIcon;
    private IIcon sideIcon;
    private IIcon bottomIcon;

    public final BooleanBlockProperty BOTTOM;

    public BlockScaffolding() {
        super(Material.wood);
        setNames("scaffolding");
        setCreativeTab(EtFuturum.creativeTabBlocks);
        setHardness(0);
        setBlockSound(ModSounds.soundScaffolding);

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
                return true; // for now
            }

            @Override
            public Boolean getValue(ItemStack stack) {
                return false;
            }
        };

        BlockPropertyRegistry.registerProperty(this, BOTTOM);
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
