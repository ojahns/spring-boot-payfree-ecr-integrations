package io.payfree.ecrintegration.retailerintegration

import io.payfree.common.*
import io.payfree.ecrintegrationapi.RetailerId
import io.payfree.ecrintegrationapi.StoreId
import io.payfree.retailer.inventory.ScannedProducts
import mu.KotlinLogging
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import java.net.URI

internal class PayfreeServerException(message: String, cause: Throwable) : Exception(message, cause)

@Service
 class PayfreeServerService(
    private val payfreeServerWebClient: WebClient,
) {
    private val log = KotlinLogging.logger { }

    suspend fun findMatchingProducts(retailerId: RetailerId, storeId: StoreId, scanPasses: List<ScanPass>): ScannedProducts {
        val action = "finding matching products"
        val path = "/retailers/${retailerId.id}/stores/${storeId.id}/inventory/find-matching-products"
        return payfreeServerWebClient
            .post()
            .uri(path)
            .bodyValue(scanPasses)
            .retrieve()
            .bodyToMono<ScannedProducts>()
            .logRequest(log, action, path)
            .onErrorMapToPayfreeServerException(action)
            .awaitSingleLoggingRequestDuration(log, path)
    }

    suspend fun markAsPaid(retailerId: RetailerId, storeId: StoreId, soldEpcs: Set<EPC>) {
        val action = "marking EPCs as paid"
        val path = "/retailers/${retailerId.id}/stores/${storeId.id}/inventory/mark-as-paid"
        payfreeServerWebClient
            .post()
            .uri(path)
            .bodyValue(soldEpcs)
            .retrieve()
            .toBodilessEntity()
            .logRequest(log, action, path)
            .onErrorMapToPayfreeServerException(action)
            .awaitSingleLoggingRequestDuration(log, path)
    }

    suspend fun saveReceipt(checkoutId: CheckoutId, file: ByteArray): URI {
        val action = "save receipt"
        val path = "/receipts/${checkoutId.id}"
        return payfreeServerWebClient
            .post()
            .uri(path)
            .contentType(MediaType.APPLICATION_PDF)
            .bodyValue(file)
            .retrieve()
            .bodyToMono<URI>()
            .logRequest(log, action, path)
            .onErrorMapToPayfreeServerException(action)
            .awaitSingleLoggingRequestDuration(log, path)
    }

    private fun <T : Any> Mono<T>.onErrorMapToPayfreeServerException(action: String) =  onErrorMap { ex -> PayfreeServerException("Error when $action: ${ex.message}", ex) }
}
