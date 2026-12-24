package com.transportmanagement.order.domain;

import com.transportmanagement.shared.domain.InvalidDataException;
import com.transportmanagement.shared.domain.Temperature;

/**
 * @param pallets     floor spaces it takes
 * @param weightKg    gross weight of everything
 * @param temperature the one the goods need all the way
 */
public record Load(int pallets, int weightKg, Temperature temperature) {

    public Load {
        if (pallets < 1 || weightKg < 1) {
            throw new InvalidDataException("INVALID_LOAD", "The pallets and the weight must be positive");
        }
    }
}
