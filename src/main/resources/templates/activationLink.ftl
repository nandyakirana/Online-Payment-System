<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Account Activation</title>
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
                        <h1 style="margin:0;font-size:28px;">Activate Your Account</h1>
                    </td>
                </tr>

                <!-- CONTENT -->
                <tr>
                    <td style="padding:20px 40px;font-size:16px;line-height:1.6;">
                        <p>
                            Hello <strong>${name}</strong>,
                        </p>

                        <p>
                            Thank you for registering. To complete your registration,
                            please activate your account by clicking the button below.
                        </p>
                    </td>
                </tr>

                <!-- BUTTON -->
                <tr>
                    <td align="center" style="padding:20px;">
                        <a href="${activationLink}"
                           style="
                               background-color:#e03e2d;
                               color:#ffffff;
                               text-decoration:none;
                               padding:15px 30px;
                               border-radius:4px;
                               font-size:16px;
                               display:inline-block;
                           ">
                            Activate Account
                        </a>
                    </td>
                </tr>

                <!-- FOOTER TEXT -->
                <tr>
                    <td style="padding:20px 40px;font-size:14px;line-height:1.6;color:#ced4d9;">
                        <p>
                            If the button doesn’t work, copy and paste this link into your browser:
                        </p>

                        <p style="word-break:break-all;">
                            ${activationLink}
                        </p>

                        <p>
                            This email was sent on
                            <strong>${date}</strong>
                        </p>

                        <p style="margin-top:30px;">
                            Regards,<br/>
                            <strong>Customer Service</strong>
                        </p>
                    </td>
                </tr>

            </table>
        </td>
    </tr>
</table>
</body>
</html>
