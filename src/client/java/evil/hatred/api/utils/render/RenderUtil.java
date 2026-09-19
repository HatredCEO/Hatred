package evil.hatred.api.utils.render;

import evil.hatred.api.utils.render.display.BoxRender;
import evil.hatred.api.utils.render.display.RectRender;
import evil.hatred.api.utils.render.display.TextureRectRender;

public final class RenderUtil {
    public static final RectRender RECT = new RectRender();
    public static final TextureRectRender TEXTURE_RECT = new TextureRectRender();
    public static final BoxRender BOX = new BoxRender();

    private RenderUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
