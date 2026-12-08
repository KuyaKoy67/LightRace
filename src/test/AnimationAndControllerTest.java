package carl.lightrace;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class AnimationAndControllerTest {

    private static boolean fxInitialized = false;

    @BeforeAll
    static void initJavaFxToolkit() {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            fxInitialized = latch.await(3, TimeUnit.SECONDS);
        } catch (IllegalStateException alreadyStarted) {
            fxInitialized = true;
        } catch (Throwable headless) {
            fxInitialized = false;
        }
    }

    @Test
    void beamAnimatorSlowsDownInsideWaterAndReachesGoal() throws Exception {
        assumeTrue(fxInitialized, "JavaFX toolkit unavailable in headless environment");

        // 320 px path passing through a 160 px Water block (n = 1.33) and 160 px air:
        // Expected time = (160 / (320 / 1.33)) + (160 / 320) = 0.665 + 0.500 = 1.165 s
        List<Point2D> path = List.of(new Point2D(0, 200), new Point2D(320, 200));
        ElementBlock water = new ElementBlock(new Point2D(80, 200), 160, 100, 1.33, "Water");

        CountDownLatch finished = new CountDownLatch(1);
        AtomicBoolean reached = new AtomicBoolean(false);
        AtomicReference<Double> totalElapsed = new AtomicReference<>(0.0);

        Platform.runLater(() -> {
            BeamAnimator animator = new BeamAnimator(
                    path, List.of(water), new Point2D(320, 200), 10.0,
                    new BeamAnimator.Listener() {
                        @Override
                        public void onFrame(List<Point2D> drawn, double elapsed) {
                            assertFalse(drawn.isEmpty());
                        }

                        @Override
                        public void onFinished(boolean goalReached, double elapsed) {
                            reached.set(goalReached);
                            totalElapsed.set(elapsed);
                            finished.countDown();
                        }
                    }
            );
            animator.start();
        });

        assertTrue(finished.await(4, TimeUnit.SECONDS));
        assertTrue(reached.get());
        assertEquals(1.165, totalElapsed.get(), 0.06);
    }

    @Test
    void controllerClassesHaveExpectedHandlers() throws NoSuchMethodException {
        GameController.setLevel(2);
        assertNotNull(LaunchWindow.class.getMethod("enterLevels", javafx.scene.input.MouseEvent.class));
        assertNotNull(LevelSelect.class.getMethod("selectLevel", javafx.scene.input.MouseEvent.class));

        Method startLight = GameController.class.getDeclaredMethod("startLight", javafx.event.ActionEvent.class);
        Method resetArea = GameController.class.getDeclaredMethod("resetArea", javafx.event.ActionEvent.class);
        assertNotNull(startLight);
        assertNotNull(resetArea);
    }
}