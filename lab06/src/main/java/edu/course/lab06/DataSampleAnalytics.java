package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DataSampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(
            List<DataSample> samples) {

        Map<SampleStatus, Integer> result = new HashMap<>();

        for (DataSample sample : samples) {
            SampleStatus status = sample.getStatus();

            result.put(status, result.getOrDefault(status, 0) + 1);
        }

        return result;
    }

    public Set<String> uniqueSources(List<DataSample> samples) {

        Set<String> result = new HashSet<>();

        for (DataSample sample : samples) {
            result.add(sample.getSource());
        }

        return result;
    }

    public List<DataSample> sortSamples(List<DataSample> samples) {

        List<DataSample> result = new ArrayList<>(samples);

        Comparator<DataSample> comparator =
                Comparator.comparingInt(DataSample::getFeatureCount)
                          .thenComparing(DataSample::getId);

        result.sort(comparator);

        return result;
    }
}