package io.payfree.ecrintegration

import io.payfree.common.InvoicingResult
import io.payfree.common.Payment
import io.payfree.common.ScanResults
import io.payfree.ecrintegrationapi.CheckoutAreaId
import io.payfree.ecrintegrationapi.EcrIntegrations
import io.payfree.ecrintegrationapi.RetailerId
import io.payfree.ecrintegrationapi.StoreId
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.security.Principal

@RestController
@Validated
@Tag(
    name = "ecr-integration-api",
    description = "Endpoints allowing the payfree-box to create an invoice for scanned items and pass on payment details.",
)
internal class CheckoutController(
    private val ecrIntegrations: EcrIntegrations,
) {

    @PostMapping("/retailers/{retailerId}/stores/{storeId}/checkout-areas/{checkoutAreaId}/invoices", produces = [MediaType.APPLICATION_JSON_VALUE])
    suspend fun invoices(
        @PathVariable retailerId: RetailerId,
        @PathVariable storeId: StoreId,
        @PathVariable checkoutAreaId: CheckoutAreaId,
        @RequestBody scanResults: ScanResults,
    ): InvoicingResult = ecrIntegrations.createInvoice(retailerId, storeId, scanResults)

    @PostMapping("/retailers/{retailerId}/stores/{storeId}/checkout-areas/{checkoutAreaId}/invoices/{externalId}/payment", produces = [ MediaType.APPLICATION_JSON_VALUE ])
    suspend fun markAsPaid(
        @PathVariable retailerId: RetailerId,
        @PathVariable storeId: StoreId,
        @PathVariable checkoutAreaId: CheckoutAreaId,
        @PathVariable externalId: String,
        @RequestBody payment: Payment,
        principal: Principal,
    ) : URI = ecrIntegrations.markInvoiceAsPaid(retailerId, storeId, checkoutAreaId, externalId, payment)
}