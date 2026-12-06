package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataSampleAnalyticsTest {

    private final DataSampleAnalytics analytics =
            new DataSampleAnalytics();

    @Test
    void countsSamplesByStatus() {
        List<DataSample> samples = List.of(
                new DataSample("1", SampleStatus.NEW,
                        "CSV", new double[]{1.0}),

                new DataSample("2", SampleStatus.NEW,
                        "API", new double[]{2.0}),

                new DataSample("3", SampleStatus.READY,
                        "CSV", new double[]{3.0})
        );

        Map<SampleStatus, Integer> result =
                analytics.countByStatus(samples);

        assertEquals(2, result.get(SampleStatus.NEW));
        assertEquals(1, result.get(SampleStatus.READY));
        assertEquals(2, result.size());
    }

    @Test
    void returnsUniqueSources() {
        List<DataSample> samples = List.of(
                new DataSample("1", SampleStatus.NEW,
                        "CSV", new double[]{1.0}),

                new DataSample("2", SampleStatus.READY,
                        "API", new double[]{2.0}),

                new DataSample("3", SampleStatus.NEW,
                        "CSV", new double[]{3.0})
        );

        Set<String> result = analytics.uniqueSources(samples);

        assertEquals(Set.of("CSV", "API"), result);
    }

    @Test
    void sortsByFeatureCountAndId() {
        DataSample first = new DataSample(
                "3", SampleStatus.NEW,
                "CSV", new double[]{1.0, 2.0, 3.0});

        DataSample second = new DataSample(
                "2", SampleStatus.READY,
                "API", new double[]{1.0});

        DataSample third = new DataSample(
                "1", SampleStatus.NEW,
                "CSV", new double[]{1.0});

        List<DataSample> samples = new ArrayList<>(
                List.of(first, second, third));

        List<DataSample> result = analytics.sortSamples(samples);

        assertEquals(List.of(third, second, first), result);
    }

    @Test
    void doesNotChangeOriginalList() {
        DataSample first = new DataSample(
                "2", SampleStatus.NEW,
                "CSV", new double[]{1.0, 2.0});

        DataSample second = new DataSample(
                "1", SampleStatus.READY,
                "API", new double[]{1.0});

        List<DataSample> samples = new ArrayList<>(
                List.of(first, second));

        List<DataSample> result = analytics.sortSamples(samples);

        assertEquals(List.of(first, second), samples);
        assertEquals(List.of(second, first), result);
        assertNotSame(samples, result);
    }

    @Test
    void handlesEmptyList() {
        List<DataSample> samples = new ArrayList<>();

        assertTrue(analytics.countByStatus(samples).isEmpty());
        assertTrue(analytics.uniqueSources(samples).isEmpty());
        assertTrue(analytics.sortSamples(samples).isEmpty());
    }
}