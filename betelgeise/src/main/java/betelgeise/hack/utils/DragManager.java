package betelgeise.hack.utils;

import java.util.ArrayList;
import java.util.List;

public class DragManager {
    private static final List<DragUtil> DRAGS = new ArrayList<>();

    public static List<DragUtil> getDrags() {
        return DRAGS;
    }

    public static void updateAll(double mouseX, double mouseY) {
        for (DragUtil drag : DRAGS) {
            drag.update(mouseX, mouseY);
        }
    }

    public static boolean clickAll(double mouseX, double mouseY, int button) {
        for (DragUtil drag : DRAGS) {
            if (drag.onClick(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public static void releaseAll(int button) {
        for (DragUtil drag : DRAGS) {
            drag.onRelease(button);
        }
    }
}