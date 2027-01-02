package dev.anvilcraft.pigsplus.data.provider;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.item.GridAdapterItem;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.renderer.item.properties.numeric.CustomModelDataProperty;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/** 模型生成代码必须独立于注册类，避免专用服务端校验注册类时解析客户端类型。 */
public class AddonItemModels {
    public static void gridAdapter(DataGenContext<Item, GridAdapterItem> ctx, RegistrumItemModelGenerator generator) {
        var input = generator.createFlatItemModel(ctx.get(), ModelTemplates.FLAT_ITEM);
        var output = generator.createFlatItemModel(ctx.get(), "_out", ModelTemplates.FLAT_ITEM);
        generator.itemModelOutput.accept(ctx.get(), ItemModelUtils.rangeSelect(
            new CustomModelDataProperty(0),
            ItemModelUtils.plainModel(input),
            ItemModelUtils.override(ItemModelUtils.plainModel(output), GridAdapterItem.OUTPUT_MODE)
        ));
    }

    public static void brassSink(DataGenContext<Item, BlockItem> ctx, RegistrumItemModelGenerator generator) {
        generator.itemModelOutput.accept(ctx.get(), ItemModelUtils.tintedModel(
            AnvilCraftPigsPlus.of("block/brass_sink"), new Constant(0x3F76E4)
        ));
    }
}
