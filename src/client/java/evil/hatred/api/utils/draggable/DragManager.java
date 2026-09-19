package evil.hatred.api.utils.draggable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DragManager {
    private static final List<Draggable> DRAGGABLES = new ArrayList<>();

    private DragManager() {
    }

    public static Draggable installDrag(Object owner, String name, float x, float y) {
        Draggable draggable = new Draggable(name, x, y);
        DRAGGABLES.add(draggable);
        return draggable;
    }

    public static List<Draggable> getDraggables() {
        return Collections.unmodifiableList(DRAGGABLES);
    }
}
