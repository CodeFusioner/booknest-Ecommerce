package com.booknest.order.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * =====================================================
 * Address - Embedded delivery address for an Order
 * =====================================================
 *
 * @Embeddable means this class's fields are stored as columns
 * inside the PARENT entity's table (orders table).
 * There is no separate 'addresses' table for order addresses.
 *
 * We snapshot the address at order time so changes to the
 * customer's saved address don't affect past orders.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    private String recipientName;
    private String mobileNumber;
    private String flatNumber;
    private String streetAddress;
    private String city;
    private String state;
    private String pincode;
    private String country = "India";
}
