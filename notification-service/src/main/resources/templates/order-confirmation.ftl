<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"></head>
<body>
<h2>Order Confirmation</h2>
<p>Hi ${customerFirstName} ${customerLastName},</p>
<p>Thank you for your order <strong>#${orderId}</strong> placed on ${datePurchased}.</p>

<h3>Order Details</h3>
<table width="100%" border="1" cellpadding="5" cellspacing="0">
    <tr>
        <th>Product</th>
        <th>SKU</th>
        <th>Qty</th>
        <th>Price</th>
    </tr>
    <#if orderProducts??>
    <#list orderProducts as product>
    <tr>
        <td>${product.productName}</td>
        <td>${product.sku}</td>
        <td>${product.quantity}</td>
        <td>${product.price}</td>
    </tr>
    </#list>
    </#if>
</table>

<#if orderTotals??>
<h3>Totals</h3>
<table width="100%" cellpadding="3">
    <#list orderTotals as total>
    <tr>
        <td><strong>${total.code!total.module}</strong></td>
        <td><strong>${total.value}</strong></td>
    </tr>
    </#list>
</table>
</#if>

<h3>Billing Address</h3>
<p>${billingAddress!""}</p>

<#if shippingAddress?? && shippingAddress != "">
<h3>Shipping Address</h3>
<p>${shippingAddress}</p>
</#if>

<#if paymentType??>
<p><strong>Payment:</strong> ${paymentType}</p>
</#if>

<p><strong>Status:</strong> ${orderStatus!""}</p>

<p>Thank you for shopping with ${storeName}!</p>
</body>
</html>
