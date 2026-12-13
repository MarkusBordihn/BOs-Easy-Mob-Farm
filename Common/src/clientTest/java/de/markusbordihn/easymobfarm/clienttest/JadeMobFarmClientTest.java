/*
 * Copyright 2026 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.easymobfarm.clienttest;

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.EnabledIfModLoaded;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.GameLog;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@EnabledIfModLoaded("jade")
class JadeMobFarmClientTest extends ClientTestBase {

  private static final GameLog.Mark GAME_START = new GameLog.Mark(0);
  private static final String JADE_CONFIG_BINDING = "key.jade.config";
  private static final String JADE_HOME_CONFIG_SCREEN_CLASS = "snownee.jade.gui.HomeConfigScreen";
  private static final Pattern MOB_FARM_PLUGIN_LOADED =
      Pattern.compile(
          "Start loading plugin (at|from) ("
              + Pattern.quote("de.markusbordihn.easymobfarm.compat.jade.EasyMobFarmJadePlugin")
              + "|Easy Mob Farm)");

  @Test
  @DisplayName("Jade loads the Easy Mob Farm plugin")
  void jadeLoadsMobFarmPlugin() {
    client.awaitLogLine(GAME_START, MOB_FARM_PLUGIN_LOADED);
  }

  @Test
  @DisplayName("Jade config key opens the Jade settings in a world with Easy Mob Farm")
  void jadeConfigKeyOpensSettings() {
    client.closeAllScreens();
    client.pressBindingAndAwaitScreen(
        JADE_CONFIG_BINDING, Until.screenInstanceOf(JADE_HOME_CONFIG_SCREEN_CLASS));
    client.closeAllScreens();
  }
}
