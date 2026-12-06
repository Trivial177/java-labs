package edu.course.lab06;

public class DataSample {

    private final String id;
    private final SampleStatus status;
    private final String source;
    private final double[] features;

    public DataSample(String id, SampleStatus status,
                      String source, double[] features) {

        if (id == null || id.isEmpty()) {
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
        this.status = status;
        this.source = source;
        this.features = features.clone();
    }

    public String getId() {
        return id;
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