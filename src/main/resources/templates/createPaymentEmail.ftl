<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Transaction Created</title>
</head>

<body style="margin:0;padding:0;background-color:#000000;">
<table width="100%" cellpadding="0" cellspacing="0" style="background-color:#000000;">
    <tr>
        <td align="center">

            <table width="600" cellpadding="0" cellspacing="0"
                   style="background-color:#10131a;color:#ffffff;font-family:Arial,Helvetica,sans-serif;">

                <!-- HEADER -->
                <tr>
                    <td align="center" style="padding:30px;">
                        <h1 style="margin:0;font-size:28px;">
                            Payment Successfully Created
                        </h1>
                    </td>
                </tr>

                <!-- GREETING -->
                <tr>
                    <td style="padding:20px 40px;font-size:16px;line-height:1.6;">
                        <p>
                            Hello
                            <strong>${customer}</strong>,
                        </p>

                        <p>
                            Your payment has been successfully created.
                            Below are the details of your transaction:
                        </p>
                    </td>
                </tr>

                <!-- PAYMENT DETAILS -->
                <tr>
                    <td style="padding:0 40px 20px;">
                        <table width="100%" cellpadding="8" cellspacing="0"
                               style="border-collapse:collapse;font-size:14px;">

                            <tr>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Transaction Number
                                </td>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    <strong>${transactionNumber}</strong>
                                </td>
                            </tr>

                            <tr>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Product
                                </td>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    ${product}
                                </td>
                            </tr>

                            <tr>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Amount
                                </td>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Rp ${amount}
                                </td>
                            </tr>

                            <tr>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Account Number
                                </td>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    ${accountNumber}
                                </td>
                            </tr>

                            <tr>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    Payment Gateway
                                </td>
                                <td style="border-bottom:1px solid #5f5e5e;">
                                    ${paymentGateway}
                                </td>
                            </tr>

                            <tr>
                                <td>Status</td>
                                <td>
                                    <strong>${paymentStatus}</strong>
                                </td>
                            </tr>

                        </table>
                    </td>
                </tr>

                <!-- FOOTER -->
                <tr>
                    <td style="padding:20px 40px;font-size:14px;color:#ced4d9;line-height:1.6;">
                        <p>
                            Please complete your payment according to the instructions
                            provided by the selected payment gateway.
                        </p>

                        <p style="margin-top:30px;">
                            Thank you,<br/>
                            <strong>Payment Team</strong>
                        </p>
                    </td>
                </tr>

            </table>

        </td>
    </tr>
</table>
</body>
</html>
