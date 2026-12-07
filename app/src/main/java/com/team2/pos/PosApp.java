package com.team2.pos;

import android.app.Application;

public class PosApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ServiceLocator.init(this);
    }
}
