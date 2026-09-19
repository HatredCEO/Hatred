package org.figuramc.figura.avatar.local;

import com.sun.nio.file.ExtendedWatchEventModifier;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.zip.GZIPOutputStream;
import net.minecraft.class_156;
import net.minecraft.class_2479;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import net.minecraft.class_156.class_158;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.UserData;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.parsers.AvatarMetadataParser;
import org.figuramc.figura.parsers.BlockbenchCommonTypes;
import org.figuramc.figura.parsers.BlockbenchParser2;
import org.figuramc.figura.parsers.LuaScriptParser;
import org.figuramc.figura.parsers.ModelParseResult;
import org.figuramc.figura.utils.FiguraResourceListener;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.IOUtils;
import org.jetbrains.annotations.Nullable;

public class LocalAvatarLoader {
   public static final boolean IS_WINDOWS = class_156.method_668() == class_158.field_1133;
   private static final HashMap<Path, WatchKey> KEYS = new HashMap<>();
   private static CompletableFuture<Void> tasks;
   private static Path lastLoadedPath;
   private static LocalAvatarLoader.LoadState loadState = LocalAvatarLoader.LoadState.UNKNOWN;
   private static String loadError;
   private static WatchService watcher;
   public static final HashMap<class_2960, class_2487> CEM_AVATARS = new HashMap<>();
   public static final FiguraResourceListener AVATAR_LISTENER = FiguraResourceListener.createResourceListener(
      "cem",
      manager -> {
         CEM_AVATARS.clear();
         AvatarManager.clearCEMAvatars();

         for (Entry<class_2960, class_3298> cem : manager.method_14488(
               "cem", location -> location.method_12836().equals("figura") && location.method_12832().endsWith(".nbt")
            )
            .entrySet()) {
            class_2960 key = cem.getKey();
            String[] split = key.method_12832().split("/");
            if (split.length > 1) {
               String namespace = split[split.length - 2];
               String path = split[split.length - 1];
               class_2960 id = new class_2960(namespace, path.substring(0, path.length() - 4));

               class_2487 nbt;
               try {
                  nbt = class_2507.method_10629(cem.getValue().method_14482(), class_2505.method_53898());
               } catch (Exception var10) {
                  FiguraMod.LOGGER.error("Failed to load " + id + " avatar", var10);
                  continue;
               }

               FiguraMod.LOGGER.info("Loaded CEM model for " + id);
               CEM_AVATARS.put(id, nbt);
            }
         }
      }
   );

   protected static void async(Runnable toRun) {
      if (tasks != null && !tasks.isDone()) {
         tasks.thenRun(toRun);
      } else {
         tasks = CompletableFuture.runAsync(toRun);
      }
   }

   public static void loadAvatar(Path path, UserData target) {
      loadError = null;
      loadState = LocalAvatarLoader.LoadState.UNKNOWN;
      resetWatchKeys();

      try {
         path = path == null ? null : (path.getFileSystem() == FileSystems.getDefault() ? Path.of(path.toFile().getCanonicalPath()) : path.normalize());
      } catch (IOException var3) {
      }

      lastLoadedPath = path;
      if (path != null && target != null) {
         addWatchKey(path, KEYS::put);
         Path finalPath = path;
         async(() -> {
            try {
               FiguraMod.debug("--- avatar compiling: " + target.id + " ---");
               class_2487 nbt = new class_2487();
               loadState = LocalAvatarLoader.LoadState.SCRIPTS;
               loadScripts(finalPath, nbt);
               loadState = LocalAvatarLoader.LoadState.SOUNDS;
               loadSounds(finalPath, nbt);
               loadState = LocalAvatarLoader.LoadState.METADATA1;
               Path avatarJsonc = finalPath.resolve("avatar.jsonc");
               Path avatarJson = finalPath.resolve("avatar.json");
               String _meta;
               if (Files.exists(avatarJsonc)) {
                  _meta = IOUtils.readFile(avatarJsonc);
               } else {
                  _meta = IOUtils.readFile(avatarJson);
               }

               AvatarMetadataParser.Metadata metadata = AvatarMetadataParser.read(_meta);
               class_2487 metaNBT = AvatarMetadataParser.parse(metadata, _meta, IOUtils.getFileNameOrEmpty(finalPath));
               nbt.method_10566("metadata", metaNBT);
               metaNBT.method_10582("uuid", target.id.toString());
               class_2487 textures = new class_2487();
               class_2499 animations = new class_2499();
               BlockbenchParser2 modelParser = new BlockbenchParser2();
               loadState = LocalAvatarLoader.LoadState.MODELS;
               class_2487 models = loadModels(finalPath, finalPath, modelParser, textures, animations, "", metadata.loadOptions);
               models.method_10582("name", "models");
               loadState = LocalAvatarLoader.LoadState.METADATA2;
               AvatarMetadataParser.injectToModels(metadata, models);
               AvatarMetadataParser.injectToTextures(metadata, textures);
               if (!models.method_33133()) {
                  nbt.method_10566("models", models);
               }

               if (!textures.method_33133()) {
                  nbt.method_10566("textures", textures);
               }

               if (!animations.isEmpty()) {
                  nbt.method_10566("animations", animations);
               }

               class_2487 metadataTag = nbt.method_10562("metadata");
               if (metadataTag.method_10545("resources_paths")) {
                  loadResources(nbt, metadataTag.method_10554("resources_paths", 8), finalPath);
                  metadataTag.method_10551("resource_paths");
               }

               target.loadAvatar(nbt);
            } catch (Throwable var13) {
               loadError = var13.getMessage();
               FiguraMod.LOGGER.error("Failed to load avatar from " + finalPath, var13);
               FiguraToast.sendToast(FiguraText.of("toast.load_error"), FiguraText.of("gui.load_error." + getLoadState()), FiguraToast.ToastType.ERROR);
            }
         });
      }
   }

   private static void loadResources(class_2487 nbt, class_2499 pathsTag, Path parentPath) {
      ArrayList<PathMatcher> pathMatchers = new ArrayList<>();
      FileSystem fs = FileSystems.getDefault();

      for (int i = 0; i < pathsTag.size(); i++) {
         pathMatchers.add(fs.getPathMatcher("glob:".concat(pathsTag.method_10608(i))));
      }

      Map<String, Path> pathMap = new HashMap<>();
      matchPathsRecursive(pathMap, parentPath, parentPath, pathMatchers);
      class_2487 resourcesTag = new class_2487();

      for (String p : pathMap.keySet()) {
         try (FileInputStream fis = new FileInputStream(pathMap.get(p).toFile())) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(baos);

            int i;
            while ((i = fis.read()) != -1) {
               gos.write(i);
            }

            gos.close();
            resourcesTag.method_10566(unixifyPath(p), new class_2479(baos.toByteArray()));
            baos.close();
         } catch (IOException var15) {
            throw new RuntimeException(var15);
         }
      }

      nbt.method_10566("resources", resourcesTag);
   }

   private static String unixifyPath(String original) {
      Path p = Path.of(original);
      String[] components = new String[p.getNameCount()];

      for (int i = 0; i < components.length; i++) {
         components[i] = p.getName(i).toString();
      }

      return String.join("/", components);
   }

   private static void matchPathsRecursive(Map<String, Path> pathMap, Path parent, Path current, ArrayList<PathMatcher> matchers) {
      File f = current.toFile();
      if (f.isFile()) {
         Path relative = parent.toAbsolutePath().relativize(current.toAbsolutePath()).normalize();

         for (PathMatcher m : matchers) {
            if (m.matches(relative)) {
               pathMap.put(relative.toString(), current);
               break;
            }
         }
      } else {
         for (File fl : current.toFile().listFiles()) {
            matchPathsRecursive(pathMap, parent, fl.toPath(), matchers);
         }
      }
   }

   private static void loadScripts(Path path, class_2487 nbt) throws IOException {
      List<Path> scripts = IOUtils.getFilesByExtension(path, ".lua");
      if (scripts.size() > 0) {
         class_2487 scriptsNbt = new class_2487();
         String pathRegex = path.toString().isEmpty() ? "\\Q\\E" : Pattern.quote(path + path.getFileSystem().getSeparator());

         for (Path script : scripts) {
            String name = script.toString().replaceFirst(pathRegex, "").replaceAll("[/\\\\]", ".");
            name = name.substring(0, name.length() - 4);
            scriptsNbt.method_10566(name, LuaScriptParser.parseScript(name, IOUtils.readFile(script)));
         }

         nbt.method_10566("scripts", scriptsNbt);
      }
   }

   private static void loadSounds(Path path, class_2487 nbt) throws IOException {
      List<Path> sounds = IOUtils.getFilesByExtension(path, ".ogg");
      if (sounds.size() > 0) {
         class_2487 soundsNbt = new class_2487();
         String pathRegex = Pattern.quote(path.toString().isEmpty() ? path.toString() : path + path.getFileSystem().getSeparator());

         for (Path sound : sounds) {
            String name = sound.toString().replaceFirst(pathRegex, "").replaceAll("[/\\\\]", ".");
            name = name.substring(0, name.length() - 4);
            soundsNbt.method_10570(name, IOUtils.readFileBytes(sound));
         }

         nbt.method_10566("sounds", soundsNbt);
      }
   }

   private static class_2487 loadModels(
      Path avatarFolder,
      Path currentFile,
      BlockbenchParser2 parser,
      class_2487 textures,
      class_2499 animations,
      String folders,
      @Nullable BlockbenchParser2.LoadOptions options
   ) throws Exception {
      class_2487 result = new class_2487();
      List<Path> subFiles = IOUtils.listPaths(currentFile);
      class_2499 children = new class_2499();
      if (subFiles != null) {
         for (Path file : subFiles) {
            if (!IOUtils.isHidden(file)) {
               String name = IOUtils.getFileNameOrEmpty(file);
               if (Files.isDirectory(file)) {
                  class_2487 subfolder = loadModels(avatarFolder, file, parser, textures, animations, folders + name + ".", options);
                  if (!subfolder.method_33133()) {
                     subfolder.method_10582("name", name);
                     BlockbenchCommonTypes.parseParent(name, subfolder);
                     children.add(subfolder);
                  }
               } else if (file.toString().toLowerCase(Locale.US).endsWith(".bbmodel")) {
                  ModelParseResult data = parser.parseModel(avatarFolder, file, IOUtils.readFile(file), name.substring(0, name.length() - 8), folders, options);
                  children.add(data.modelNbt());
                  animations.addAll(data.animationList());
                  class_2487 dataTag = data.textures();
                  if (!dataTag.method_33133()) {
                     if (textures.method_33133()) {
                        textures.method_10566("data", new class_2499());
                        textures.method_10566("src", new class_2487());
                     }

                     textures.method_10554("data", 10).addAll(dataTag.method_10554("data", 10));
                     textures.method_10562("src").method_10543(dataTag.method_10562("src"));
                  }
               }
            }
         }
      }

      if (children.size() > 0) {
         result.method_10566("chld", children);
      }

      return result;
   }

   public static void tick() {
      WatchEvent<?> event = null;
      boolean reload = false;

      label49:
      for (Entry<Path, WatchKey> entry : KEYS.entrySet()) {
         WatchKey key = entry.getValue();
         if (key.isValid()) {
            Iterator var5 = key.pollEvents().iterator();

            while (true) {
               if (var5.hasNext()) {
                  WatchEvent<?> watchEvent = (WatchEvent<?>)var5.next();
                  Kind<?> kind = watchEvent.kind();
                  if (kind == StandardWatchEventKinds.OVERFLOW) {
                     continue;
                  }

                  event = watchEvent;
                  Path path = entry.getKey().resolve((Path)watchEvent.context());
                  String name = IOUtils.getFileNameOrEmpty(path);
                  if (IOUtils.isHiddenAvatarResource(path) || !Files.isDirectory(path) && !name.matches("(.*(\\.lua|\\.bbmodel|\\.ogg|\\.png)$|avatar\\.json)")
                     )
                   {
                     continue;
                  }

                  if (kind == StandardWatchEventKinds.ENTRY_CREATE && !IS_WINDOWS) {
                     addWatchKey(path, KEYS::put);
                  }

                  reload = true;
               }

               if (reload) {
                  break label49;
               }
               break;
            }
         }
      }

      if (reload) {
         FiguraMod.debug("Detected file changes in the Avatar directory (" + event.context().toString() + "), reloading!");
         AvatarManager.loadLocalAvatar(lastLoadedPath);
      }
   }

   public static void resetWatchKeys() {
      lastLoadedPath = null;

      for (WatchKey key : KEYS.values()) {
         key.cancel();
      }

      KEYS.clear();
   }

   protected static void addWatchKey(Path path, BiConsumer<Path, WatchKey> consumer) {
      if (watcher != null && path != null && path.getFileSystem() == FileSystems.getDefault()) {
         if (Files.isDirectory(path) && !IOUtils.isHidden(path)) {
            try {
               Kind<?>[] events = new Kind[]{StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY};
               WatchKey key = IS_WINDOWS ? path.register(watcher, events, ExtendedWatchEventModifier.FILE_TREE) : path.register(watcher, events);
               consumer.accept(path, key);
               List<Path> children = IOUtils.listPaths(path);
               if (children == null || IS_WINDOWS) {
                  return;
               }

               for (Path child : children) {
                  addWatchKey(child, consumer);
               }
            } catch (Exception var7) {
               FiguraMod.LOGGER.error("Failed to register watcher for " + path, var7);
            }
         }
      }
   }

   public static Path getLastLoadedPath() {
      return lastLoadedPath;
   }

   public static String getLoadState() {
      return loadState.name().toLowerCase(Locale.US);
   }

   public static String getLoadError() {
      return loadError;
   }

   static {
      try {
         watcher = FileSystems.getDefault().newWatchService();
      } catch (Exception var1) {
         FiguraMod.LOGGER.error("Failed to initialize the watcher service", var1);
      }
   }

   private static enum LoadState {
      UNKNOWN,
      SCRIPTS,
      SOUNDS,
      MODELS,
      METADATA1,
      METADATA2;
   }
}
