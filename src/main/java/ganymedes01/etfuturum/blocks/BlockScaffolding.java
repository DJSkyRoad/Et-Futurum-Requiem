package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public class BlockScaffolding extends BaseBlock {

    private IIcon topIcon;
    private IIcon sideIcon;
    private IIcon bottomIcon;

    public BlockScaffolding() {
        super(Material.wood);
        setNames("scaffolding");
        setCreativeTab(EtFuturum.creativeTabBlocks);
        setHardness(0);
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
