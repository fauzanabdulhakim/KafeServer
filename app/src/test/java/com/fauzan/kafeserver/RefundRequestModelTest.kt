package com.fauzan.kafeserver

import com.fauzan.kafeserver.model.FoodModel
import com.fauzan.kafeserver.model.OrderModel
import com.fauzan.kafeserver.model.RefundRequestModel
import com.fauzan.kafeserver.model.ServerUserModel
import com.google.firebase.database.PropertyName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test untuk memverifikasi integritas RefundRequestModel, kepatuhan PCI DSS,
 * serta anotasi PropertyName eksplisit pada seluruh properti boolean Firebase RTDB.
 */
class RefundRequestModelTest {

    @Test
    fun defaultConstructor_shouldInitializeWithPendingStatus() {
        val model = RefundRequestModel()
        assertEquals("PENDING", model.status)
        assertFalse(model.isDone)
        assertTrue(model.requestDate > 0)
    }

    @Test
    fun parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        val model = RefundRequestModel(
            orderNumber = "ORD-9999",
            name = "Customer Name",
            phone = "+62812345678",
            amount = 50000.0,
            reason = "Customer cancelled order",
            transactionId = "bt_tx_12345"
        )

        assertEquals("ORD-9999", model.orderNumber)
        assertEquals("Customer Name", model.name)
        assertEquals("+62812345678", model.phone)
        assertEquals(50000.0, model.amount, 0.001)
        assertEquals("Customer cancelled order", model.reason)
        assertEquals("bt_tx_12345", model.transactionId)
        assertEquals("PENDING", model.status)
        assertFalse(model.isDone)
    }

    @Test
    fun pciDssVerification_shouldNotContainSensitiveCardFields() {
        val fields = RefundRequestModel::class.java.declaredFields
        for (field in fields) {
            val name = field.name.lowercase()
            assertFalse("Field $name violates PCI DSS", name.contains("cardnumber"))
            assertFalse("Field $name violates PCI DSS", name.contains("cvv"))
            assertFalse("Field $name violates PCI DSS", name.contains("cardexp"))
        }
    }

    @Test
    fun firebaseBooleanModels_shouldDeclareExplicitPropertyNameAnnotations() {
        assertEquals(
            "done",
            RefundRequestModel::class.java.getMethod("isDone").getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "done",
            RefundRequestModel::class.java.getMethod("setDone", Boolean::class.javaPrimitiveType).getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "active",
            ServerUserModel::class.java.getMethod("isActive").getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "active",
            ServerUserModel::class.java.getMethod("setActive", Boolean::class.javaPrimitiveType).getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "available",
            FoodModel::class.java.getMethod("isAvailable").getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "available",
            FoodModel::class.java.getMethod("setAvailable", Boolean::class.javaPrimitiveType).getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "cod",
            OrderModel::class.java.getMethod("isCod").getAnnotation(PropertyName::class.java)?.value
        )
        assertEquals(
            "cod",
            OrderModel::class.java.getMethod("setCod", Boolean::class.javaPrimitiveType).getAnnotation(PropertyName::class.java)?.value
        )
    }
}
