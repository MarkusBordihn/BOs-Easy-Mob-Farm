package de.markusbordihn.easymobfarm.client.screen;

import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.menu.ModMenuTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientScreens {

  protected static final Logger log = LogManager.getLogger(Constants.LOG_NAME);
  private static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
    DependentDeferredRegister.createMenuScreens(Constants.MOD_ID);

  protected ClientScreens() {
  }

  public static void registerScreens(IEventBus modEventBus) {
    log.debug("{} Client Screens ...", Constants.LOG_REGISTER_PREFIX);

    MENU_SCREENS.registerScreen(ModMenuTypes.MOB_FARM_MENU, MobFarmScreenWrapper::new);
    MENU_SCREENS.registerScreen(ModMenuTypes.CARD_BINDER_MENU, CardBinderScreenWrapper::new);
    MENU_SCREENS.register(modEventBus);
  }
}
