package io.payfree.ecrintegration

import io.payfree.common.InvoicingResult
import io.payfree.common.Payment
import io.payfree.common.ScanResults
import io.payfree.ecrintegrationapi.CheckoutAreaId
import io.payfree.ecrintegrationapi.EcrIntegrations
import io.payfree.ecrintegrationapi.RetailerId
import io.payfree.ecrintegrationapi.StoreId
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.security.Principal
import io.swagger.v3.oas.annotations.parameters.RequestBody as RequestBodyDefinition

@RestController
@Validated
@Tag(
    name = "ecr-integration-api",
    description = "Endpoints allowing the payfree-box to create an invoice for scanned items and pass on payment details.",
)
class CheckoutController(
    private val ecrIntegrations: EcrIntegrations,
) {

    @Operation(
        summary = "create invoice",
        description = "Returns an invoice for checkout area, corresponding to submitted scan result.",
        parameters = [
            Parameter(name = "retailerId", description = "Retailer ID", required = true, example = "{{retailer-id}}", schema = Schema(type = "string")),
            Parameter(name = "storeId", description = "Store ID", required = true, example = "{{store-id}}", schema = Schema(type = "string")),
            Parameter(name = "checkoutAreaId", description = "Checkout Area ID", required = true, example = "{{checkout-area-id}}", schema = Schema(type = "string")),
        ],
        requestBody = RequestBodyDefinition(
            description = "Scan results",
            required = true,
            content = [Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = Schema(implementation = ScanResults::class),
                examples = [
                    ExampleObject(
                        name = "scan results",
                        summary = "Example of a scan result containing a single EPC",
                        value = """
                            {
                                "scanPasses": [{
                                    "tagTypes": [ "*" ],
                                    "items": [
                                        "307986ca0269840000001a85"
                                    ]
                                }],
                                "loyaltyCodes": [ ]
                            }
                        """,
                    ),
                ]
            )],
        ),
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "OK",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = InvoicingResult::class),
                    examples = [
                        ExampleObject(
                            name = "Coke invoice",
                            summary = "Example for an Invoice of that product that is matching the scanned EPC from the request.",
                            value = """
                                {
                                    "invoice": {
                                        "externalId": "P001100002153",
                                        "transactionReference": "P001100002153",
                                        "items": [
                                            {
                                                "productIdentifier": {
                                                    "productIdentifier": "00000000000004",
                                                    "productIdentifierType": "EAN"
                                                },
                                                "productName": "Cola 0,5l",
                                                "quantity": 1,
                                                "unitPrice": {
                                                    "grossAmount": 4.5,
                                                    "currencyCode": "EUR",
                                                    "vatPercentage": {
                                                        "percentage": 0.19
                                                    }
                                                },
                                                "unitPriceBeforeDiscount": null,
                                                "appliedPromotions": [],
                                                "electronicProductCodes": [
                                                    "307986ca0269840000001a85"
                                                ],
                                                "totalGrossPrice": {
                                                    "grossAmount": 4.5,
                                                    "currencyCode": "EUR"
                                                },
                                                "requiredAge": 0
                                            }
                                        ],
                                        "appliedMembership": null,
                                        "appliedCoupons": [],
                                        "appliedPromotions": [],
                                        "vatDetailsByPercentage": {
                                            "0.19": {
                                                "percentage": {
                                                    "percentage": 0.19
                                                },
                                                "vat": {
                                                    "vatAmount": 0.72,
                                                    "currencyCode": "EUR"
                                                }
                                            }
                                        },
                                        "totalGrossPrice": {
                                            "grossAmount": 4.5,
                                            "currencyCode": "EUR"
                                        },
                                        "createdAt": "2024-08-01T11:04:09Z",
                                        "totalVat": {
                                            "vatAmount": 0.72,
                                            "currencyCode": "EUR"
                                        },
                                        "isAgeRestricted": false
                                    },
                                    "alreadyBought": []
                                }
                            """
                        )
                    ]
                )]
            )
        ]
    )
    @PostMapping("/retailers/{retailerId}/stores/{storeId}/checkout-areas/{checkoutAreaId}/invoices", produces = [ MediaType.APPLICATION_JSON_VALUE ])
    suspend fun invoices(
        @PathVariable retailerId: RetailerId,
        @PathVariable storeId: StoreId,
        @PathVariable checkoutAreaId: CheckoutAreaId,
        @RequestBody scanResults: ScanResults,
    ): InvoicingResult = ecrIntegrations.createInvoice(retailerId, storeId, checkoutAreaId, scanResults)

    @Operation(
        summary = "report payment of an invoice",
        description = "Marks invoice as paid in the ECR. Returns a receipt URL to be displayed in the checkout area.",
        parameters = [
            Parameter(name = "retailerId", description = "Retailer ID", required = true, example = "{{retailer-id}}", schema = Schema(type = "string")),
            Parameter(name = "storeId", description = "Store ID", required = true, example = "{{store-id}}", schema = Schema(type = "string")),
            Parameter(name = "checkoutAreaId", description = "Checkout Area ID", required = true, example = "{{checkout-area-id}}", schema = Schema(type = "string")),
            Parameter(name = "externalId", description = "ID generated by the ECR for referencing it.", required = true, example = "P001100002153", schema = Schema(type = "string")),
        ],
        requestBody = RequestBodyDefinition(
            description = "Scan results",
            required = true,
            content = [Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = Schema(implementation = Payment::class),
                examples = [
                    ExampleObject(
                        name = "payment of coke",
                        summary = "Example for an terminal payment.",
                        value = """
                            {
                                "epcs": [ "307986ca0269840000001a85" ],
                                "paymentMethod": {
                                    "transactionId": "2158fb65-3fac-4ce9-a8f0-e917400ab535",
                                    "terminalId": "52007418",
                                    "traceNumber": "002156",
                                    "receiptNumber": "0673",
                                    "amount": {
                                        "amount": 4.5,
                                        "currencyCode": "EUR"
                                    },
                                    "timestamp": 1722422575.000000000,
                                    "time": "104255",
                                    "dateDay": "0731",
                                    "card": {
                                        "type": "5",
                                        "operator": "0",
                                        "name": "girocard",
                                        "number": "4589527420210812378"
                                    },
                                    "retailerReceipt": "           ** faked retailer receipt **           ",
                                    "customerReceipt": "           ** faked customer receipt **            ",
                                    "type": "PAYMENT_TERMINAL"
                                },
                                "checkoutId": "21214ebe-bef3-49c8-b939-713ff3570cc6",
                                "customInvoiceNumber": null
                            }
                        """,
                    ),
                ]
            )],
        ),
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "OK",
                content = [Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = String::class),
                    examples = [
                        ExampleObject(
                            name = "Coke receipt",
                            summary = "A url to the receipt for purchased good",
                            value = """
                                "https://arapay.eu:9202/ccos/api/digital-document/receipts/6a11b4da-4c1d-4ede-b847-11acf1a765c8/download"
                            """
                        )
                    ]
                )]
            )
        ]
    )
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