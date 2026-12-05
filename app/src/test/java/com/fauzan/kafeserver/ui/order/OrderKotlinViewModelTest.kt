package com.fauzan.kafeserver.ui.order

import com.fauzan.kafeserver.domain.mapper.OrderStatusMapper
import com.fauzan.kafeserver.domain.model.UiState
import com.fauzan.kafeserver.domain.usecase.FilterOrdersByStatusUseCase
import com.fauzan.kafeserver.model.OrderModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit test untuk OrderKotlinViewModel termasuk verifikasi pemisahan filter STATUS_ALL dan STATUS_CANCELLED.
 */
class OrderKotlinViewModelTest {

    private lateinit var viewModel: OrderKotlinViewModel

    @Before
    fun setUp() {
        viewModel = OrderKotlinViewModel()
    }

    @Test
    fun `initial state should be Loading`() {
        assertTrue(viewModel.pipelineState.value is UiState.Loading)
        assertEquals(FilterOrdersByStatusUseCase.STATUS_ALL, viewModel.currentStatusFilter.value)
    }

    @Test
    fun `processOrders with valid orders should update pipeline state to Success`() {
        val order1 = OrderModel().apply {
            key = "ORD-1"
            orderStatus = OrderStatusMapper.STATUS_PLACED
        }
        val order2 = OrderModel().apply {
            key = "ORD-2"
            orderStatus = OrderStatusMapper.STATUS_SHIPPING
        }

        viewModel.processOrders(listOf(order1, order2))

        val state = viewModel.pipelineState.value
        assertTrue(state is UiState.Success)
        val data = (state as UiState.Success).data
        assertEquals(2, data.activeCount)
        assertEquals(1, data.placedOrders.size)
        assertEquals(1, data.shippingOrders.size)
    }

    @Test
    fun `getFilteredOrders with STATUS_CANCELLED should return only cancelled orders and STATUS_ALL should return all`() {
        val placed = OrderModel(key = "ORD-PLACED", orderStatus = OrderStatusMapper.STATUS_PLACED, createDate = 1000L)
        val shipping = OrderModel(key = "ORD-SHIPPING", orderStatus = OrderStatusMapper.STATUS_SHIPPING, createDate = 2000L)
        val shipped = OrderModel(key = "ORD-SHIPPED", orderStatus = OrderStatusMapper.STATUS_SHIPPED, createDate = 3000L)
        val cancelled = OrderModel(key = "ORD-CANCELLED", orderStatus = OrderStatusMapper.STATUS_CANCELLED, createDate = 4000L)

        viewModel.processOrders(listOf(placed, shipping, shipped, cancelled))
        val summary = (viewModel.pipelineState.value as UiState.Success).data

        // Filter STATUS_CANCELLED (-1) hanya mengembalikan pesanan dibatalkan
        val cancelledFiltered = viewModel.getFilteredOrders(summary, OrderStatusMapper.STATUS_CANCELLED)
        assertEquals(1, cancelledFiltered.size)
        assertEquals("ORD-CANCELLED", cancelledFiltered[0].key)

        // Filter STATUS_ALL mengembalikan seluruh pesanan lintas status
        val allFiltered = viewModel.getFilteredOrders(summary, FilterOrdersByStatusUseCase.STATUS_ALL)
        assertEquals(4, allFiltered.size)

        // Filter masing-masing status operasional lainnya
        assertEquals(listOf(placed), viewModel.getFilteredOrders(summary, OrderStatusMapper.STATUS_PLACED))
        assertEquals(listOf(shipping), viewModel.getFilteredOrders(summary, OrderStatusMapper.STATUS_SHIPPING))
        assertEquals(listOf(shipped), viewModel.getFilteredOrders(summary, OrderStatusMapper.STATUS_SHIPPED))
    }

    @Test
    fun `processOrders with null or empty list should emit Empty state`() {
        viewModel.processOrders(null)
        assertTrue(viewModel.pipelineState.value is UiState.Empty)

        viewModel.processOrders(emptyList())
        assertTrue(viewModel.pipelineState.value is UiState.Empty)
    }

    @Test
    fun `setError should update state to Error`() {
        viewModel.setError("Database connection error")

        val state = viewModel.pipelineState.value
        assertTrue(state is UiState.Error)
        assertEquals("Database connection error", (state as UiState.Error).message)
    }

    @Test
    fun `refresh should reset pipeline state to Loading`() {
        viewModel.setError("Temporary error")
        viewModel.refresh()
        assertTrue(viewModel.pipelineState.value is UiState.Loading)
    }
}
