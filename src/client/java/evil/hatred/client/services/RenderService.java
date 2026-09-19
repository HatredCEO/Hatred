package evil.hatred.client.services;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.other.WindowResizeEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import ru.metaculture.sdk.Compile;

public class RenderService implements QuickImports {
    private static final RenderService INSTANCE = new RenderService();
    private float scale = 0.9f;

    @Compile
    public void load() {
        this.updateScale();
        WindowResizeEvent.INSTANCE.subscribe(new Listener<>(event -> this.updateScale()));
    }

    public float scaled(float value) {
        return value * this.scale;
    }

    public void updateScale() {
        this.scale = 0.9f;
    }

    public float getScale() {
        return this.scale;
    }

    @Compile
    public static RenderService getInstance() {
        return INSTANCE;
    }
}
