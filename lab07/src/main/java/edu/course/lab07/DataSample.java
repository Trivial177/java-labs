package edu.course.lab07;

public class DataSample {

    private final String id;
    private final String label;
    private final SampleStatus status;
    private final String source;
    private final double[] features;

    public DataSample(String id, String label, SampleStatus status,
                      String source, double[] features) {

        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException();
        }

        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException();
        }

        if (status == null) {
            throw new IllegalArgumentException();
        }

        if (source == null || source.isEmpty()) {
            throw new IllegalArgumentException();
        }

        if (features == null || features.length == 0) {
            throw new IllegalArgumentException();
        }

        this.id = id;
        this.label = label;
        this.status = status;
        this.source = source;
        this.features = features.clone();
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public SampleStatus getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return features.length;
    }
}