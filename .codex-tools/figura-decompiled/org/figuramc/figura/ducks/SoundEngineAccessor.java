package org.figuramc.figura.ducks;

import java.util.UUID;
import net.minecraft.class_3419;
import net.minecraft.class_4237;
import net.minecraft.class_4225.class_4105;
import net.minecraft.class_4235.class_4236;
import org.figuramc.figura.lua.api.sound.LuaSound;

public interface SoundEngineAccessor {
   void figura$addSound(LuaSound var1);

   void figura$stopSound(UUID var1, String var2);

   void figura$stopAllSounds();

   class_4236 figura$createHandle(UUID var1, String var2, class_4105 var3);

   float figura$getVolume(class_3419 var1);

   class_4237 figura$getSoundBuffers();

   boolean figura$isPlaying(UUID var1);

   boolean figura$isEngineActive();
}
