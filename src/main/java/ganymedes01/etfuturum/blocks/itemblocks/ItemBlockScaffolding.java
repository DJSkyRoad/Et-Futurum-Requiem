package ganymedes01.etfuturum.blocks.itemblocks;

import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

public class ItemBlockScaffolding extends ItemBlock {

    public ItemBlockScaffolding(Block block) {
        super(block);
        BlockPropertyRegistry.registerProperty(this, ((BlockScaffolding) block).BOTTOM);
    }
}
