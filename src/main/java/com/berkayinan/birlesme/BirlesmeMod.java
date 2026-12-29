package com.berkayinan.birlesme;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(BirlesmeMod.ID)
public class BirlesmeMod {
    public static final String ID = "birlesme";
    // Seviye boyutlari: 1'den 7'ye
    public static final float[] BOYUT = {0.6f, 0.85f, 1.15f, 1.5f, 1.9f, 2.4f, 3.0f};
    private static final int[] RENK = {0xEEEEEE, 0x4B1C9A, 0x8B1A1A, 0x1C3A9A, 0xC2367A, 0x117A80, 0xB85A14};

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final List<RegistryObject<EntityType<Karakter>>> KARAKTERLER = new ArrayList<>();
    private static final List<RegistryObject<Item>> YUMURTALAR = new ArrayList<>();

    static {
        for (int i = 0; i < BOYUT.length; i++) {
            final String ad = "k" + (i + 1);
            final float s = BOYUT[i];
            final int renk = RENK[i];
            RegistryObject<EntityType<Karakter>> tip = ENTITIES.register(ad, () ->
                    EntityType.Builder.of(Karakter::new, MobCategory.CREATURE)
                            .sized(0.6f * s, 1.8f * s)
                            .build(ad));
            KARAKTERLER.add(tip);
            YUMURTALAR.add(ITEMS.register(ad + "_egg", () ->
                    new ForgeSpawnEggItem(tip, renk, 0x222222, new Item.Properties())));
        }
    }

    public BirlesmeMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::ozellikler);
        bus.addListener(this::sekme);
    }

    private void ozellikler(EntityAttributeCreationEvent e) {
        KARAKTERLER.forEach(t -> e.put(t.get(), Karakter.ozellikler().build()));
    }

    private void sekme(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            YUMURTALAR.forEach(y -> e.accept(y.get()));
        }
    }
}
