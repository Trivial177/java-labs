package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void filtersSamplesByStatus() {
        DataSample first = new DataSample(
                "1", "cat", SampleStatus.NEW,
                "CSV", new double[]{1.0}
        );

        DataSample second = new DataSample(
                "2", "dog", SampleStatus.READY,
                "API", new double[]{1.0, 2.0}
        );

        DataSample third = new DataSample(
                "3", "bird", SampleStatus.READY,
                "CSV", new double[]{3.0}
        );

        List<DataSample> samples = List.of(first, second, third);

        assertEquals(
                List.of(second, third),
                analytics.filterByStatus(samples, SampleStatus.READY)
        );

        assertTrue(
                analytics.filterByStatus(
                        samples, SampleStatus.PROCESSED
                ).isEmpty()
        );
    }

    @Test
    void normalizesAndSortsLabels() {
        List<DataSample> samples = List.of(
                new DataSample("1", " dog ", SampleStatus.NEW,
                        "CSV", new double[]{1.0}),
                new DataSample("2", "cat", SampleStatus.READY,
                        "API", new double[]{2.0}),
                new DataSample("3", "Bird", SampleStatus.PROCESSED,
                        "CSV", new double[]{3.0})
        );

        assertEquals(
                List.of("BIRD", "CAT", "DOG"),
                analytics.sortedNormalizedLabels(samples)
        );
    }

    @Test
    void countsSamplesBySource() {
        List<DataSample> samples = List.of(
                new DataSample("1", "cat", SampleStatus.NEW,
                        "CSV", new double[]{1.0}),
                new DataSample("2", "dog", SampleStatus.READY,
                        "API", new double[]{2.0}),
                new DataSample("3", "bird", SampleStatus.PROCESSED,
                        "CSV", new double[]{3.0})
        );

        assertEquals(
                Map.of("CSV", 2L, "API", 1L),
                analytics.countBySource(samples)
        );
    }

    @Test
    void findsSampleWithMaximumFeatureCount() {
        DataSample first = new DataSample(
                "1", "cat", SampleStatus.NEW,
                "CSV", new double[]{1.0}
        );

        DataSample second = new DataSample(
                "2", "dog", SampleStatus.READY,
                "API", new double[]{1.0, 2.0, 3.0}
        );

        Optional<DataSample> result =
                analytics.maxByFeatureCount(List.of(first, second));

        assertTrue(result.isPresent());
        assertEquals(second, result.orElseThrow());
    }

    @Test
    void sortsSamplesByFeatureCountAndLabel() {
        DataSample first = new DataSample(
                "1", "dog", SampleStatus.NEW,
                "CSV", new double[]{1.0, 2.0}
        );

        DataSample second = new DataSample(
                "2", "cat", SampleStatus.READY,
                "API", new double[]{1.0, 2.0}
        );

        DataSample third = new DataSample(
                "3", "bird", SampleStatus.PROCESSED,
                "CSV", new double[]{1.0}
        );

        assertEquals(
                List.of(third, second, first),
                analytics.sortSamples(List.of(first, second, third))
        );
    }

    @Test
    void handlesEmptyList() {
        List<DataSample> samples = List.of();

        assertTrue(
                analytics.filterByStatus(samples, SampleStatus.READY)
                        .isEmpty()
        );

        assertTrue(analytics.sortedNormalizedLabels(samples).isEmpty());
        assertTrue(analytics.countBySource(samples).isEmpty());
        assertTrue(analytics.maxByFeatureCount(samples).isEmpty());
        assertTrue(analytics.sortSamples(samples).isEmpty());
    }

    @Test
    void handlesSingleElement() {
        DataSample sample = new DataSample(
                "1", "cat", SampleStatus.READY,
                "CSV", new double[]{1.0}
        );

        List<DataSample> samples = List.of(sample);

        assertEquals(
                samples,
                analytics.filterByStatus(samples, SampleStatus.READY)
        );

        assertEquals(
                List.of("CAT"),
                analytics.sortedNormalizedLabels(samples)
        );

        assertEquals(
                Map.of("CSV", 1L),
                analytics.countBySource(samples)
        );

        assertEquals(
                Optional.of(sample),
                analytics.maxByFeatureCount(samples)
        );

        assertEquals(samples, analytics.sortSamples(samples));
    }

    @Test
    void doesNotChangeOriginalList() {
        DataSample first = new DataSample(
                "1", "dog", SampleStatus.NEW,
                "CSV", new double[]{1.0, 2.0}
        );

        DataSample second = new DataSample(
                "2", "cat", SampleStatus.READY,
                "API", new double[]{1.0}
        );

        List<DataSample> samples = new ArrayList<>(
                List.of(first, second)
        );

        List<DataSample> original = new ArrayList<>(samples);

        analytics.filterByStatus(samples, SampleStatus.READY);
        analytics.sortedNormalizedLabels(samples);
        analytics.countBySource(samples);
        analytics.maxByFeatureCount(samples);
        analytics.sortSamples(samples);

        assertEquals(original, samples);
    }
}