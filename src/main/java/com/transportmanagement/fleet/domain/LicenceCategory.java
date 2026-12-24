package com.transportmanagement.fleet.domain;

/** European driving licences for goods vehicles, from smaller to larger. Each one includes the ones before it. */
public enum LicenceCategory {
    /** Up to 3,500 kg. */
    B,
    /** Up to 7,500 kg. */
    C1,
    /** Any rigid vehicle. */
    C,
    /** Any articulated vehicle. */
    CE;

    public boolean covers(LicenceCategory needed) {
        return compareTo(needed) >= 0;
    }
}
