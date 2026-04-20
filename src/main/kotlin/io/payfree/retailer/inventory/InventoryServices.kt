package io.payfree.retailer.inventory

import io.payfree.common.AlreadyBoughtItem
import io.payfree.common.EPC
import io.payfree.retailer.Product

data class ScannedProduct(
    val product: Product,
    val epcs: Set<EPC>,
)

data class ScannedProducts(
    val unsold: List<ScannedProduct>,
    val sold: List<AlreadyBoughtItem>,
    val unknown: Set<EPC>,
)