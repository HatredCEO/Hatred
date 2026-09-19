package org.figuramc.figura.lua.api.sound;

import java.util.Base64;
import java.util.Set;
import net.minecraft.class_1111;
import net.minecraft.class_1144;
import net.minecraft.class_1146;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4231;
import net.minecraft.class_5819;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.ducks.SoundEngineAccessor;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.mixin.sound.SoundManagerAccessor;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;

@LuaWhitelist
@LuaTypeDoc(
   name = "SoundAPI",
   value = "sounds"
)
public class SoundAPI {
   private final Avatar owner;

   public SoundAPI(Avatar owner) {
      this.owner = owner;
   }

   public static SoundEngineAccessor getSoundEngine() {
      return (SoundEngineAccessor)((SoundManagerAccessor)class_310.method_1551().method_1483()).getSoundEngine();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class, FiguraVec3.class},
         argumentNames = {"sound", "pos"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Double.class, Double.class, Double.class},
         argumentNames = {"sound", "posX", "posY", "posZ"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, FiguraVec3.class, Double.class, Double.class, Boolean.class},
         argumentNames = {"sound", "pos", "volume", "pitch", "loop"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Double.class, Double.class, Double.class, Double.class, Double.class, Boolean.class},
         argumentNames = {"sound", "posX", "posY", "posZ", "volume", "pitch", "loop"}
      )},
      value = "sounds.play_sound"
   )
   public LuaSound playSound(@LuaNotNil String id, Object x, Double y, Double z, Object w, Double t, boolean loop) {
      LuaSound sound = this.__index(id);
      float volume = 1.0F;
      float pitch = 1.0F;
      FiguraVec3 pos;
      if (x instanceof FiguraVec3) {
         pos = ((FiguraVec3)x).copy();
         if (y != null) {
            volume = y.floatValue();
         }

         if (z != null) {
            pitch = z.floatValue();
         }

         if (w != null) {
            if (!(w instanceof Boolean)) {
               throw new LuaError("Illegal argument to playSound(): " + w);
            }

            loop = (Boolean)w;
         }
      } else {
         if (x != null && !(x instanceof Number)) {
            throw new LuaError("Illegal argument to playSound(): " + x);
         }

         pos = LuaUtils.parseVec3("playSound", x, y, z);
         if (w != null) {
            if (!(w instanceof Double)) {
               throw new LuaError("Illegal argument to playSound(): " + w);
            }

            volume = ((Double)w).floatValue();
         }

         if (t != null) {
            pitch = t.floatValue();
         }
      }

      sound.pos(pos, null, null);
      sound.volume(volume);
      sound.pitch(pitch);
      sound.loop(loop);
      sound.play();
      return sound;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"id"}
      )},
      value = "sounds.stop_sound"
   )
   public SoundAPI stopSound(String id) {
      getSoundEngine().figura$stopSound(this.owner.owner, id);
      return this;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class, LuaTable.class},
         argumentNames = {"name", "byteArray"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, String.class},
         argumentNames = {"name", "base64Text"}
      )},
      value = "sounds.new_sound"
   )
   public SoundAPI newSound(@LuaNotNil String name, @LuaNotNil Object object) {
      byte[] bytes;
      if (object instanceof LuaTable table) {
         bytes = new byte[table.length()];

         for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte)table.get(i + 1).checkint();
         }
      } else {
         if (!(object instanceof String s)) {
            throw new LuaError("Invalid type for newSound \"" + object.getClass().getSimpleName() + "\"");
         }

         bytes = Base64.getDecoder().decode(s);
      }

      try {
         this.owner.loadSound(name, bytes);
         return this;
      } catch (Exception var7) {
         throw new LuaError("Failed to add custom sound \"" + name + "\"");
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"id"}
      )},
      value = "sounds.is_present"
   )
   public boolean isPresent(String id) {
      if (id == null) {
         return false;
      } else if (this.owner.customSounds.get(id) != null) {
         return true;
      } else {
         try {
            return class_310.method_1551().method_1483().method_4869(class_2960.method_60654(id)) != null;
         } catch (Exception var3) {
            return false;
         }
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("sounds.get_custom_sounds")
   public Set<String> getCustomSounds() {
      return this.owner.customSounds.keySet();
   }

   @LuaWhitelist
   public LuaSound __index(String id) {
      class_4231 buffer = this.owner.customSounds.get(id);
      if (buffer != null) {
         if (this.owner.permissions.get(Permissions.CUSTOM_SOUNDS) == 1) {
            return new LuaSound(buffer, id, this.owner);
         }

         this.owner.noPermissions.add(Permissions.CUSTOM_SOUNDS);
      }

      try {
         class_1146 events = class_310.method_1551().method_1483().method_4869(class_2960.method_60654(id));
         if (events != null) {
            class_1111 sound = events.method_4887(class_5819.method_43050());
            if (sound != class_1144.field_5592) {
               this.owner.noPermissions.remove(Permissions.CUSTOM_SOUNDS);
               return new LuaSound(sound, id, events.method_4886(), this.owner);
            }
         }

         return new LuaSound(null, id, this.owner);
      } catch (Exception var5) {
         throw new LuaError(var5.getMessage());
      }
   }

   @Override
   public String toString() {
      return "SoundAPI";
   }
}
