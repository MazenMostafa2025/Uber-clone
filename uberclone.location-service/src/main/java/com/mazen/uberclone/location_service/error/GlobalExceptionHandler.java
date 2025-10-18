package com.mazen.uberclone.location_service.error;

import com.mazen.uberclone.error.*;

public class GlobalExceptionHandler extends BaseGlobalExceptionHandler {

    @Override
    protected String getServiceName() {
        return "location-service";
    }
}
