package ru.fastdelivery.domain.delivery.pack;

public record PackDimensions(
        int length,
        int width,
        int height
) {

    private static final int MAX_DIMENSION = 1500;

    public PackDimensions {

        if (length < 0 || width < 0 || height < 0) {
            throw new IllegalArgumentException("Dimensions cannot be negative");
        }

        if (length > MAX_DIMENSION || width > MAX_DIMENSION || height > MAX_DIMENSION) {
            throw new IllegalArgumentException("Dimensions cannot be greater than 1500 mm");
        }
    }
}