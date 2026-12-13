package com.wrapper.proxyapplication;

import android.annotation.SuppressLint;
import android.os.Build;
import dalvik.system.DexFile;
import dalvik.system.PathClassLoader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes.dex */
public class CustomerClassLoader extends PathClassLoader {
    private static final boolean VERBOSE_DEBUG = false;
    private boolean initialized;
    private final String libPath;
    private final String mDexOutputPath;
    private DexFile[] mDexs;
    private File[] mFiles;
    private String[] mLibPaths;
    private String[] mPaths;
    private ZipFile[] mZips;
    private final String path;

    private native int ShowLogs(String str, int i);

    public CustomerClassLoader(String path, String optimizedDirectory, String libPath, ClassLoader parent) throws IllegalAccessException, NoSuchFieldException, IOException, IllegalArgumentException, NullPointerException {
        super("", libPath, parent.getParent());
        if (path == null || optimizedDirectory == null) {
            throw new NullPointerException();
        }
        this.path = path;
        this.libPath = libPath;
        this.mDexOutputPath = optimizedDirectory;
        try {
            Field parentLoader = findField(parent, "parent");
            parentLoader.set(parent, this);
            ensureInit();
        } catch (IOException e2) {
            throw e2;
        } catch (NoSuchFieldException e) {
            throw e;
        }
    }

    private synchronized void ensureInit() throws IOException {
        if (this.initialized) {
            return;
        }
        this.initialized = true;
        this.mPaths = this.path.split(":");
        int length = this.mPaths.length;
        this.mFiles = new File[length];
        this.mZips = new ZipFile[length];
        this.mDexs = new DexFile[length];
        for (int i = 0; i < length; i++) {
            File pathFile = new File(this.mPaths[i]);
            this.mFiles[i] = pathFile;
            if (Build.VERSION.SDK_INT > 33) {
                pathFile.setReadOnly();
            }
            if (pathFile.isFile()) {
                try {
                    this.mZips[i] = new ZipFile(pathFile);
                } catch (IOException e) {
                }
                try {
                    if (this.mDexOutputPath != null) {
                        String outputName = generateOutputName(this.mPaths[i], this.mDexOutputPath);
                        this.mDexs[i] = DexFile.loadDex(this.mPaths[i], outputName, 0);
                    } else {
                        continue;
                    }
                } catch (IOException e2) {
                    throw new IOException("load dex fail");
                } catch (RuntimeException e3) {
                    throw new IOException("load dex fail");
                }
            }
        }
        String pathList = System.getProperty("java.library.path", ".");
        String pathSep = System.getProperty("path.separator", ":");
        String fileSep = System.getProperty("file.separator", "/");
        if (this.libPath != null) {
            if (pathList.length() > 0) {
                String tmpPathList = this.libPath + pathSep + pathList;
                pathList = tmpPathList;
            } else {
                pathList = this.libPath;
            }
        }
        this.mLibPaths = pathList.split(pathSep);
        int length2 = this.mLibPaths.length;
        for (int i2 = 0; i2 < length2; i2++) {
            if (!this.mLibPaths[i2].endsWith(fileSep)) {
                StringBuilder sb = new StringBuilder();
                String[] strArr = this.mLibPaths;
                sb.append(strArr[i2]);
                sb.append(fileSep);
                strArr[i2] = sb.toString();
            }
        }
    }

    private static String generateOutputName(String sourcePathName, String outputDir) {
        String sourceFileName;
        StringBuilder newStr = new StringBuilder(80);
        newStr.append(outputDir);
        if (!outputDir.endsWith("/")) {
            newStr.append("/");
        }
        int lastSlash = sourcePathName.lastIndexOf("/");
        if (lastSlash < 0) {
            sourceFileName = sourcePathName;
        } else {
            sourceFileName = sourcePathName.substring(lastSlash + 1);
        }
        int lastDot = sourceFileName.lastIndexOf(".");
        if (lastDot < 0) {
            newStr.append(sourceFileName);
        } else {
            newStr.append((CharSequence) sourceFileName, 0, lastDot);
        }
        newStr.append(".dex");
        return newStr.toString();
    }

    @Override // dalvik.system.BaseDexClassLoader, java.lang.ClassLoader
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            ensureInit();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        int length = this.mPaths.length;
        for (int i = 0; i < length; i++) {
            if (this.mDexs[i] != null) {
                ShowLogs(name, i);
                String slashName = name.replace('.', '/');
                Class<?> clsLoadClass = this.mDexs[i].loadClass(slashName, this);
                if (clsLoadClass != null) {
                    return clsLoadClass;
                }
                try {
                    Class<?> clsFindClass = super.findClass(name);
                    if (clsFindClass != null) {
                        return clsFindClass;
                    }
                } catch (ClassNotFoundException e) {
                }
            } else if (this.mZips[i] != null) {
                String fileName = name.replace('.', '/') + ".class";
                loadFromArchive(this.mZips[i], fileName);
            } else {
                File pathFile = this.mFiles[i];
                if (pathFile.isDirectory()) {
                    String fileName2 = this.mPaths[i] + "/" + name.replace('.', '/') + ".class";
                    loadFromDirectory(fileName2);
                }
            }
        }
        throw new ClassNotFoundException(name + " in loader " + this);
    }

    @Override // dalvik.system.BaseDexClassLoader, java.lang.ClassLoader
    protected URL findResource(String name) {
        URL url = super.findResource(name);
        if (url != null) {
            return url;
        }
        int length = this.mPaths.length;
        for (int i = 0; i < length; i++) {
            File pathFile = this.mFiles[i];
            ZipFile zip = this.mZips[i];
            if (!this.mPaths[i].endsWith(".dex") && zip.getEntry(name) != null) {
                try {
                    return new URL("jar:" + pathFile.toURL() + "!/" + name);
                } catch (MalformedURLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return null;
    }

    private byte[] loadFromDirectory(String path) {
        try {
            RandomAccessFile raf = new RandomAccessFile(path, "r");
            try {
                byte[] fileData = new byte[(int) raf.length()];
                raf.read(fileData);
                raf.close();
                return fileData;
            } catch (IOException e) {
                return null;
            }
        } catch (FileNotFoundException e2) {
            return null;
        }
    }

    private byte[] loadFromArchive(ZipFile zip, String name) {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null) {
            return null;
        }
        try {
            InputStream stream = zip.getInputStream(entry);
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream((int) entry.getSize());
            byte[] buf = new byte[4096];
            while (true) {
                int count = stream.read(buf);
                if (count > 0) {
                    byteStream.write(buf, 0, count);
                } else {
                    stream.close();
                    return byteStream.toByteArray();
                }
            }
        } catch (IOException e) {
            return null;
        }
    }

    private boolean isInArchive(ZipFile zip, String name) {
        return zip.getEntry(name) != null;
    }

    @Override // dalvik.system.BaseDexClassLoader, java.lang.ClassLoader
    public String findLibrary(String libname) {
        try {
            ensureInit();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String fileName = System.mapLibraryName(libname);
        for (int i = 0; i < this.mLibPaths.length; i++) {
            String pathName = this.mLibPaths[i] + fileName;
            File test = new File(pathName);
            if (test.exists()) {
                return pathName;
            }
            String path = super.findLibrary(libname);
            if (path != null) {
                return path;
            }
        }
        return null;
    }

    @Override // dalvik.system.BaseDexClassLoader, java.lang.ClassLoader
    @SuppressLint({"NewApi"})
    protected Package getPackage(String name) {
        Package pack;
        if (name != null && !"".equals(name)) {
            synchronized (this) {
                pack = super.getPackage(name);
                if (pack == null) {
                    pack = definePackage(name, "Unknown", "0.0", "Unknown", "Unknown", "0.0", "Unknown", null);
                }
            }
            return pack;
        }
        return null;
    }

    private static Field findField(Object instance, String name) throws NoSuchFieldException {
        for (Class<?> clazz = instance.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(name);
                if (!field.isAccessible()) {
                    field.setAccessible(true);
                }
                return field;
            } catch (NoSuchFieldException e) {
            }
        }
        throw new NoSuchFieldException("Field " + name + " not found in " + instance.getClass());
    }
}
