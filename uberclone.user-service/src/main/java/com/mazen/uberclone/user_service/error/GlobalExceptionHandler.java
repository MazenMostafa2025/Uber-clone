package com.mazen.uberclone.user_service.error;

import com.mazen.uberclone.error.*;

public class GlobalExceptionHandler extends BaseGlobalExceptionHandler {
    @Override
    protected String getServiceName() {
        return "user-service";
    }
}
