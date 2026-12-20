package edu.course.lab08;

public record PartStatistics(double sum, double average) {

    public static PartStatistics calculate(double[] part) {

        if (part == null || part.length == 0) {
            throw new IllegalArgumentException();
        }

        double sum = 0;

        for (double value : part) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException();
            }

            sum += value;
        }

        return new PartStatistics(sum, sum / part.length);
    }
}