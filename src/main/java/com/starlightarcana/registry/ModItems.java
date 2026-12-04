package com.starlightarcana.registry;

import com.starlightarcana.StarlightArcana;
import com.starlightarcana.item.StarlightStaffItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = StarlightArcana.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, StarlightArcana.MODID);

    public static final RegistryObject<Item> STARLIGHT_STAFF = ITEMS.register("starlight_staff",
            () -> new StarlightStaffItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)));

    /** 塞进原版的「战斗」页，省得自己建一个创造模式分页 */
    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(STARLIGHT_STAFF);
        }
    }
}
