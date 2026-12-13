package com.wrapper.proxyapplication;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.widget.Toast;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public abstract class WrapperProxyApplication extends Application {
    static Context baseContext;
    static Application shellApp = null;
    static String pkgName = "com.ktv.phone.vod";
    static String className = "com.ktv.phone.vod.MyApplication";
    static String tinkerApp = "tinker not support";
    static ClassLoader mLoader = null;
    static String protectlib = "libshell-super.com.ktv.phone.vod.so";
    static String protectlibx86 = "libshellx-super.com.ktv.phone.vod.so";
    static String shellsuperversion = "4.6.2.2";
    static String waringmsg = "Your protected app is trial version";
    static String errormsg = null;
    static String reportapiclass = "xxxx1";
    static String reportapimethod = "xxxx2";
    static String dynconfclass = "xxxx3";
    static String dynconfmethod = "xxxx4";
    static int yaqdate = 0;
    static Toast mtoast = null;
    static int counter = 0;
    Timer timer = new Timer();
    Timer actiontimer = new Timer();
    Handler mHandler = null;
    TimerTask toasttask = new TimerTask() { // from class: com.wrapper.proxyapplication.WrapperProxyApplication.1
        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            WrapperProxyApplication.this.mHandler.post(new Runnable() { // from class: com.wrapper.proxyapplication.WrapperProxyApplication.1.1
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(WrapperProxyApplication.this, WrapperProxyApplication.waringmsg, 1).show();
                }
            });
        }
    };
    TimerTask errortoasttask = new TimerTask() { // from class: com.wrapper.proxyapplication.WrapperProxyApplication.2
        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            WrapperProxyApplication.this.mHandler.post(new Runnable() { // from class: com.wrapper.proxyapplication.WrapperProxyApplication.2.1
                @Override // java.lang.Runnable
                public void run() {
                    if (WrapperProxyApplication.errormsg != null) {
                        Toast.makeText(WrapperProxyApplication.this, WrapperProxyApplication.errormsg, 1).show();
                    }
                    WrapperProxyApplication.errormsg = null;
                }
            });
        }
    };

    static native void unsetenv(String str);

    native void Ooo0ooO0oO();

    protected abstract void initProxyApplication(Context context);

    static Context getWrapperProxyAppBaseContext() {
        return baseContext;
    }

    private synchronized boolean Fixappname() {
        if (className.startsWith(".")) {
            className = super.getPackageName() + className;
        } else if (className.indexOf(".") < 0) {
            className = super.getPackageName() + "." + className;
        }
        return true;
    }

    public static void fixAndroid(Context context, Application application) {
        if (Build.VERSION.SDK_INT == 28) {
            try {
                ClassLoader mClassLoader = context.getClassLoader();
                mLoader = AndroidNClassLoader.inject(mClassLoader, application);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
    }

    private static String getVersionCode(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "0";
        }
    }

    @Override // android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        baseContext = getBaseContext();
        if (shellApp == null) {
            shellApp = this;
        }
        Fixappname();
        initProxyApplication(context);
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        Ooo0ooO0oO();
        this.mHandler = new Handler(getMainLooper());
        if (yaqdate != 0) {
            this.timer.schedule(this.toasttask, 0L, 3000L);
        }
        this.actiontimer.schedule(this.errortoasttask, 0L, 3000L);
    }
}
