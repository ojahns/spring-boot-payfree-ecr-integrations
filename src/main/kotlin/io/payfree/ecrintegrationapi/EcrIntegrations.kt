package io.payfree.ecrintegrationapi

import com.fasterxml.jackson.annotation.JsonValue
import io.payfree.common.InvoicingResult
import io.payfree.common.Payment
import io.payfree.common.ScanResults
import java.net.URI

interface EcrIntegrations {
    suspend fun createInvoice(
        retailerId: RetailerId,
        storeId: StoreId,
        checkoutAreaId: CheckoutAreaId,
        scanResults: ScanResults,
    ): InvoicingResult

    suspend fun markInvoiceAsPaid(
        retailerId: RetailerId,
        storeId: StoreId,
        checkoutAreaId: CheckoutAreaId,
        externalId: String,
        payment: Payment,
    ): URI
}

data class RetailerId(@get:JsonValue val id: String)

data class StoreId(@get:JsonValue val id: String)

data class CheckoutAreaId(@get:JsonValue val id: String)
