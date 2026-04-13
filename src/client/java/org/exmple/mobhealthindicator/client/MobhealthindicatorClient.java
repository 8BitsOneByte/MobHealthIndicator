package org.exmple.mobhealthindicator.client;

import net.fabricmc.api.ClientModInitializer;

public class MobhealthindicatorClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBindingRegistry.register();
    }
}
