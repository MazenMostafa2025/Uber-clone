package com.mazen.uberclone.ride_service.error;

import com.mazen.uberclone.error.*;

public class GlobalExceptionHandler extends BaseGlobalExceptionHandler {
    @Override
    protected String getServiceName() {
        return "ride-service";
    }
}
