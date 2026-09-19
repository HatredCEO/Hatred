/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.resources.ResourceLocation
 */
package evil.hatred.api.system.files;

import com.google.gson.Gson;
import evil.hatred.api.system.interfaces.QuickImports;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;

public final class FileUtil
implements QuickImports {
    private static final Gson GSON = new Gson();

    public static InputStream getFromAssets(String input) {
        return FileUtil.class.getResourceAsStream("/assets/" + "Hatred".toLowerCase() + "/" + input);
    }

    public static Identifier getImage(String path) {
        return Identifier.of((String)"Hatred".toLowerCase(), (String)("images/" + path + ".png"));
    }

    public static Identifier getShader(String name) {
        return Identifier.of((String)"Hatred".toLowerCase(), (String)("core/" + name));
    }

    public static <T> T fromJsonToInstance(Identifier identifier, Class<T> clazz) {
        return GSON.fromJson(FileUtil.toString(identifier), clazz);
    }

    public static String toString(Identifier identifier) {
        return FileUtil.toString(identifier, "\n");
    }

    /*
     * Enabled aggressive exception aggregation
     */
    public static String toString(Identifier identifier, String delimiter) {
        try (InputStream inputStream = mc.getResourceManager().open(identifier);){
            String string;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));){
                string = reader.lines().collect(Collectors.joining(delimiter));
            }
            return string;
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
    private FileUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

