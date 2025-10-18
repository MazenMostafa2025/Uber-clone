package com.mazen.uberclone.notification_service.error;

import com.mazen.uberclone.error.*;

public class GlobalExceptionHandler extends BaseGlobalExceptionHandler {

    @Override
    protected String getServiceName() {
        return "notification-service";
    }
}
