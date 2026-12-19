package com.example.jkhgg;

import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.tags.BlockTags;

public class Jkhgg implements ModInitializer {

	public static final String MOD_ID = "jkhgg";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: حجر أحمر يعطي Haste II عند حمله
	// النمط: أداة (معول، درجة ماسي) — عند التكسير: تنفيذ الأمر /_fill________2_____air_destroy + التأثير: بدون

	public static class HASTETool extends Item {
		public HASTETool(Item.Properties properties) {
			super(properties);
		}
		@Override
		public boolean postMine(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			if (!miner.level().isClientSide) {
				if (miner instanceof ServerPlayer sp) {
					sp.getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2), "_fill________2_____air_destroy");
				}
			}
			return super.postMine(stack, level, state, pos, miner);
		}
	}

	public static final ResourceKey<Item> HASTE_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("haste_block"));
	public static final Item HASTE_ITEM = registerItem(HASTE_ITEM_KEY, HASTETool::new, new Item.Properties()
			.tool(ToolMaterial.DIAMOND, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1.0F, -2.8F, 0.0F));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
				.register(output -> output.accept(HASTE_ITEM));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static Item registerItem(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
