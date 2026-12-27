package com.example

import com.example.data.UrbanGolaRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class DeliveryFeeCalculationTest {
    @Test
    fun deliveryFeeMatchesUrbanGolaSchedule() {
        assertEquals(0, UrbanGolaRepository.calculateDeliveryFee(0.5))
        assertEquals(0, UrbanGolaRepository.calculateDeliveryFee(1.0))
        assertEquals(0, UrbanGolaRepository.calculateDeliveryFee(2.0))
        assertEquals(7, UrbanGolaRepository.calculateDeliveryFee(2.1))
        assertEquals(7, UrbanGolaRepository.calculateDeliveryFee(3.0))
        assertEquals(14, UrbanGolaRepository.calculateDeliveryFee(3.2))
        assertEquals(14, UrbanGolaRepository.calculateDeliveryFee(4.0))
        assertEquals(21, UrbanGolaRepository.calculateDeliveryFee(5.0))
        assertEquals(28, UrbanGolaRepository.calculateDeliveryFee(6.0))
        assertEquals(56, UrbanGolaRepository.calculateDeliveryFee(10.0))
    }

    @Test
    fun mobileNormalizationStripsCountryCodeAndSpaces() {
        assertEquals("9695176228", UrbanGolaRepository.normalizeMobile("+91 96951-76228"))
        assertEquals("9118270901", UrbanGolaRepository.normalizeMobile("09118270901"))
    }
}
