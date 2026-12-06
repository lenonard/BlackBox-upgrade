package top.niunaijun.blackbox.fake.frameworks;

import android.os.IBinder;
import android.os.IInterface;

import java.lang.reflect.ParameterizedType;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.utils.Reflector;

/**
 * Created by BlackBox on 2022/3/23.
 */
public abstract class BlackManager<Service extends IInterface> {
    public static final String TAG = "BlackManager";

    private Service mService;

    protected abstract String getServiceName();

    public synchronized Service getService() {
        if (mService != null && mService.asBinder().pingBinder() && mService.asBinder().isBinderAlive()) {
            return mService;
        }
        try {
            IBinder binder = BlackBoxCore.get().getService(getServiceName());
            if (binder == null || !binder.isBinderAlive()) {
                mService = null;
                return null;
            }
            final Service service = Reflector.on(getTClass().getName() + "$Stub")
                    .method("asInterface", IBinder.class).call(binder);
            if (service == null) {
                mService = null;
                return null;
            }
            final IBinder serviceBinder = service.asBinder();
            if (serviceBinder == null) {
                mService = null;
                return null;
            }
            serviceBinder.linkToDeath(() -> {
                synchronized (BlackManager.this) {
                    if (mService == service) mService = null;
                }
            }, 0);
            mService = serviceBinder.isBinderAlive() ? service : null;
            return mService;
        } catch (Throwable e) {
            mService = null;
            e.printStackTrace();
            return null;
        }
    }

    private Class<Service> getTClass() {
        return (Class<Service>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }
}
