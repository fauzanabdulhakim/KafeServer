package com.fauzan.kafeserver.domain.usecase

import com.fauzan.kafeserver.domain.mapper.OrderStatusMapper
import com.fauzan.kafeserver.model.OrderModel

/**
 * UseCase domain yang mengelompokkan pesanan dapur berdasarkan tahap siklus hidup pesanan.
 */
class FilterOrdersByStatusUseCase(
    private val mapper: OrderStatusMapper = OrderStatusMapper()
) {

    companion object {
        /**
         * Konstanta eksplisit untuk menampilkan seluruh pesanan pada filter KDS.
         * Menggunakan Int.MIN_VALUE agar tidak bentrok dengan OrderStatusMapper.STATUS_CANCELLED (-1).
         */
        const val STATUS_ALL: Int = Int.MIN_VALUE
    }

    data class KitchenPipelineSummary(
        val allOrders: List<OrderModel>,
        val placedOrders: List<OrderModel>,
        val shippingOrders: List<OrderModel>,
        val shippedOrders: List<OrderModel>,
        val cancelledOrders: List<OrderModel>,
        val activeCount: Int
    )

    /**
     * Mengelompokkan daftar pesanan mentah ke dalam tahap pemrosesan dapur yang diurutkan dari waktu terlama.
     *
     * @param orders daftar mentah pesanan masuk
     * @return ringkasan pipeline dapur [KitchenPipelineSummary]
     */
    operator fun invoke(orders: List<OrderModel>?): KitchenPipelineSummary {
        if (orders.isNullOrEmpty()) {
            return KitchenPipelineSummary(
                allOrders = emptyList(),
                placedOrders = emptyList(),
                shippingOrders = emptyList(),
                shippedOrders = emptyList(),
                cancelledOrders = emptyList(),
                activeCount = 0
            )
        }

        val sorted = orders.sortedBy { it.createDate }

        val placed = sorted.filter { it.orderStatus == OrderStatusMapper.STATUS_PLACED }
        val shipping = sorted.filter { it.orderStatus == OrderStatusMapper.STATUS_SHIPPING }
        val shipped = sorted.filter { it.orderStatus == OrderStatusMapper.STATUS_SHIPPED }
        val cancelled = sorted.filter { it.orderStatus == OrderStatusMapper.STATUS_CANCELLED }

        return KitchenPipelineSummary(
            allOrders = sorted,
            placedOrders = placed,
            shippingOrders = shipping,
            shippedOrders = shipped,
            cancelledOrders = cancelled,
            activeCount = placed.size + shipping.size
        )
    }
}
