package com.northfield.lugtone.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.lugtone.BuildConfig
import com.northfield.lugtone.data.local.LugTonePreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class ProPlan(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY("lugtone_pro_monthly", BillingClient.ProductType.SUBS, "$3.99/mo"),
    YEARLY("lugtone_pro_yearly", BillingClient.ProductType.SUBS, "$24.99/yr"),
    LIFETIME("lugtone_pro_lifetime", BillingClient.ProductType.INAPP, "$49.99"),
}

data class BillingUiState(
    val isPlayProActive: Boolean = false,
    val isProPreviewActive: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val formattedPrices: Map<String, String> = emptyMap(),
    val statusMessage: String? = null,
    val isBillingReady: Boolean = false,
) {
    val isPro: Boolean get() = isPlayProActive || isProPreviewActive
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: LugTonePreferencesRepository,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playProActive = MutableStateFlow(false)
    private val pendingPurchase = MutableStateFlow(false)
    private val billingReady = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val productDetailsMap = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())

    val billingState: StateFlow<BillingUiState> = combine(
        playProActive,
        preferencesRepository.preferencesFlow,
        pendingPurchase,
        productDetailsMap,
        statusMessage,
    ) { livePro, prefs, pending, details, message ->
        val prices = details.mapValues { (_, pd) ->
            pd.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
                ?: pd.oneTimePurchaseOfferDetails?.formattedPrice
                ?: ""
        }.filterValues { it.isNotBlank() }

        BillingUiState(
            isPlayProActive = livePro,
            isProPreviewActive = BuildConfig.DEBUG && prefs.proPreviewEnabled,
            hasPendingPurchase = pending,
            formattedPrices = prices,
            statusMessage = message,
            isBillingReady = billingReady.value,
        )
    }.stateIn(
        scope = scope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = BillingUiState(),
    )

    private val billingClient: BillingClient? = runCatching {
        BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            )
            .enableAutoServiceReconnection()
            .build()
    }.getOrNull()

    init {
        connectAndRefresh()
    }

    fun connectAndRefresh() {
        val client = billingClient ?: return
        if (client.isReady) {
            queryAllProducts()
            refreshPurchases()
            return
        }
        runCatching {
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            billingReady.value = true
                            queryAllProducts()
                            refreshPurchases()
                        } else {
                            billingReady.value = false
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        billingReady.value = false
                    }
                },
            )
        }
    }

    fun refreshPurchases(userInitiated: Boolean = false) {
        val client = billingClient ?: return
        if (!client.isReady) {
            connectAndRefresh()
            return
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            client.queryPurchasesAsync(inappParams) { inappResult, inappPurchases ->
                val all = buildList {
                    if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) addAll(subsPurchases)
                    if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) addAll(inappPurchases)
                }
                applyPurchases(all, userInitiated)
            }
        }
    }

    fun launchPurchaseFlow(activity: Activity, plan: ProPlan) {
        val client = billingClient
        if (client == null || !client.isReady) {
            statusMessage.value = "Google Play Billing unavailable offline. Use Test Pro Preview for QA."
            connectAndRefresh()
            return
        }
        val details = productDetailsMap.value[plan.productId]
        if (details == null) {
            statusMessage.value = "Store product metadata unavailable yet. Retrying catalog…"
            queryAllProducts()
            return
        }
        val paramBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                statusMessage.value = "No active subscription offer found."
                return
            }
            paramBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramBuilder.build()))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    fun restorePurchases() {
        statusMessage.value = "Checking Google Play purchases…"
        refreshPurchases(userInitiated = true)
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        preferencesRepository.setProPreviewEnabled(enabled)
        statusMessage.value = if (enabled) {
            "Test Pro Preview enabled locally"
        } else {
            "Test Pro Preview disabled"
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
                    ?.forEach(::acknowledgePurchase)
                refreshPurchases(userInitiated = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                statusMessage.value = "Purchase canceled."
            }
            else -> {
                statusMessage.value = "Play Billing status: ${result.debugMessage.ifBlank { result.responseCode.toString() }}"
            }
        }
    }

    private fun queryAllProducts() {
        val client = billingClient ?: return
        val subsList = listOf(ProPlan.MONTHLY, ProPlan.YEARLY).map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inappList = listOf(ProPlan.LIFETIME).map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updated = productDetailsMap.value.toMutableMap()
                queryResult.productDetailsList.forEach { updated[it.productId] = it }
                productDetailsMap.value = updated
            }
        }

        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inappList).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updated = productDetailsMap.value.toMutableMap()
                queryResult.productDetailsList.forEach { updated[it.productId] = it }
                productDetailsMap.value = updated
            }
        }
    }

    private fun applyPurchases(purchases: List<Purchase>, userInitiated: Boolean = false) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        var active = false
        var hasPending = false

        for (purchase in purchases) {
            if (purchase.products.none { it in validIds }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    active = true
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }
        val wasActive = playProActive.value
        playProActive.value = active
        pendingPurchase.value = hasPending
        if (active && (!wasActive || userInitiated)) {
            statusMessage.value = "LugTone Pro unlocked via Google Play."
        } else if (hasPending && userInitiated) {
            statusMessage.value = "Purchase pending Google Play confirmation."
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val client = billingClient ?: return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { /* handled asynchronously */ }
    }
}
