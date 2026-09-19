package org.figuramc.figura.utils;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.WatchEvent.Modifier;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public class PermissivePath implements Path {
   public static final PermissivePath ROOT = new PermissivePath(true, List.of());
   private final List<String> chunks;
   private final boolean isAbsolute;
   private static final RuntimeException exc = new IllegalArgumentException("PermissivePath is not compatible with other Path types");
   private static final RuntimeException fakeFilesystemException = new UnsupportedOperationException("Not a real filesystem");
   private static final FileSystem fakeFS = new FileSystem() {
      @Override
      public FileSystemProvider provider() {
         throw PermissivePath.fakeFilesystemException;
      }

      @Override
      public void close() {
      }

      @Override
      public boolean isOpen() {
         return true;
      }

      @Override
      public boolean isReadOnly() {
         return true;
      }

      @Override
      public String getSeparator() {
         return "/";
      }

      @Override
      public Iterable<Path> getRootDirectories() {
         return List.of(PermissivePath.ROOT);
      }

      @Override
      public Iterable<FileStore> getFileStores() {
         return List.of();
      }

      @Override
      public Set<String> supportedFileAttributeViews() {
         return Set.of();
      }

      @NotNull
      @Override
      public Path getPath(@NotNull String first, @NotNull String... more) {
         String[] allOfIt = new String[more.length + 1];
         allOfIt[0] = first;
         System.arraycopy(more, 0, allOfIt, 1, more.length);
         return new PermissivePath(String.join("/", allOfIt));
      }

      @Override
      public PathMatcher getPathMatcher(String syntaxAndPattern) {
         throw PermissivePath.fakeFilesystemException;
      }

      @Override
      public UserPrincipalLookupService getUserPrincipalLookupService() {
         throw PermissivePath.fakeFilesystemException;
      }

      @Override
      public WatchService newWatchService() {
         throw PermissivePath.fakeFilesystemException;
      }
   };

   public PermissivePath(String from) {
      List<String> chunks = List.of(from.split("/"));
      boolean isAbsolute = from.startsWith("/");
      if (!chunks.isEmpty() && isAbsolute) {
         chunks = chunks.subList(1, chunks.size());
      }

      if (!chunks.isEmpty() && chunks.get(chunks.size() - 1).isEmpty()) {
         chunks = chunks.subList(0, chunks.size() - 1);
      }

      this.chunks = chunks;
      this.isAbsolute = isAbsolute;
   }

   public PermissivePath(boolean isAbsolute, List<String> chunks) {
      this.chunks = List.copyOf(chunks);
      this.isAbsolute = isAbsolute;
   }

   public static PermissivePath ofOneChunk(String chunk) {
      return new PermissivePath(false, List.of(chunk));
   }

   @NotNull
   @Override
   public FileSystem getFileSystem() {
      return fakeFS;
   }

   @Override
   public boolean isAbsolute() {
      return this.isAbsolute;
   }

   public PermissivePath getRoot() {
      return this.isAbsolute ? ROOT : null;
   }

   private PermissivePath getDirectFileName() {
      return this.chunks.isEmpty() ? null : ofOneChunk(this.chunks.get(this.chunks.size() - 1));
   }

   public PermissivePath getFileName() {
      return this.normalize().getDirectFileName();
   }

   public PermissivePath getParent() {
      return this.chunks.isEmpty() ? null : new PermissivePath(this.isAbsolute, this.chunks.subList(0, this.chunks.size() - 1));
   }

   @Override
   public int getNameCount() {
      return this.chunks.size();
   }

   @NotNull
   public PermissivePath getName(int index) {
      return ofOneChunk(this.chunks.get(index));
   }

   @NotNull
   public PermissivePath subpath(int beginIndex, int endIndex) {
      return new PermissivePath(false, this.chunks.subList(beginIndex, endIndex));
   }

   @Override
   public boolean startsWith(@NotNull Path other) {
      if (!(other instanceof PermissivePath other2)) {
         return false;
      } else if (other2.isAbsolute != this.isAbsolute) {
         return false;
      } else if (other2.chunks.size() > this.chunks.size()) {
         return false;
      } else {
         for (int i = 0; i < other2.chunks.size(); i++) {
            if (!this.chunks.get(i).equals(other2.chunks.get(i))) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public boolean endsWith(@NotNull Path other) {
      if (!(other instanceof PermissivePath other2)) {
         return false;
      } else if (other2.isAbsolute) {
         return this.equals(other2);
      } else if (other2.chunks.size() > this.chunks.size()) {
         return false;
      } else {
         int i = other2.chunks.size() - 1;

         for (int j = this.chunks.size() - 1; i >= 0; j--) {
            if (!other2.chunks.get(i).equals(this.chunks.get(j))) {
               return false;
            }

            i--;
         }

         return true;
      }
   }

   private static List<String> internalNormalize(List<String> chunks) {
      ArrayList<String> newChunks = new ArrayList<>(chunks.size());

      for (String chunk : chunks) {
         if (chunk.equals("..") && !newChunks.isEmpty()) {
            newChunks.remove(newChunks.size() - 1);
         } else if (!chunk.equals(".")) {
            newChunks.add(chunk);
         }
      }

      return List.copyOf(newChunks);
   }

   @NotNull
   public PermissivePath normalize() {
      return new PermissivePath(this.isAbsolute, internalNormalize(this.chunks));
   }

   @NotNull
   public PermissivePath resolve(@NotNull Path other) {
      if (!(other instanceof PermissivePath other2)) {
         throw exc;
      } else if (other2.isAbsolute) {
         return other2;
      } else {
         ArrayList<String> both = new ArrayList<>(this.chunks.size() + other2.chunks.size());
         both.addAll(this.chunks);
         both.addAll(other2.chunks);
         return new PermissivePath(this.isAbsolute, internalNormalize(both));
      }
   }

   @NotNull
   public PermissivePath relativize(@NotNull Path other) {
      if (!(other instanceof PermissivePath other2)) {
         throw exc;
      } else if (this.isAbsolute != other2.isAbsolute) {
         throw new IllegalArgumentException("Cannot relativize two paths with different absoluteness");
      } else {
         int upperBound = Math.min(this.chunks.size(), other2.chunks.size());
         int i = 0;

         while (i < upperBound && this.chunks.get(i).equals(other2.chunks.get(i))) {
            i++;
         }

         return other2.subpath(i, other2.chunks.size());
      }
   }

   @NotNull
   @Override
   public URI toUri() {
      return URI.create("permissive-fs:" + this);
   }

   @NotNull
   @Override
   public Path toAbsolutePath() {
      throw new RuntimeException("toAbsolutePath is not supported on PermissivePath");
   }

   @NotNull
   @Override
   public Path toRealPath(@NotNull LinkOption... options) throws IOException {
      throw new FileSystemException("PermissivePath is not a real path and is not backed by an actual filesystem");
   }

   @NotNull
   @Override
   public WatchKey register(@NotNull WatchService watcher, @NotNull Kind<?>[] events, @NotNull Modifier... modifiers) throws IOException {
      throw new FileSystemException("PermissivePath is not a real path and is not backed by an actual filesystem");
   }

   @Override
   public int compareTo(@NotNull Path other) {
      if (this.equals(other)) {
         return 0;
      } else if (!(other instanceof PermissivePath other2)) {
         throw exc;
      } else {
         Iterator<String> it = this.chunks.iterator();
         Iterator<String> it2 = other2.chunks.iterator();

         while (it.hasNext() && it2.hasNext()) {
            String left = it.next();
            String right = it2.next();
            if (!left.equals(right)) {
               return left.compareTo(right);
            }
         }

         if (this.isAbsolute && !other2.isAbsolute) {
            return -1;
         } else if (!this.isAbsolute && other2.isAbsolute) {
            return 1;
         } else {
            throw new IllegalStateException("the paths are equal, but equals() returns false. what's up with that");
         }
      }
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof PermissivePath other) ? false : this.isAbsolute == other.isAbsolute && this.chunks.equals(other.chunks);
   }

   @NotNull
   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder();
      if (this.isAbsolute) {
         sb.append('/');
      }

      sb.append(String.join("/", this.chunks));
      return sb.toString();
   }
}
