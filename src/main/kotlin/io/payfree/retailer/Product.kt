package io.payfree.retailer

import io.payfree.common.GrossUnitPrice
import io.payfree.common.ProductIdentifier

/** @param externalProductKey This key is used to communicate with an external electronic cash register system (ECR)
 *  to add products to a shopping cart. Afterward we want to create our invoice. Depending on the ECR it could contain an SKU,
 *  EAN or a similar key. It's not necessarily the original id from the product import.
 *  @param price the price to pay, full or discounted
 *  @param priceBeforeDiscount the original price, if we have discount otherwise null
 *  @param displayNumber human-readable number to display
 */
data class Product(
    val productIdentifier: ProductIdentifier,
    val externalProductKey: ExternalProductKey?,
    val productName: String,
    val price: GrossUnitPrice,
    val priceBeforeDiscount: GrossUnitPrice?,
    val discountable: Boolean?,
    val tagType: String?,
    val displayNumber: String,
    val storeId: String,
    val purchasableWithoutInventory: Boolean?,
    val requiredAge: Int,
    val size: String?,
    val category: String?,
)

data class ExternalProductKey(val externalKey: String)