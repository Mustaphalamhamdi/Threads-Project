package com.reservation.common.model;

import java.io.Serializable;

/**
 * Enum representing the status of a reservation.
 */
public enum ReservationStatus implements Serializable {
    ACTIVE,
    CANCELLED,
    COMPLETED
}
