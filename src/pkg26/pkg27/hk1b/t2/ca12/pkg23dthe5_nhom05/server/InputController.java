package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.AWTException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;

/** Thực hiện sự kiện trên màn hình đang chia sẻ. */
final class InputController {

    private final Rectangle bounds;
    private final Robot robot;
    private final Map<Integer, Integer> keyHolders = new HashMap<>();
    private final Map<Integer, Integer> buttonHolders = new HashMap<>();

    InputController(Rectangle bounds) throws AWTException {
        this.bounds = new Rectangle(bounds);
        this.robot = new Robot();
    }

    Session openSession() {
        return new Session();
    }

    private static int buttonMask(int button) {
        return switch (button) {
            case 1 -> InputEvent.BUTTON1_DOWN_MASK;
            case 2 -> InputEvent.BUTTON2_DOWN_MASK;
            case 3 -> InputEvent.BUTTON3_DOWN_MASK;
            default -> 0;
        };
    }

    // Gọi trong khóa của InputController để đồng bộ Robot và trạng thái các phiên.
    private static void press(int code, Set<Integer> held, Map<Integer, Integer> holders,
            IntConsumer action) {
        if (held.contains(code)) {
            return;
        }
        int count = holders.getOrDefault(code, 0);
        if (count == 0) {
            action.accept(code);
        }
        held.add(code);
        holders.put(code, count + 1);
    }

    private static void release(int code, Set<Integer> held, Map<Integer, Integer> holders,
            IntConsumer action) {
        if (!held.contains(code)) {
            return;
        }
        int count = holders.get(code);
        if (count == 1) {
            action.accept(code);
            holders.remove(code);
        } else {
            holders.put(code, count - 1);
        }
        held.remove(code);
    }

    final class Session implements AutoCloseable {

        private final Set<Integer> keys = new HashSet<>();
        private final Set<Integer> buttons = new HashSet<>();

        void moveMouse(int x, int y) {
            if (x >= 0 && x < bounds.width && y >= 0 && y < bounds.height) {
                synchronized (InputController.this) {
                    robot.mouseMove(bounds.x + x, bounds.y + y);
                }
            }
        }

        void pressMouse(int button) {
            int mask = buttonMask(button);
            if (mask != 0) {
                synchronized (InputController.this) {
                    press(mask, buttons, buttonHolders, robot::mousePress);
                }
            }
        }

        void releaseMouse(int button) {
            synchronized (InputController.this) {
                release(buttonMask(button), buttons, buttonHolders, robot::mouseRelease);
            }
        }

        void scroll(int steps) {
            synchronized (InputController.this) {
                robot.mouseWheel(steps);
            }
        }

        void pressKey(int key) {
            if (key > KeyEvent.VK_UNDEFINED) {
                synchronized (InputController.this) {
                    press(key, keys, keyHolders, robot::keyPress);
                }
            }
        }

        void releaseKey(int key) {
            synchronized (InputController.this) {
                release(key, keys, keyHolders, robot::keyRelease);
            }
        }

        @Override
        public void close() {
            synchronized (InputController.this) {
                for (int button : Set.copyOf(buttons)) {
                    release(button, buttons, buttonHolders, robot::mouseRelease);
                }
                for (int key : Set.copyOf(keys)) {
                    release(key, keys, keyHolders, robot::keyRelease);
                }
            }
        }
    }
}
