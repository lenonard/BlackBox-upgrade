package top.niunaijun.blackbox.core.system.user;

import android.os.Parcel;
import android.os.RemoteException;

import androidx.core.util.AtomicFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import top.niunaijun.blackbox.core.env.BEnvironment;
import top.niunaijun.blackbox.core.system.ISystemService;
import top.niunaijun.blackbox.core.system.pm.BPackageManagerService;
import top.niunaijun.blackbox.utils.CloseUtils;
import top.niunaijun.blackbox.utils.FileUtils;

/**
 * Created by Milk on 4/22/21.
 * * ∧＿∧
 * (`･ω･∥
 * 丶　つ０
 * しーＪ
 * 此处无Bug
 */
public class BUserManagerService extends IBUserManagerService.Stub implements ISystemService {
    private static BUserManagerService sService = new BUserManagerService();
    public final HashMap<Integer, BUserInfo> mUsers = new HashMap<>();
    private final HashMap<Integer, String[]> mTestIdentities = new HashMap<>();
    public final Object mUserLock = new Object();

    public static BUserManagerService get() {
        return sService;
    }

    @Override
    public void systemReady() {
        scanUserL();
    }

    @Override
    public BUserInfo getUserInfo(int userId) {
        synchronized (mUsers) { return mUsers.get(userId); }
    }

    @Override
    public boolean exists(int userId) {
        synchronized (mUsers) { return mUsers.containsKey(userId); }
    }

    @Override
    public BUserInfo createUser(int userId) throws RemoteException {
        synchronized (mUserLock) {
            if (exists(userId)) {
                return getUserInfo(userId);
            }
            return createUserLocked(userId);
        }
    }

    @Override
    public List<BUserInfo> getUsers() {
        synchronized (mUsers) {
            ArrayList<BUserInfo> bUsers = new ArrayList<>();
            for (BUserInfo value : mUsers.values()) {
                if (value.id >= 0) {
                    bUsers.add(value);
                }
            }
            Collections.sort(bUsers, (left, right) -> Integer.compare(left.id, right.id));
            return bUsers;
        }
    }

    public List<BUserInfo> getAllUsers() {
        synchronized (mUsers) {
            return new ArrayList<>(mUsers.values());
        }
    }

    @Override
    public void deleteUser(int userId) throws RemoteException {
        synchronized (mUserLock) {
            BPackageManagerService.get().deleteUser(userId);
            synchronized (mUsers) {

                identityFile(userId).delete();
                mTestIdentities.remove(userId);
                mUsers.remove(userId);
                saveUserInfoLocked();
                FileUtils.deleteDir(BEnvironment.getUserDir(userId));
                FileUtils.deleteDir(BEnvironment.getExternalUserDir(userId));
            }
        }
    }

    private BUserInfo createUserLocked(int userId) {
        BUserInfo bUserInfo = new BUserInfo();
        bUserInfo.id = userId;
        bUserInfo.status = BUserStatus.ENABLE;
        bUserInfo.createTime = System.currentTimeMillis();
        synchronized (mUsers) {
            mUsers.put(userId, bUserInfo);
            saveUserInfoLocked();
        }
        return bUserInfo;
    }

    // Separate version-independent storage: do not alter the persisted BUserInfo parcel.
    private AtomicFile identityFile(int userId) {
        return new AtomicFile(new File(BEnvironment.getSystemDir(), "test-identity-" + userId + ".properties"));
    }

    @Override
    public String[] getTestIdentity(int userId) {
        synchronized (mUsers) {
            if (userId < 0 || !mUsers.containsKey(userId)) return null;
            if (mTestIdentities.containsKey(userId)) {
                String[] cached = mTestIdentities.get(userId);
                return cached == null ? null : cached.clone();
            }
            try (FileInputStream in = identityFile(userId).openRead()) {
                Properties p = new Properties();
                p.load(in);
                String pkg = p.getProperty("package", "");
                String imei = p.getProperty("imei", "");
                String serial = p.getProperty("serial", "");
                if (!validIdentity(pkg, imei, serial)) return null;
                String[] profile = new String[] {pkg, imei, serial};
                mTestIdentities.put(userId, profile);
                return profile.clone();
            } catch (IOException | IllegalArgumentException e) {
                mTestIdentities.put(userId, null);
                return null;
            }
        }
    }

    private static boolean validIdentity(String pkg, String imei, String serial) {
        return pkg != null && pkg.length() <= 255
                && pkg.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+")
                && imei != null && (imei.isEmpty() || imei.matches("[0-9]{15}"))
                && serial != null && serial.length() <= 64
                && (serial.isEmpty() || serial.matches("[A-Za-z0-9_-]+"))
                && (!imei.isEmpty() || !serial.isEmpty());
    }

    @Override
    public boolean setTestIdentity(int userId, String packageName, String imei, String serial) {
        synchronized (mUsers) {
            if (userId < 0 || !mUsers.containsKey(userId)) return false;
            AtomicFile file = identityFile(userId);
            if ("".equals(packageName) && "".equals(imei) && "".equals(serial)) {
                file.delete();
                if (file.getBaseFile().exists()) return false;
                mTestIdentities.put(userId, null);
                return true;
            }
            if (!validIdentity(packageName, imei, serial)) return false;
            File parent = file.getBaseFile().getParentFile();
            if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) return false;
            Properties p = new Properties();
            p.setProperty("package", packageName);
            p.setProperty("imei", imei);
            p.setProperty("serial", serial);
            FileOutputStream out = null;
            try {
                out = file.startWrite();
                p.store(out, "BlackBox local test identity");
                file.finishWrite(out);
                mTestIdentities.put(userId, new String[] {packageName, imei, serial});
                return true;
            } catch (IOException e) {
                if (out != null) file.failWrite(out);
                return false;
            }
        }
    }

    private void saveUserInfoLocked() {
        Parcel parcel = Parcel.obtain();
        AtomicFile atomicFile = new AtomicFile(BEnvironment.getUserInfoConf());
        FileOutputStream fileOutputStream = null;
        try {
            ArrayList<BUserInfo> bUsers = new ArrayList<>(mUsers.values());
            parcel.writeTypedList(bUsers);
            try {
                fileOutputStream = atomicFile.startWrite();
                FileUtils.writeParcelToOutput(parcel, fileOutputStream);
                atomicFile.finishWrite(fileOutputStream);
            } catch (IOException e) {
                e.printStackTrace();
                atomicFile.failWrite(fileOutputStream);
            } finally {
                CloseUtils.close(fileOutputStream);
            }
        } finally {
            parcel.recycle();
        }
    }

    private void scanUserL() {
        synchronized (mUserLock) {
            Parcel parcel = Parcel.obtain();
            InputStream is = null;
            try {
                File userInfoConf = BEnvironment.getUserInfoConf();
                if (!userInfoConf.exists()) {
                    return;
                }
                is = new FileInputStream(BEnvironment.getUserInfoConf());
                byte[] bytes = FileUtils.toByteArray(is);
                parcel.unmarshall(bytes, 0, bytes.length);
                parcel.setDataPosition(0);

                ArrayList<BUserInfo> loadUsers = parcel.createTypedArrayList(BUserInfo.CREATOR);
                if (loadUsers == null)
                    return;
                synchronized (mUsers) {
                    mUsers.clear();
                    for (BUserInfo loadUser : loadUsers) {
                        mUsers.put(loadUser.id, loadUser);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                parcel.recycle();
                CloseUtils.close(is);
            }
        }
    }
}