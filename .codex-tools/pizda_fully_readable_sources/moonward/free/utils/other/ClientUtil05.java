package moonward.free.utils.other;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import moonward.free.Moonward;
import moonward.free.modules.impl.client.ClientSounds;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

public class ClientUtil05 implements MinecraftAccess {
   public static void perform01(String name, float pitch) {
      ClientSounds var2 = (ClientSounds)Moonward.instance.moduleManager.getList(ClientSounds.class);
      if (var2 != null && var2.isEnabled()) {
         Identifier var3 = Identifier.of("moonward", "sounds/" + name);
         client.execute(() -> {
            try {
               Optional var3x = client.getResourceManager().getResource(var3);
               if (var3x.isEmpty()) {
                  System.err.println("Sound resource not found: " + String.valueOf(var3));
                  return;
               }

               Resource var4 = (Resource)var3x.get();
               InputStream var5 = var4.getInputStream();

               try {
                  byte[] var6 = var5.readAllBytes();
                  float var7 = (Float)var2.sliderSetting.getObject() / 100.0F;
                  (new Thread(() -> perform02(var6, var7, pitch))).start();
               } catch (Throwable var9) {
                  if (var5 != null) {
                     try {
                        var5.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var5 != null) {
                  var5.close();
               }
            } catch (Exception var10) {
               System.err.println("Error loading sound: " + var10.getMessage());
            }

         });
      }
   }

   public static void perform02(byte[] soundData, float volume, float pitch) {
      try {
         AudioInputStream var3 = AudioSystem.getAudioInputStream(new ByteArrayInputStream(soundData));

         try {
            AudioFormat var4 = var3.getFormat();
            AudioFormat var5 = new AudioFormat(var4.getSampleRate() * pitch, var4.getSampleSizeInBits(), var4.getChannels(), true, var4.isBigEndian());
            AudioInputStream var6 = AudioSystem.getAudioInputStream(var5, var3);

            try {
               Clip var7 = AudioSystem.getClip();
               var7.open(var6);
               FloatControl var8 = (FloatControl)var7.getControl(Type.MASTER_GAIN);
               float var9 = (float)(20.0 * Math.log10((double)Math.max(volume, 1.0E-4F)));
               var8.setValue(Math.min(Math.max(var9, var8.getMinimum()), var8.getMaximum()));
               var7.start();
               var7.addLineListener((e) -> {
                  if (e.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                     var7.close();
                  }

               });
            } catch (Throwable var12) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (Throwable var13) {
            if (var3 != null) {
               try {
                  var3.close();
               } catch (Throwable var10) {
                  var13.addSuppressed(var10);
               }
            }

            throw var13;
         }

         if (var3 != null) {
            var3.close();
         }
      } catch (Exception var14) {
         System.err.println("Error playing sound: " + var14.getMessage());
      }

   }
}
