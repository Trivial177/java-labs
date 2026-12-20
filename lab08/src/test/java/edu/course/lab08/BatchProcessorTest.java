package edu.course.lab08;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<double[], PartStatistics> processor =
            new BatchProcessor<>();

    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    @AfterEach
    void shutdownExecutor() {
        executor.shutdown();
    }

    @Test
    void handlesEmptyList() throws InterruptedException {

        List<double[]> inputs = List.of();

        assertTrue(processor.processSequentially(
                inputs, PartStatistics::calculate
        ).isEmpty());

        assertTrue(processor.processConcurrently(
                inputs, PartStatistics::calculate, executor
        ).isEmpty());
    }

    @Test
    void processesSuccessfulTasks() throws InterruptedException {

        List<double[]> inputs = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{4.0, 6.0}
        );

        List<TaskResult<PartStatistics>> results =
                processor.processConcurrently(
                        inputs, PartStatistics::calculate, executor
                );

        assertEquals(2, results.size());

        assertEquals(0, results.get(0).index());
        assertTrue(results.get(0).isSuccess());
        assertEquals(6.0, results.get(0).value().sum());
        assertEquals(2.0, results.get(0).value().average());

        assertEquals(1, results.get(1).index());
        assertTrue(results.get(1).isSuccess());
        assertEquals(10.0, results.get(1).value().sum());
        assertEquals(5.0, results.get(1).value().average());
    }

    @Test
    @Timeout(10)
    void preservesOrder() throws InterruptedException {

        BatchProcessor<Integer, Integer> numbers =
                new BatchProcessor<>();

        CountDownLatch latch = new CountDownLatch(1);

        List<TaskResult<Integer>> results =
                numbers.processConcurrently(
                        List.of(1, 2, 3),
                        number -> {
                            if (number == 1) {
                                latch.await();
                            }

                            if (number == 3) {
                                latch.countDown();
                            }

                            return number * 10;
                        },
                        executor
                );

        assertEquals(10, results.get(0).value());
        assertEquals(20, results.get(1).value());
        assertEquals(30, results.get(2).value());
    }

    @Test
    void keepsSuccessfulResultsWhenOneTaskFails()
            throws InterruptedException {

        List<double[]> inputs = List.of(
                new double[]{1.0, 2.0},
                new double[]{},
                new double[]{4.0, 6.0}
        );

        List<TaskResult<PartStatistics>> sequential =
                processor.processSequentially(
                        inputs, PartStatistics::calculate
                );

        List<TaskResult<PartStatistics>> concurrent =
                processor.processConcurrently(
                        inputs, PartStatistics::calculate, executor
                );

        for (List<TaskResult<PartStatistics>> results :
                List.of(sequential, concurrent)) {

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(3.0, results.get(0).value().sum());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertInstanceOf(
                    IllegalArgumentException.class,
                    results.get(1).error()
            );

            assertTrue(results.get(2).isSuccess());
            assertEquals(10.0, results.get(2).value().sum());
        }
    }

    @Test
    void doesNotChangeInput() throws InterruptedException {

        List<double[]> inputs = new ArrayList<>();

        inputs.add(new double[]{1.0, 2.0});
        inputs.add(new double[]{3.0, 4.0});

        List<double[]> original = new ArrayList<>(inputs);

        processor.processSequentially(
                inputs, PartStatistics::calculate
        );

        assertEquals(original, inputs);

        processor.processConcurrently(
                inputs, PartStatistics::calculate, executor
        );

        assertEquals(original, inputs);
        assertArrayEquals(new double[]{1.0, 2.0}, inputs.get(0));
        assertArrayEquals(new double[]{3.0, 4.0}, inputs.get(1));
    }

    @Test
    void executorIsShutdownByOwner() throws InterruptedException {

        try {
            processor.processConcurrently(
                    List.of(new double[]{1.0, 2.0}),
                    PartStatistics::calculate,
                    executor
            );

            assertFalse(executor.isShutdown());

        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }
}