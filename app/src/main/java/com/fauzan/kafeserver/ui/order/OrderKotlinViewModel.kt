package com.fauzan.kafeserver.ui.order

import androidx.lifecycle.ViewModel
import com.fauzan.kafeserver.common.Common
import com.fauzan.kafeserver.domain.mapper.OrderStatusMapper
import com.fauzan.kafeserver.domain.model.UiState
import com.fauzan.kafeserver.domain.usecase.FilterOrdersByStatusUseCase
import com.fauzan.kafeserver.model.OrderModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel pesanan dapur (KDS) berbasis Kotlin StateFlow dan
 * FilterOrdersByStatusUseCase untuk mengelola pipeline pesanan secara real-time.
 */
class OrderKotlinViewModel(
    private val filterOrdersUseCase: FilterOrdersByStatusUseCase = FilterOrdersByStatusUseCase()
) : ViewModel() {

    private val _pipelineState = MutableStateFlow<UiState<FilterOrdersByStatusUseCase.KitchenPipelineSummary>>(UiState.Loading)
    val pipelineState: StateFlow<UiState<FilterOrdersByStatusUseCase.KitchenPipelineSummary>> = _pipelineState.asStateFlow()

    private val _currentStatusFilter = MutableStateFlow(FilterOrdersByStatusUseCase.STATUS_ALL)
    val currentStatusFilter: StateFlow<Int> = _currentStatusFilter.asStateFlow()

    private var activeOrders: List<OrderModel> = emptyList()
    private var orderRef: DatabaseReference? = null
    private var orderEventListener: ValueEventListener? = null

    /**
     * Memuat pesanan langsung dari Firebase Realtime Database dengan pembaruan real-time.
     */
    fun loadOrders() {
        _pipelineState.value = UiState.Loading
        try {
            val ref = FirebaseDatabase.getInstance().getReference(Common.ORDER_REF)
            orderRef = ref

            // Lepas listener sebelumnya jika ada agar tidak terjadi pendaftaran ganda
            orderEventListener?.let { existingListener ->
                ref.removeEventListener(existingListener)
            }

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val orders = mutableListOf<OrderModel>()
                    for (item in snapshot.children) {
                        val order = item.getValue(OrderModel::class.java)
                        if (order != null) {
                            order.key = item.key
                            orders.add(order)
                        }
                    }
                    orders.sortBy { it.createDate }
                    activeOrders = orders
                    processOrders(orders)
                }

                override fun onCancelled(error: DatabaseError) {
                    setError(error.message)
                }
            }
            orderEventListener = listener
            ref.addValueEventListener(listener)
        } catch (e: Exception) {
            setError(e.message ?: "Failed to connect to Firebase")
        }
    }

    /**
     * Mengatur filter status aktif (STATUS_ALL untuk semua pesanan, atau konstanta OrderStatusMapper.STATUS_*).
     */
    fun setStatusFilter(status: Int) {
        _currentStatusFilter.value = status
    }

    /**
     * Memperbarui pipeline dapur dengan daftar pesanan terbaru yang masuk.
     */
    fun processOrders(orders: List<OrderModel>?) {
        if (orders.isNullOrEmpty()) {
            activeOrders = emptyList()
            _pipelineState.value = UiState.Empty
        } else {
            activeOrders = orders
            val summary = filterOrdersUseCase(orders)
            _pipelineState.value = UiState.Success(summary)
        }
    }

    /**
     * Mengembalikan daftar pesanan sesuai kode filter yang dipilih tanpa bentrokan antara STATUS_ALL dan STATUS_CANCELLED.
     */
    fun getFilteredOrders(summary: FilterOrdersByStatusUseCase.KitchenPipelineSummary, filter: Int): List<OrderModel> {
        return when (filter) {
            OrderStatusMapper.STATUS_PLACED -> summary.placedOrders
            OrderStatusMapper.STATUS_SHIPPING -> summary.shippingOrders
            OrderStatusMapper.STATUS_SHIPPED -> summary.shippedOrders
            OrderStatusMapper.STATUS_CANCELLED -> summary.cancelledOrders
            FilterOrdersByStatusUseCase.STATUS_ALL -> summary.allOrders
            else -> summary.allOrders
        }
    }

    /**
     * Memancarkan status kesalahan untuk ditampilkan pada layar KDS.
     */
    fun setError(message: String) {
        _pipelineState.value = UiState.Error(message)
    }

    fun refresh() {
        _pipelineState.value = UiState.Loading
    }

    override fun onCleared() {
        orderEventListener?.let { listener ->
            orderRef?.removeEventListener(listener)
        }
        orderEventListener = null
        orderRef = null
        super.onCleared()
    }
}
