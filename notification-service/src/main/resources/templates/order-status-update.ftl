<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"></head>
<body>
<h2>Order Status Update</h2>
<p>Hi ${firstName} ${lastName},</p>
<p>Your order <strong>#${orderId}</strong> placed on ${datePurchased} has been updated.</p>

<p><strong>New Status:</strong> ${orderStatus}</p>
<p><strong>Date:</strong> ${statusDate!""}</p>

<#if statusComments?? && statusComments != "">
<p><strong>Comments:</strong> ${statusComments}</p>
</#if>

<p>Thank you for shopping with ${storeName}!</p>
</body>
</html>
