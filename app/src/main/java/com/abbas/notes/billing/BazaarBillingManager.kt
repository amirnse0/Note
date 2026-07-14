package com.abbas.notes.billing

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import com.abbas.core.data.reopsitory.ProRepository
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.abbas.notes.secret.BazaarConfig

/**
 * Thin wrapper around Poolakey (Cafe Bazaar in-app billing) for the Pro subscription.
 *
 * Lifecycle: call [connect] once the owning activity is created and [disconnect] when it is
 * destroyed. On a successful connection it refreshes the cached Pro status from Bazaar. Purchases
 * and refreshes write the entitlement into [ProRepository], which the rest of the app observes.
 */
class BazaarBillingManager(
    context: Context,
    private val proRepository: ProRepository,
) {

    // Persisting the entitlement must outlive the purchase callback, so use a dedicated scope
    // rather than the activity's (DataStore does its I/O off this dispatcher internally).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val payment = Payment(
        context = context,
        config = PaymentConfiguration(
            localSecurityCheck = if (BazaarConfig.PUBLIC_KEY.isBlank()) {
                SecurityCheck.Disable
            } else {
                SecurityCheck.Enable(rsaPublicKey = BazaarConfig.PUBLIC_KEY)
            },
        ),
    )

    private var connection: Connection? = null
    private var connected = false

    fun connect() {
        connection = payment.connect {
            connectionSucceed {
                connected = true
                refreshProStatus()
            }
            connectionFailed { connected = false }
            disconnected { connected = false }
        }
    }

    fun disconnect() {
        connection?.disconnect()
        connection = null
        connected = false
    }

    /** Queries Bazaar for the user's subscriptions and updates the cached Pro entitlement. */
    fun refreshProStatus() {
        if (!connected) return
        payment.getSubscribedProducts {
            querySucceed { purchasedProducts ->
                val active = purchasedProducts.any { it.productId == BazaarConfig.SUBSCRIPTION_SKU }
                scope.launch { proRepository.setPro(active) }
            }
            queryFailed { /* keep the last cached value */ }
        }
    }

    /**
     * Launches the Bazaar subscription flow for the Pro product.
     * @param registry the owning activity's [ActivityResultRegistry].
     * @param onResult invoked with success plus an optional error/status message.
     */
    fun subscribeToPro(
        registry: ActivityResultRegistry,
        onResult: (success: Boolean, message: String?) -> Unit,
    ) {
        if (!connected) {
            onResult(false, MESSAGE_NOT_CONNECTED)
            return
        }
        payment.subscribeProduct(
            registry = registry,
            request = PurchaseRequest(productId = BazaarConfig.SUBSCRIPTION_SKU),
        ) {
            purchaseSucceed {
                scope.launch { proRepository.setPro(true) }
                onResult(true, null)
                refreshProStatus()
            }
            purchaseCanceled { onResult(false, MESSAGE_CANCELED) }
            purchaseFailed { throwable -> onResult(false, throwable.message) }
            failedToBeginFlow { throwable -> onResult(false, throwable.message) }
        }
    }

    companion object {
        const val MESSAGE_NOT_CONNECTED = "not_connected"
        const val MESSAGE_CANCELED = "canceled"
    }
}
