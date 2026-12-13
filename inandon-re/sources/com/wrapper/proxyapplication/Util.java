package com.wrapper.proxyapplication;

import android.content.Context;
import android.os.Process;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes.dex */
public class Util {
    public static String CPUABI = null;
    static final int ERROR_EXCEPTION = -2;
    static final int ERROR_FALSE = 0;
    static final int ERROR_FILE_EXIST = 2;
    static final int ERROR_FILE_NOT_FOUND = -1;
    static final int ERROR_FILE_NOT_FOUND_INZIP = -3;
    static final int ERROR_SUCCESS = 1;
    public static String libname;
    public static String simplelibname;
    public static int MAX_DEX_NUM = 300;
    public static String TAG = "Util";
    public static String securename0 = "00O000ll111l.dex";
    public static String securename1 = "00O000ll111l.jar";
    public static String securename2 = "000O00ll111l.dex";
    public static String securename3 = "0000000lllll.dex";
    public static String securename4 = "000000olllll.dex";
    public static String securename5 = "0OO00l111l1l";
    public static String securename6 = "o0oooOO0ooOo.dat";
    public static String securename7 = "exportService.txt";
    public static String securename8 = ".flag00O000ll111l.dex";
    public static String securename9 = ".updateIV.dat";
    public static String versionname = "tosversion";
    public static String securename11 = ".flag00O000ll111l.vdex";
    public static String securename14 = "00O000ll111l.vdex";
    public static String securename15 = "00O000ll111l.odex";
    public static String dexname = "classes.dex";
    public static boolean ifoverwrite = true;

    static {
        CPUABI = null;
        libname = "";
        simplelibname = "";
        int tid = Process.myTid();
        CPUABI = getelffilearch("/proc/" + tid + "/exe");
        String str = CPUABI;
        if (str != "86" && str != "86_64") {
            simplelibname = "shell-super.com.ktv.phone.vod";
            libname = "lib" + simplelibname + ".so";
            return;
        }
        simplelibname = "shellx-super.com.ktv.phone.vod";
        libname = "lib" + simplelibname + ".so";
    }

    public static int readelfarch(String filename) throws IOException {
        int c = ERROR_FALSE;
        RandomAccessFile rf = null;
        try {
            try {
                try {
                    try {
                        rf = new RandomAccessFile(filename, "r");
                        rf.seek(18L);
                        c = rf.read();
                        rf.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                        if (rf != null) {
                            rf.close();
                        }
                        return c;
                    }
                } catch (FileNotFoundException e2) {
                    e2.printStackTrace();
                    if (rf != null) {
                        rf.close();
                    }
                    return c;
                }
            } catch (IOException e3) {
                e3.printStackTrace();
            }
            return c;
        } catch (Throwable th) {
            if (rf != null) {
                try {
                    rf.close();
                } catch (IOException e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }

    public static String getelffilearch(String elffile) throws IOException {
        int archcode = readelfarch(elffile);
        if (archcode == 3) {
            return "86";
        }
        if (archcode == 40) {
            return "armeabi";
        }
        if (archcode == 62) {
            return "86_64";
        }
        if (archcode == 183) {
            return "arm64-v8a";
        }
        return "unknown";
    }

    public static int DeleteFile(String filepath) {
        File tmpfile = new File(filepath);
        if (tmpfile.exists()) {
            if (!tmpfile.delete()) {
                return ERROR_EXCEPTION;
            }
            return ERROR_SUCCESS;
        }
        return ERROR_FILE_NOT_FOUND;
    }

    /* JADX WARN: Code duplicated, block: B:126:0x00c6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:130:0x00cb A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static boolean UnzipFile(ZipFile zf, String filepathinzip, File fileinfiledir) throws IOException {
        BufferedOutputStream Output_fos = null;
        BufferedInputStream bufbr = null;
        try {
            try {
                ZipEntry ze = zf.getEntry(filepathinzip);
                if (ze == null) {
                    try {
                        if (ERROR_FALSE != 0) {
                            try {
                                Output_fos.close();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                        return false;
                                    }
                                }
                            } catch (IOException e2) {
                                e2.printStackTrace();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e3) {
                                        e3.printStackTrace();
                                        return false;
                                    }
                                }
                                return false;
                            }
                        }
                        return false;
                    } catch (Throwable e4) {
                        if (ERROR_FALSE != 0) {
                            try {
                                bufbr.close();
                            } catch (IOException e5) {
                                e5.printStackTrace();
                                return false;
                            }
                        }
                        throw e4;
                    }
                }
                Output_fos = new BufferedOutputStream(new FileOutputStream(fileinfiledir));
                byte[] buf = new byte[65536];
                bufbr = new BufferedInputStream(zf.getInputStream(ze));
                while (true) {
                    int readlen = bufbr.read(buf);
                    if (readlen < 0) {
                        try {
                            try {
                                Output_fos.close();
                                try {
                                    bufbr.close();
                                    return true;
                                } catch (IOException e6) {
                                    e6.printStackTrace();
                                    return false;
                                }
                            } catch (IOException e7) {
                                e7.printStackTrace();
                                try {
                                    bufbr.close();
                                    return false;
                                } catch (IOException e8) {
                                    e8.printStackTrace();
                                    return false;
                                }
                            }
                        } catch (Throwable e9) {
                            try {
                                bufbr.close();
                                throw e9;
                            } catch (IOException e10) {
                                e10.printStackTrace();
                                return false;
                            }
                        }
                    }
                    Output_fos.write(buf, ERROR_FALSE, readlen);
                }
            } catch (Exception e11) {
                e11.printStackTrace();
                try {
                    if (Output_fos != null) {
                        try {
                            Output_fos.close();
                            if (bufbr != null) {
                                try {
                                    bufbr.close();
                                } catch (IOException e12) {
                                    e12.printStackTrace();
                                    return false;
                                }
                            }
                        } catch (IOException e13) {
                            e13.printStackTrace();
                            if (bufbr != null) {
                                try {
                                    bufbr.close();
                                } catch (IOException e14) {
                                    e14.printStackTrace();
                                    return false;
                                }
                            }
                            return false;
                        }
                    }
                    return false;
                } catch (Throwable e15) {
                    if (bufbr != null) {
                        try {
                            bufbr.close();
                        } catch (IOException e16) {
                            e16.printStackTrace();
                            return false;
                        }
                    }
                    throw e15;
                }
            }
        } catch (Throwable th) {
            if (Output_fos != null) {
                try {
                    try {
                        Output_fos.close();
                        if (bufbr != null) {
                            try {
                                bufbr.close();
                            } catch (IOException e17) {
                                e17.printStackTrace();
                                return false;
                            }
                        }
                    } catch (IOException e18) {
                        e18.printStackTrace();
                        if (bufbr != null) {
                            try {
                                bufbr.close();
                            } catch (IOException e19) {
                                e19.printStackTrace();
                                return false;
                            }
                        }
                        return false;
                    }
                } catch (Throwable e20) {
                    if (bufbr != null) {
                        try {
                            bufbr.close();
                        } catch (IOException e21) {
                            e21.printStackTrace();
                            return false;
                        }
                    }
                    throw e20;
                }
            }
            throw th;
        }
        if (Output_fos != null) {
            Output_fos.close();
            if (bufbr != null) {
                bufbr.close();
            }
        }
        throw th;
    }

    public static int Comparetxtinzip(ZipFile apkzf, String filepathinzip, File fileinfiledir) throws IOException {
        BufferedInputStream checkzbr = null;
        BufferedInputStream checkfbr = null;
        ZipEntry cookie_entry = apkzf.getEntry(filepathinzip);
        if (cookie_entry == null) {
            try {
                if (ERROR_FALSE != 0) {
                    try {
                        checkzbr.close();
                        if (ERROR_FALSE != 0) {
                            try {
                                checkfbr.close();
                            } catch (IOException e) {
                                e.printStackTrace();
                                return ERROR_EXCEPTION;
                            }
                        }
                    } catch (IOException e2) {
                        e2.printStackTrace();
                        if (ERROR_FALSE != 0) {
                            try {
                                checkfbr.close();
                            } catch (IOException e3) {
                                e3.printStackTrace();
                                return ERROR_EXCEPTION;
                            }
                        }
                        return ERROR_EXCEPTION;
                    }
                }
                return ERROR_FILE_NOT_FOUND_INZIP;
            } catch (Throwable e4) {
                if (ERROR_FALSE != 0) {
                    try {
                        checkfbr.close();
                    } catch (IOException e5) {
                        e5.printStackTrace();
                        return ERROR_EXCEPTION;
                    }
                }
                throw e4;
            }
        }
        try {
            try {
                byte[] checkzipbuf = new byte[1024];
                byte[] checkfilebuf = new byte[1024];
                checkzbr = new BufferedInputStream(apkzf.getInputStream(cookie_entry));
                int readziplen = checkzbr.read(checkzipbuf);
                String tmpzipstr = new String(checkzipbuf).substring(ERROR_FALSE, readziplen);
                checkfbr = new BufferedInputStream(new FileInputStream(fileinfiledir));
                int readfilelen = checkfbr.read(checkfilebuf);
                String tmpfilestr = new String(checkfilebuf).substring(ERROR_FALSE, readfilelen);
                int result = tmpfilestr.equals(tmpzipstr) ? ERROR_SUCCESS : ERROR_FALSE;
                try {
                    try {
                        checkzbr.close();
                        try {
                            checkfbr.close();
                            return result;
                        } catch (IOException e6) {
                            e6.printStackTrace();
                            return ERROR_EXCEPTION;
                        }
                    } catch (IOException e7) {
                        e7.printStackTrace();
                        try {
                            checkfbr.close();
                            return ERROR_EXCEPTION;
                        } catch (IOException e8) {
                            e8.printStackTrace();
                            return ERROR_EXCEPTION;
                        }
                    }
                } catch (Throwable e9) {
                    try {
                        checkfbr.close();
                        throw e9;
                    } catch (IOException e10) {
                        e10.printStackTrace();
                        return ERROR_EXCEPTION;
                    }
                }
            } catch (Exception e11) {
                e11.printStackTrace();
                if (checkzbr != null) {
                    try {
                        try {
                            checkzbr.close();
                            if (checkfbr != null) {
                                try {
                                    checkfbr.close();
                                } catch (IOException e12) {
                                    e12.printStackTrace();
                                    return ERROR_EXCEPTION;
                                }
                            }
                        } catch (IOException e13) {
                            e13.printStackTrace();
                            if (checkfbr != null) {
                                try {
                                    checkfbr.close();
                                } catch (IOException e14) {
                                    e14.printStackTrace();
                                    return ERROR_EXCEPTION;
                                }
                            }
                            return ERROR_EXCEPTION;
                        }
                    } catch (Throwable e15) {
                        if (checkfbr != null) {
                            try {
                                checkfbr.close();
                            } catch (IOException e16) {
                                e16.printStackTrace();
                                return ERROR_EXCEPTION;
                            }
                        }
                        throw e15;
                    }
                }
                return ERROR_EXCEPTION;
            }
        } catch (Throwable e17) {
            if (checkzbr != null) {
                try {
                    try {
                        checkzbr.close();
                        if (checkfbr != null) {
                            try {
                                checkfbr.close();
                            } catch (IOException e18) {
                                e18.printStackTrace();
                                return ERROR_EXCEPTION;
                            }
                        }
                    } catch (IOException e19) {
                        e19.printStackTrace();
                        if (checkfbr != null) {
                            try {
                                checkfbr.close();
                            } catch (IOException e20) {
                                e20.printStackTrace();
                                return ERROR_EXCEPTION;
                            }
                        }
                        return ERROR_EXCEPTION;
                    }
                } catch (Throwable e21) {
                    if (checkfbr != null) {
                        try {
                            checkfbr.close();
                        } catch (IOException e22) {
                            e22.printStackTrace();
                            return ERROR_EXCEPTION;
                        }
                    }
                    throw e21;
                }
            }
            throw e17;
        }
    }

    public static boolean deleteDir(File file) {
        if (file.isDirectory()) {
            String[] children = file.list();
            for (int i = ERROR_FALSE; i < children.length; i += ERROR_SUCCESS) {
                boolean success = deleteDir(new File(file, children[i]));
                if (!success) {
                    return false;
                }
            }
        }
        if (!file.exists()) {
            return true;
        }
        boolean result = file.delete();
        return result;
    }

    /* JADX WARN: Code duplicated, block: B:442:0x1119  */
    /* JADX WARN: Code duplicated, block: B:444:0x113a  */
    /* JADX WARN: Code duplicated, block: B:445:0x1168  */
    /* JADX WARN: Code duplicated, block: B:446:0x116b  */
    /* JADX WARN: Code duplicated, block: B:449:0x1185  */
    /* JADX WARN: Code duplicated, block: B:451:0x11a3  */
    /* JADX WARN: Code duplicated, block: B:454:0x11e5  */
    /* JADX WARN: Code duplicated, block: B:456:0x1203  */
    /* JADX WARN: Code duplicated, block: B:558:0x1309 A[ORIG_RETURN, RETURN] */
    /* JADX WARN: Code duplicated, block: B:768:0x124a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:786:0x1254 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:797:0x124f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:906:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:907:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:442:0x1119, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:444:0x113a, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:449:0x1185, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:451:0x11a3, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:454:0x11e5, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:456:0x1203, please report this as an issue */
    public static int PrepareSecurefiles(Context ctx, ZipFile apkzf) throws Throwable {
        String firstloadfilepath;
        String backupfilepath;
        ZipFile zipFile;
        String Cookiefileinzip;
        String Cookiefilepath;
        String Appfiledir;
        Throwable th;
        FileChannel file_channel;
        FileLock file_lock;
        RandomAccessFile raf;
        Exception e;
        ZipEntry fileUnzip;
        FileChannel file_channel2;
        FileLock file_lock2;
        ZipEntry fileUnzip2;
        ZipEntry fileUnzip3;
        ZipEntry fileUnzip4;
        String firstloadfilepath2;
        String backupfilepath2;
        String Cookiefilepath2;
        String str;
        int deleteodexresult;
        String Cookiefilepath3;
        String Cookiefileinzip2;
        String Libnameinapk;
        int deletejarresult;
        String Appfiledir2;
        String Cookiefilepath4;
        String Cookiefileinzip3;
        String backupfilepath3;
        String str2;
        String str3;
        int deleteodexresult2;
        String Appfiledir3;
        FileChannel file_channel3 = null;
        FileLock file_lock3 = null;
        RandomAccessFile raf2 = null;
        String Appfiledir4 = ctx.getFilesDir().getAbsolutePath() + "/prodexdir";
        File Appprofiledir = new File(Appfiledir4);
        if (!Appprofiledir.isDirectory()) {
            Appprofiledir.mkdir();
        }
        String backupfilepath4 = Appfiledir4 + "/" + versionname;
        String backupfilepath5 = Appfiledir4 + "/backUp";
        String firstloadfilepath3 = Appfiledir4 + "/firstLoad";
        StringBuilder sb = new StringBuilder();
        String str4 = "assets/";
        sb.append("assets/");
        sb.append(versionname);
        String Cookiefileinzip4 = sb.toString();
        String Libnameinapk2 = "t" + CPUABI;
        try {
            try {
                raf2 = new RandomAccessFile(backupfilepath4, "rw");
                try {
                    file_channel3 = raf2.getChannel();
                    try {
                        file_lock3 = file_channel3.lock();
                        try {
                            File Cookiefile = new File(backupfilepath4);
                            try {
                                if (Cookiefile.length() != 0) {
                                    try {
                                        int compareResult = Comparetxtinzip(apkzf, Cookiefileinzip4, Cookiefile);
                                        if (compareResult == ERROR_SUCCESS) {
                                            try {
                                                StringBuilder sb2 = new StringBuilder();
                                                sb2.append("assets/");
                                                try {
                                                    sb2.append(securename5);
                                                    String string = sb2.toString();
                                                    firstloadfilepath2 = firstloadfilepath3;
                                                    try {
                                                        StringBuilder sb3 = new StringBuilder();
                                                        sb3.append(Appfiledir4);
                                                        sb3.append("/");
                                                        backupfilepath2 = backupfilepath5;
                                                        try {
                                                            sb3.append(securename5);
                                                            if (checkCopiedFileCrc(apkzf, string, new File(sb3.toString()))) {
                                                                if (checkCopiedFileCrc(apkzf, "assets/" + securename6, new File(Appfiledir4 + "/" + securename6))) {
                                                                    ZipEntry fileUnzip5 = apkzf.getEntry("assets/" + Libnameinapk2);
                                                                    if (fileUnzip5 != null) {
                                                                        Cookiefilepath2 = backupfilepath4;
                                                                        if (!isFileValid(Appfiledir4 + "/" + libname, fileUnzip5.getSize())) {
                                                                            UnzipFile(apkzf, "assets/" + Libnameinapk2, new File(Appfiledir4 + "/" + libname));
                                                                        }
                                                                    } else {
                                                                        Cookiefilepath2 = backupfilepath4;
                                                                    }
                                                                    ZipEntry fileUnzip6 = apkzf.getEntry("assets/" + Libnameinapk2);
                                                                    if (fileUnzip6 != null) {
                                                                        if (!isFileValid(Appfiledir4 + "/" + securename6, fileUnzip6.getSize())) {
                                                                            UnzipFile(apkzf, "assets/" + securename6, new File(Appfiledir4 + "/" + securename6));
                                                                        }
                                                                    }
                                                                    ZipEntry fileUnzip7 = apkzf.getEntry("assets/" + Libnameinapk2);
                                                                    if (fileUnzip7 != null) {
                                                                        if (!isFileValid(Appfiledir4 + "/" + securename7, fileUnzip7.getSize())) {
                                                                            UnzipFile(apkzf, "assets/" + securename7, new File(Appfiledir4 + "/" + securename7));
                                                                        }
                                                                    }
                                                                    ZipEntry fileUnzip8 = apkzf.getEntry(Cookiefileinzip4);
                                                                    if (fileUnzip8 != null) {
                                                                        String Cookiefilepath5 = Cookiefilepath2;
                                                                        if (!isFileValid(Cookiefilepath5, fileUnzip8.getSize())) {
                                                                            UnzipFile(apkzf, Cookiefileinzip4, new File(Cookiefilepath5));
                                                                        }
                                                                    }
                                                                    if (file_lock3 == null) {
                                                                        return ERROR_FILE_EXIST;
                                                                    }
                                                                    try {
                                                                        try {
                                                                            file_lock3.release();
                                                                            try {
                                                                                if (file_channel3 == null) {
                                                                                    return ERROR_FILE_EXIST;
                                                                                }
                                                                                try {
                                                                                    file_channel3.close();
                                                                                    try {
                                                                                        raf2.close();
                                                                                        return ERROR_FILE_EXIST;
                                                                                    } catch (IOException e2) {
                                                                                        e2.printStackTrace();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    }
                                                                                } catch (IOException e3) {
                                                                                    e3.printStackTrace();
                                                                                    try {
                                                                                        raf2.close();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    } catch (IOException e4) {
                                                                                        e4.printStackTrace();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    }
                                                                                }
                                                                            } catch (Throwable th2) {
                                                                                try {
                                                                                    raf2.close();
                                                                                    throw th2;
                                                                                } catch (IOException e5) {
                                                                                    e5.printStackTrace();
                                                                                    return ERROR_FILE_NOT_FOUND;
                                                                                }
                                                                            }
                                                                        } catch (IOException e6) {
                                                                            e6.printStackTrace();
                                                                            if (file_channel3 == null) {
                                                                                return ERROR_FILE_NOT_FOUND;
                                                                            }
                                                                            try {
                                                                                try {
                                                                                    file_channel3.close();
                                                                                    try {
                                                                                        raf2.close();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    } catch (IOException e7) {
                                                                                        e7.printStackTrace();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    }
                                                                                } catch (IOException e8) {
                                                                                    e8.printStackTrace();
                                                                                    try {
                                                                                        raf2.close();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    } catch (IOException e9) {
                                                                                        e9.printStackTrace();
                                                                                        return ERROR_FILE_NOT_FOUND;
                                                                                    }
                                                                                }
                                                                            } catch (Throwable th3) {
                                                                                try {
                                                                                    raf2.close();
                                                                                    throw th3;
                                                                                } catch (IOException e10) {
                                                                                    e10.printStackTrace();
                                                                                    return ERROR_FILE_NOT_FOUND;
                                                                                }
                                                                            }
                                                                        }
                                                                    } catch (Throwable e11) {
                                                                        if (file_channel3 == null) {
                                                                            throw e11;
                                                                        }
                                                                        try {
                                                                            try {
                                                                                file_channel3.close();
                                                                                try {
                                                                                    raf2.close();
                                                                                    throw e11;
                                                                                } catch (IOException e12) {
                                                                                    e12.printStackTrace();
                                                                                    return ERROR_FILE_NOT_FOUND;
                                                                                }
                                                                            } catch (IOException e13) {
                                                                                e13.printStackTrace();
                                                                                try {
                                                                                    raf2.close();
                                                                                    return ERROR_FILE_NOT_FOUND;
                                                                                } catch (IOException e14) {
                                                                                    e14.printStackTrace();
                                                                                    return ERROR_FILE_NOT_FOUND;
                                                                                }
                                                                            }
                                                                        } catch (Throwable th4) {
                                                                            try {
                                                                                raf2.close();
                                                                                throw th4;
                                                                            } catch (IOException e15) {
                                                                                e15.printStackTrace();
                                                                                return ERROR_FILE_NOT_FOUND;
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        } catch (Exception e16) {
                                                            zipFile = apkzf;
                                                            firstloadfilepath = Cookiefileinzip4;
                                                            backupfilepath = "assets/";
                                                            e = e16;
                                                            Cookiefileinzip = backupfilepath4;
                                                            Cookiefilepath = Appfiledir4;
                                                            Appfiledir = Libnameinapk2;
                                                        } catch (Throwable th5) {
                                                            zipFile = apkzf;
                                                            file_channel = file_channel3;
                                                            file_lock = file_lock3;
                                                            raf = raf2;
                                                            firstloadfilepath = Cookiefileinzip4;
                                                            backupfilepath = "assets/";
                                                            th = th5;
                                                            Cookiefileinzip = backupfilepath4;
                                                            Cookiefilepath = Appfiledir4;
                                                            Appfiledir = Libnameinapk2;
                                                        }
                                                    } catch (Exception e17) {
                                                        zipFile = apkzf;
                                                        firstloadfilepath = Cookiefileinzip4;
                                                        backupfilepath = "assets/";
                                                        e = e17;
                                                        Cookiefileinzip = backupfilepath4;
                                                        Cookiefilepath = Appfiledir4;
                                                        Appfiledir = Libnameinapk2;
                                                    } catch (Throwable th6) {
                                                        zipFile = apkzf;
                                                        file_channel = file_channel3;
                                                        file_lock = file_lock3;
                                                        raf = raf2;
                                                        firstloadfilepath = Cookiefileinzip4;
                                                        backupfilepath = "assets/";
                                                        th = th6;
                                                        Cookiefileinzip = backupfilepath4;
                                                        Cookiefilepath = Appfiledir4;
                                                        Appfiledir = Libnameinapk2;
                                                    }
                                                } catch (Exception e18) {
                                                    zipFile = apkzf;
                                                    firstloadfilepath = Cookiefileinzip4;
                                                    backupfilepath = "assets/";
                                                    e = e18;
                                                    Cookiefileinzip = backupfilepath4;
                                                    Cookiefilepath = Appfiledir4;
                                                    Appfiledir = Libnameinapk2;
                                                } catch (Throwable th7) {
                                                    zipFile = apkzf;
                                                    file_channel = file_channel3;
                                                    file_lock = file_lock3;
                                                    raf = raf2;
                                                    firstloadfilepath = Cookiefileinzip4;
                                                    backupfilepath = "assets/";
                                                    th = th7;
                                                    Cookiefileinzip = backupfilepath4;
                                                    Cookiefilepath = Appfiledir4;
                                                    Appfiledir = Libnameinapk2;
                                                }
                                            } catch (Exception e19) {
                                                zipFile = apkzf;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                e = e19;
                                                Cookiefileinzip = backupfilepath4;
                                                Cookiefilepath = Appfiledir4;
                                                Appfiledir = Libnameinapk2;
                                            } catch (Throwable th8) {
                                                zipFile = apkzf;
                                                file_channel = file_channel3;
                                                file_lock = file_lock3;
                                                raf = raf2;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                th = th8;
                                                Cookiefileinzip = backupfilepath4;
                                                Cookiefilepath = Appfiledir4;
                                                Appfiledir = Libnameinapk2;
                                            }
                                        } else {
                                            backupfilepath2 = backupfilepath5;
                                            firstloadfilepath2 = firstloadfilepath3;
                                        }
                                        if (compareResult == ERROR_FILE_NOT_FOUND || compareResult == ERROR_FILE_NOT_FOUND_INZIP) {
                                            try {
                                                Process.killProcess(Process.myPid());
                                                System.exit(ERROR_FALSE);
                                            } catch (Exception e20) {
                                                zipFile = apkzf;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk2;
                                                e = e20;
                                                Cookiefileinzip = backupfilepath4;
                                            } catch (Throwable th9) {
                                                zipFile = apkzf;
                                                file_channel = file_channel3;
                                                file_lock = file_lock3;
                                                raf = raf2;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk2;
                                                th = th9;
                                                Cookiefileinzip = backupfilepath4;
                                            }
                                        }
                                    } catch (Exception e21) {
                                        zipFile = apkzf;
                                        firstloadfilepath = Cookiefileinzip4;
                                        backupfilepath = "assets/";
                                        e = e21;
                                        Cookiefileinzip = backupfilepath4;
                                        Cookiefilepath = Appfiledir4;
                                        Appfiledir = Libnameinapk2;
                                    } catch (Throwable th10) {
                                        zipFile = apkzf;
                                        file_channel = file_channel3;
                                        file_lock = file_lock3;
                                        raf = raf2;
                                        firstloadfilepath = Cookiefileinzip4;
                                        backupfilepath = "assets/";
                                        th = th10;
                                        Cookiefileinzip = backupfilepath4;
                                        Cookiefilepath = Appfiledir4;
                                        Appfiledir = Libnameinapk2;
                                    }
                                    ZipEntry fileUnzip9 = zipFile.getEntry(backupfilepath + Appfiledir);
                                    if (fileUnzip9 != null) {
                                        if (!isFileValid(Cookiefilepath + "/" + libname, fileUnzip9.getSize())) {
                                            UnzipFile(zipFile, backupfilepath + Appfiledir, new File(Cookiefilepath + "/" + libname));
                                        }
                                    }
                                    ZipEntry fileUnzip10 = zipFile.getEntry(backupfilepath + Appfiledir);
                                    if (fileUnzip10 != null) {
                                        if (!isFileValid(Cookiefilepath + "/" + securename6, fileUnzip10.getSize())) {
                                            UnzipFile(zipFile, backupfilepath + securename6, new File(Cookiefilepath + "/" + securename6));
                                        }
                                    }
                                    ZipEntry fileUnzip11 = zipFile.getEntry(backupfilepath + Appfiledir);
                                    if (fileUnzip11 != null) {
                                        if (!isFileValid(Cookiefilepath + "/" + securename7, fileUnzip11.getSize())) {
                                            UnzipFile(zipFile, backupfilepath + securename7, new File(Cookiefilepath + "/" + securename7));
                                        }
                                    }
                                    ZipEntry fileUnzip12 = zipFile.getEntry(firstloadfilepath);
                                    if (fileUnzip12 != null && !isFileValid(Cookiefileinzip, fileUnzip12.getSize())) {
                                        UnzipFile(zipFile, firstloadfilepath, new File(Cookiefileinzip));
                                    }
                                    try {
                                        if (file_lock == null) {
                                            throw th;
                                        }
                                        try {
                                            file_lock.release();
                                            try {
                                                if (file_channel == null) {
                                                    throw th;
                                                }
                                                try {
                                                    file_channel.close();
                                                    if (raf == null) {
                                                        throw th;
                                                    }
                                                    try {
                                                        raf.close();
                                                        throw th;
                                                    } catch (IOException e22) {
                                                        e22.printStackTrace();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                } catch (IOException e23) {
                                                    e23.printStackTrace();
                                                    if (raf == null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    try {
                                                        raf.close();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    } catch (IOException e24) {
                                                        e24.printStackTrace();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                }
                                            } catch (Throwable e25) {
                                                if (raf == null) {
                                                    throw e25;
                                                }
                                                try {
                                                    raf.close();
                                                    throw e25;
                                                } catch (IOException e26) {
                                                    e26.printStackTrace();
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                            }
                                        } catch (IOException e27) {
                                            e27.printStackTrace();
                                            if (file_channel == null) {
                                                return ERROR_FILE_NOT_FOUND;
                                            }
                                            try {
                                                try {
                                                    file_channel.close();
                                                    if (raf == null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    try {
                                                        raf.close();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    } catch (IOException e28) {
                                                        e28.printStackTrace();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                } catch (IOException e29) {
                                                    e29.printStackTrace();
                                                    if (raf == null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    try {
                                                        raf.close();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    } catch (IOException e30) {
                                                        e30.printStackTrace();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                }
                                            } catch (Throwable e31) {
                                                if (raf == null) {
                                                    throw e31;
                                                }
                                                try {
                                                    raf.close();
                                                    throw e31;
                                                } catch (IOException e32) {
                                                    e32.printStackTrace();
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                            }
                                        }
                                    } catch (Throwable th11) {
                                        if (file_channel == null) {
                                            throw th11;
                                        }
                                        try {
                                            try {
                                                file_channel.close();
                                                if (raf == null) {
                                                    throw th11;
                                                }
                                                try {
                                                    raf.close();
                                                    throw th11;
                                                } catch (IOException e33) {
                                                    e33.printStackTrace();
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                            } catch (IOException e34) {
                                                e34.printStackTrace();
                                                if (raf == null) {
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                                try {
                                                    raf.close();
                                                    return ERROR_FILE_NOT_FOUND;
                                                } catch (IOException e35) {
                                                    e35.printStackTrace();
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                            }
                                        } catch (Throwable e36) {
                                            if (raf == null) {
                                                throw e36;
                                            }
                                            try {
                                                raf.close();
                                                throw e36;
                                            } catch (IOException e37) {
                                                e37.printStackTrace();
                                                return ERROR_FILE_NOT_FOUND;
                                            }
                                        }
                                    }
                                }
                                backupfilepath2 = backupfilepath5;
                                firstloadfilepath2 = firstloadfilepath3;
                                backupfilepath4 = backupfilepath4;
                                try {
                                    DeleteFile(Appfiledir4 + "/" + libname);
                                    DeleteFile(Appfiledir4 + "/" + securename6);
                                    int deletedexresult = ERROR_FILE_NOT_FOUND;
                                    int deletejarresult2 = ERROR_FILE_NOT_FOUND;
                                    int deleteodexresult3 = ERROR_FILE_NOT_FOUND;
                                    int deleteflagresult = ERROR_FILE_NOT_FOUND;
                                    int file_count = ERROR_FALSE;
                                    while (true) {
                                        int deletedexresult2 = deletedexresult;
                                        int deletedexresult3 = MAX_DEX_NUM;
                                        int deletejarresult3 = deletejarresult2;
                                        str = "/odexdir/";
                                        deleteodexresult = deleteodexresult3;
                                        raf = raf2;
                                        file_channel = file_channel3;
                                        if (file_count >= deletedexresult3) {
                                            file_lock = file_lock3;
                                            Cookiefilepath3 = backupfilepath4;
                                            Cookiefileinzip2 = Cookiefileinzip4;
                                            Libnameinapk = Libnameinapk2;
                                            deletedexresult = deletedexresult2;
                                            deletejarresult = deletejarresult3;
                                            break;
                                        }
                                        try {
                                            StringBuilder sb4 = new StringBuilder();
                                            sb4.append(Appfiledir4);
                                            sb4.append("/");
                                            file_lock = file_lock3;
                                            try {
                                                Libnameinapk = Libnameinapk2;
                                                try {
                                                    sb4.append(CreatenewFileName(securename0, ".", "_" + file_count));
                                                    deletedexresult = DeleteFile(sb4.toString());
                                                    StringBuilder sb5 = new StringBuilder();
                                                    sb5.append(Appfiledir4);
                                                    sb5.append("/");
                                                    Cookiefileinzip2 = Cookiefileinzip4;
                                                    try {
                                                        sb5.append(CreatenewFileName(securename1, ".", "_" + file_count));
                                                        deletejarresult = DeleteFile(sb5.toString());
                                                        StringBuilder sb6 = new StringBuilder();
                                                        sb6.append(Appfiledir4);
                                                        sb6.append("/odexdir/");
                                                        Cookiefilepath3 = backupfilepath4;
                                                        try {
                                                            sb6.append(CreatenewFileName(securename0, ".", "_" + file_count));
                                                            int deleteodexresult4 = DeleteFile(sb6.toString());
                                                            StringBuilder sb7 = new StringBuilder();
                                                            sb7.append(Appfiledir4);
                                                            sb7.append("/odexdir/");
                                                            sb7.append(CreatenewFileName(securename8, ".", "_" + file_count));
                                                            int deleteflagresult2 = DeleteFile(sb7.toString());
                                                            StringBuilder sb8 = new StringBuilder();
                                                            sb8.append(Appfiledir4);
                                                            sb8.append("/oat/arm/");
                                                            sb8.append(CreatenewFileName(securename11, ".", "_" + file_count));
                                                            DeleteFile(sb8.toString());
                                                            StringBuilder sb9 = new StringBuilder();
                                                            sb9.append(Appfiledir4);
                                                            sb9.append("/oat/arm64/");
                                                            sb9.append(CreatenewFileName(securename11, ".", "_" + file_count));
                                                            DeleteFile(sb9.toString());
                                                            StringBuilder sb10 = new StringBuilder();
                                                            sb10.append(Appfiledir4);
                                                            sb10.append("/oat/arm/");
                                                            sb10.append(CreatenewFileName(securename14, ".", "_" + file_count));
                                                            DeleteFile(sb10.toString());
                                                            StringBuilder sb11 = new StringBuilder();
                                                            sb11.append(Appfiledir4);
                                                            sb11.append("/oat/arm/");
                                                            sb11.append(CreatenewFileName(securename15, ".", "_" + file_count));
                                                            DeleteFile(sb11.toString());
                                                            StringBuilder sb12 = new StringBuilder();
                                                            sb12.append(Appfiledir4);
                                                            sb12.append("/oat/arm64/");
                                                            sb12.append(CreatenewFileName(securename14, ".", "_" + file_count));
                                                            DeleteFile(sb12.toString());
                                                            StringBuilder sb13 = new StringBuilder();
                                                            sb13.append(Appfiledir4);
                                                            sb13.append("/oat/arm64/");
                                                            sb13.append(CreatenewFileName(securename15, ".", "_" + file_count));
                                                            DeleteFile(sb13.toString());
                                                            if (ERROR_FILE_NOT_FOUND == deletedexresult && ERROR_FILE_NOT_FOUND == deletejarresult && ERROR_FILE_NOT_FOUND == deleteodexresult4) {
                                                                deleteodexresult = deleteodexresult4;
                                                                break;
                                                            }
                                                            if (ERROR_EXCEPTION == deletedexresult || ERROR_EXCEPTION == deletejarresult || ERROR_EXCEPTION == deleteodexresult4) {
                                                                Process.killProcess(Process.myPid());
                                                                System.exit(ERROR_FALSE);
                                                            }
                                                            file_count += ERROR_SUCCESS;
                                                            deletejarresult2 = deletejarresult;
                                                            deleteodexresult3 = deleteodexresult4;
                                                            deleteflagresult = deleteflagresult2;
                                                            raf2 = raf;
                                                            file_channel3 = file_channel;
                                                            file_lock3 = file_lock;
                                                            Libnameinapk2 = Libnameinapk;
                                                            Cookiefileinzip4 = Cookiefileinzip2;
                                                            backupfilepath4 = Cookiefilepath3;
                                                        } catch (Exception e38) {
                                                            zipFile = apkzf;
                                                            Cookiefilepath = Appfiledir4;
                                                            backupfilepath = "assets/";
                                                            raf2 = raf;
                                                            file_channel3 = file_channel;
                                                            file_lock3 = file_lock;
                                                            Appfiledir = Libnameinapk;
                                                            firstloadfilepath = Cookiefileinzip2;
                                                            Cookiefileinzip = Cookiefilepath3;
                                                            e = e38;
                                                        } catch (Throwable th12) {
                                                            zipFile = apkzf;
                                                            Cookiefilepath = Appfiledir4;
                                                            backupfilepath = "assets/";
                                                            Appfiledir = Libnameinapk;
                                                            firstloadfilepath = Cookiefileinzip2;
                                                            Cookiefileinzip = Cookiefilepath3;
                                                            th = th12;
                                                        }
                                                    } catch (Exception e39) {
                                                        zipFile = apkzf;
                                                        Cookiefilepath = Appfiledir4;
                                                        Cookiefileinzip = backupfilepath4;
                                                        backupfilepath = "assets/";
                                                        raf2 = raf;
                                                        file_channel3 = file_channel;
                                                        file_lock3 = file_lock;
                                                        Appfiledir = Libnameinapk;
                                                        firstloadfilepath = Cookiefileinzip2;
                                                        e = e39;
                                                    } catch (Throwable th13) {
                                                        zipFile = apkzf;
                                                        Cookiefilepath = Appfiledir4;
                                                        Cookiefileinzip = backupfilepath4;
                                                        backupfilepath = "assets/";
                                                        Appfiledir = Libnameinapk;
                                                        firstloadfilepath = Cookiefileinzip2;
                                                        th = th13;
                                                    }
                                                } catch (Exception e40) {
                                                    zipFile = apkzf;
                                                    Cookiefilepath = Appfiledir4;
                                                    firstloadfilepath = Cookiefileinzip4;
                                                    backupfilepath = "assets/";
                                                    raf2 = raf;
                                                    file_channel3 = file_channel;
                                                    file_lock3 = file_lock;
                                                    Appfiledir = Libnameinapk;
                                                    e = e40;
                                                    Cookiefileinzip = backupfilepath4;
                                                } catch (Throwable th14) {
                                                    zipFile = apkzf;
                                                    Cookiefilepath = Appfiledir4;
                                                    firstloadfilepath = Cookiefileinzip4;
                                                    backupfilepath = "assets/";
                                                    Appfiledir = Libnameinapk;
                                                    th = th14;
                                                    Cookiefileinzip = backupfilepath4;
                                                }
                                            } catch (Exception e41) {
                                                zipFile = apkzf;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk2;
                                                raf2 = raf;
                                                file_channel3 = file_channel;
                                                file_lock3 = file_lock;
                                                e = e41;
                                                Cookiefileinzip = backupfilepath4;
                                            } catch (Throwable th15) {
                                                zipFile = apkzf;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip4;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk2;
                                                th = th15;
                                                Cookiefileinzip = backupfilepath4;
                                            }
                                        } catch (Exception e42) {
                                            zipFile = apkzf;
                                            Cookiefilepath = Appfiledir4;
                                            firstloadfilepath = Cookiefileinzip4;
                                            backupfilepath = "assets/";
                                            Appfiledir = Libnameinapk2;
                                            raf2 = raf;
                                            file_channel3 = file_channel;
                                            e = e42;
                                            Cookiefileinzip = backupfilepath4;
                                        } catch (Throwable th16) {
                                            file_lock = file_lock3;
                                            zipFile = apkzf;
                                            Cookiefilepath = Appfiledir4;
                                            firstloadfilepath = Cookiefileinzip4;
                                            backupfilepath = "assets/";
                                            Appfiledir = Libnameinapk2;
                                            th = th16;
                                            Cookiefileinzip = backupfilepath4;
                                        }
                                        try {
                                            e.printStackTrace();
                                            fileUnzip = zipFile.getEntry(backupfilepath + Appfiledir);
                                            if (fileUnzip != null) {
                                                file_channel2 = file_channel3;
                                                file_lock2 = file_lock3;
                                                if (!isFileValid(Cookiefilepath + "/" + libname, fileUnzip.getSize())) {
                                                    UnzipFile(zipFile, backupfilepath + Appfiledir, new File(Cookiefilepath + "/" + libname));
                                                }
                                            } else {
                                                file_channel2 = file_channel3;
                                                file_lock2 = file_lock3;
                                            }
                                            fileUnzip2 = zipFile.getEntry(backupfilepath + Appfiledir);
                                            if (fileUnzip2 != null) {
                                                if (!isFileValid(Cookiefilepath + "/" + securename6, fileUnzip2.getSize())) {
                                                    UnzipFile(zipFile, backupfilepath + securename6, new File(Cookiefilepath + "/" + securename6));
                                                }
                                            }
                                            fileUnzip3 = zipFile.getEntry(backupfilepath + Appfiledir);
                                            if (fileUnzip3 != null) {
                                                if (!isFileValid(Cookiefilepath + "/" + securename7, fileUnzip3.getSize())) {
                                                    UnzipFile(zipFile, backupfilepath + securename7, new File(Cookiefilepath + "/" + securename7));
                                                }
                                            }
                                            fileUnzip4 = zipFile.getEntry(firstloadfilepath);
                                            if (fileUnzip4 != null && !isFileValid(Cookiefileinzip, fileUnzip4.getSize())) {
                                                UnzipFile(zipFile, firstloadfilepath, new File(Cookiefileinzip));
                                            }
                                            try {
                                                if (file_lock2 != null) {
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                                try {
                                                    file_lock2.release();
                                                    try {
                                                        if (file_channel2 != null) {
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                        try {
                                                            file_channel2.close();
                                                            if (raf2 != null) {
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                            try {
                                                                raf2.close();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            } catch (IOException e43) {
                                                                e43.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        } catch (IOException e44) {
                                                            e44.printStackTrace();
                                                            if (raf2 == null) {
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                            try {
                                                                raf2.close();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            } catch (IOException e45) {
                                                                e45.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        }
                                                    } catch (Throwable e46) {
                                                        if (raf2 == null) {
                                                            throw e46;
                                                        }
                                                        try {
                                                            raf2.close();
                                                            throw e46;
                                                        } catch (IOException e47) {
                                                            e47.printStackTrace();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                    }
                                                } catch (IOException e48) {
                                                    e48.printStackTrace();
                                                    try {
                                                        if (file_channel2 == null) {
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                        try {
                                                            file_channel2.close();
                                                            if (raf2 == null) {
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                            try {
                                                                raf2.close();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            } catch (IOException e49) {
                                                                e49.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        } catch (IOException e50) {
                                                            e50.printStackTrace();
                                                            if (raf2 == null) {
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                            try {
                                                                raf2.close();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            } catch (IOException e51) {
                                                                e51.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        }
                                                    } catch (Throwable e52) {
                                                        if (raf2 == null) {
                                                            throw e52;
                                                        }
                                                        try {
                                                            raf2.close();
                                                            throw e52;
                                                        } catch (IOException e53) {
                                                            e53.printStackTrace();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                    }
                                                }
                                            } catch (Throwable th17) {
                                                if (file_channel2 == null) {
                                                    throw th17;
                                                }
                                                try {
                                                    try {
                                                        file_channel2.close();
                                                        if (raf2 == null) {
                                                            throw th17;
                                                        }
                                                        try {
                                                            raf2.close();
                                                            throw th17;
                                                        } catch (IOException e54) {
                                                            e54.printStackTrace();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                    } catch (IOException e55) {
                                                        e55.printStackTrace();
                                                        if (raf2 == null) {
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                        try {
                                                            raf2.close();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        } catch (IOException e56) {
                                                            e56.printStackTrace();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                    }
                                                } catch (Throwable e57) {
                                                    if (raf2 == null) {
                                                        throw e57;
                                                    }
                                                    try {
                                                        raf2.close();
                                                        throw e57;
                                                    } catch (IOException e58) {
                                                        e58.printStackTrace();
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                }
                                            }
                                        } catch (Throwable th18) {
                                            th = th18;
                                            raf = raf2;
                                            file_lock = file_lock3;
                                            file_channel = file_channel3;
                                        }
                                    }
                                    try {
                                        DeleteFile(Appfiledir4 + "/" + securename9);
                                        DeleteFile(Appfiledir4 + "/" + securename5);
                                        StringBuilder sb14 = new StringBuilder();
                                        sb14.append("assets/");
                                        sb14.append(securename5);
                                        UnzipFile(apkzf, sb14.toString(), new File(Appfiledir4 + "/" + securename5));
                                        StringBuilder sb15 = new StringBuilder();
                                        sb15.append("assets/");
                                        sb15.append(libname);
                                        UnzipFile(apkzf, sb15.toString(), new File(Appfiledir4 + "/" + libname));
                                        StringBuilder sb16 = new StringBuilder();
                                        sb16.append("assets/");
                                        sb16.append(securename6);
                                        UnzipFile(apkzf, sb16.toString(), new File(Appfiledir4 + "/" + securename6));
                                        StringBuilder sb17 = new StringBuilder();
                                        sb17.append("assets/");
                                        sb17.append(securename7);
                                        UnzipFile(apkzf, sb17.toString(), new File(Appfiledir4 + "/" + securename7));
                                        String Cookiefilepath6 = Cookiefilepath3;
                                        try {
                                            String Cookiefileinzip5 = Cookiefileinzip2;
                                            try {
                                                UnzipFile(apkzf, Cookiefileinzip5, new File(Cookiefilepath6));
                                                int file_count2 = ERROR_FALSE;
                                                while (true) {
                                                    if (file_count2 >= file_count) {
                                                        Appfiledir2 = Appfiledir4;
                                                        Cookiefilepath4 = Cookiefilepath6;
                                                        Cookiefileinzip3 = Cookiefileinzip5;
                                                        backupfilepath3 = backupfilepath2;
                                                        str2 = str;
                                                        str3 = str4;
                                                        deleteodexresult2 = deleteodexresult;
                                                        break;
                                                    }
                                                    try {
                                                        StringBuilder sb18 = new StringBuilder();
                                                        backupfilepath3 = backupfilepath2;
                                                        try {
                                                            sb18.append(backupfilepath3);
                                                            sb18.append("/");
                                                            Cookiefilepath4 = Cookiefilepath6;
                                                            try {
                                                                sb18.append(CreatenewFileName(securename0, ".", "_" + file_count2));
                                                                int deletedexresult4 = DeleteFile(sb18.toString());
                                                                StringBuilder sb19 = new StringBuilder();
                                                                sb19.append(backupfilepath3);
                                                                sb19.append("/");
                                                                Cookiefileinzip3 = Cookiefileinzip5;
                                                                try {
                                                                    sb19.append(CreatenewFileName(securename1, ".", "_" + file_count2));
                                                                    int deletejarresult4 = DeleteFile(sb19.toString());
                                                                    StringBuilder sb20 = new StringBuilder();
                                                                    sb20.append(backupfilepath3);
                                                                    str2 = str;
                                                                    sb20.append(str2);
                                                                    Appfiledir2 = Appfiledir4;
                                                                    try {
                                                                        sb20.append(CreatenewFileName(securename0, ".", "_" + file_count2));
                                                                        deleteodexresult2 = DeleteFile(sb20.toString());
                                                                        StringBuilder sb21 = new StringBuilder();
                                                                        sb21.append(backupfilepath3);
                                                                        sb21.append(str2);
                                                                        str3 = str4;
                                                                        try {
                                                                            sb21.append(CreatenewFileName(securename8, ".", "_" + file_count2));
                                                                            DeleteFile(sb21.toString());
                                                                            StringBuilder sb22 = new StringBuilder();
                                                                            sb22.append(backupfilepath3);
                                                                            sb22.append("/oat/arm/");
                                                                            sb22.append(CreatenewFileName(securename11, ".", "_" + file_count2));
                                                                            DeleteFile(sb22.toString());
                                                                            StringBuilder sb23 = new StringBuilder();
                                                                            sb23.append(backupfilepath3);
                                                                            sb23.append("/oat/arm64/");
                                                                            sb23.append(CreatenewFileName(securename11, ".", "_" + file_count2));
                                                                            DeleteFile(sb23.toString());
                                                                            StringBuilder sb24 = new StringBuilder();
                                                                            sb24.append(backupfilepath3);
                                                                            sb24.append("/oat/arm/");
                                                                            sb24.append(CreatenewFileName(securename14, ".", "_" + file_count2));
                                                                            DeleteFile(sb24.toString());
                                                                            StringBuilder sb25 = new StringBuilder();
                                                                            sb25.append(backupfilepath3);
                                                                            sb25.append("/oat/arm/");
                                                                            sb25.append(CreatenewFileName(securename15, ".", "_" + file_count2));
                                                                            DeleteFile(sb25.toString());
                                                                            StringBuilder sb26 = new StringBuilder();
                                                                            sb26.append(backupfilepath3);
                                                                            sb26.append("/oat/arm64/");
                                                                            sb26.append(CreatenewFileName(securename14, ".", "_" + file_count2));
                                                                            DeleteFile(sb26.toString());
                                                                            StringBuilder sb27 = new StringBuilder();
                                                                            sb27.append(backupfilepath3);
                                                                            sb27.append("/oat/arm64/");
                                                                            sb27.append(CreatenewFileName(securename15, ".", "_" + file_count2));
                                                                            DeleteFile(sb27.toString());
                                                                            if (ERROR_FILE_NOT_FOUND == deletedexresult4 && ERROR_FILE_NOT_FOUND == deletejarresult4 && ERROR_FILE_NOT_FOUND == deleteodexresult2) {
                                                                                break;
                                                                            }
                                                                            if (ERROR_EXCEPTION == deletedexresult4 || ERROR_EXCEPTION == deletejarresult4 || ERROR_EXCEPTION == deleteodexresult2) {
                                                                                Process.killProcess(Process.myPid());
                                                                                System.exit(ERROR_FALSE);
                                                                            }
                                                                            file_count2 += ERROR_SUCCESS;
                                                                            deleteodexresult = deleteodexresult2;
                                                                            backupfilepath2 = backupfilepath3;
                                                                            deletedexresult = deletedexresult4;
                                                                            deletejarresult = deletejarresult4;
                                                                            Appfiledir4 = Appfiledir2;
                                                                            Cookiefileinzip5 = Cookiefileinzip3;
                                                                            Cookiefilepath6 = Cookiefilepath4;
                                                                            str4 = str3;
                                                                            str = str2;
                                                                        } catch (Exception e59) {
                                                                            zipFile = apkzf;
                                                                            e = e59;
                                                                            Cookiefilepath = Appfiledir2;
                                                                            raf2 = raf;
                                                                            file_channel3 = file_channel;
                                                                            file_lock3 = file_lock;
                                                                            Appfiledir = Libnameinapk;
                                                                            firstloadfilepath = Cookiefileinzip3;
                                                                            Cookiefileinzip = Cookiefilepath4;
                                                                            backupfilepath = str3;
                                                                        } catch (Throwable th19) {
                                                                            zipFile = apkzf;
                                                                            th = th19;
                                                                            Cookiefilepath = Appfiledir2;
                                                                            Appfiledir = Libnameinapk;
                                                                            firstloadfilepath = Cookiefileinzip3;
                                                                            Cookiefileinzip = Cookiefilepath4;
                                                                            backupfilepath = str3;
                                                                        }
                                                                    } catch (Exception e60) {
                                                                        zipFile = apkzf;
                                                                        e = e60;
                                                                        backupfilepath = str4;
                                                                        Cookiefilepath = Appfiledir2;
                                                                        raf2 = raf;
                                                                        file_channel3 = file_channel;
                                                                        file_lock3 = file_lock;
                                                                        Appfiledir = Libnameinapk;
                                                                        firstloadfilepath = Cookiefileinzip3;
                                                                        Cookiefileinzip = Cookiefilepath4;
                                                                    } catch (Throwable th20) {
                                                                        zipFile = apkzf;
                                                                        th = th20;
                                                                        backupfilepath = str4;
                                                                        Cookiefilepath = Appfiledir2;
                                                                        Appfiledir = Libnameinapk;
                                                                        firstloadfilepath = Cookiefileinzip3;
                                                                        Cookiefileinzip = Cookiefilepath4;
                                                                    }
                                                                } catch (Exception e61) {
                                                                    zipFile = apkzf;
                                                                    e = e61;
                                                                    Cookiefilepath = Appfiledir4;
                                                                    backupfilepath = str4;
                                                                    raf2 = raf;
                                                                    file_channel3 = file_channel;
                                                                    file_lock3 = file_lock;
                                                                    Appfiledir = Libnameinapk;
                                                                    firstloadfilepath = Cookiefileinzip3;
                                                                    Cookiefileinzip = Cookiefilepath4;
                                                                } catch (Throwable th21) {
                                                                    zipFile = apkzf;
                                                                    th = th21;
                                                                    Cookiefilepath = Appfiledir4;
                                                                    backupfilepath = str4;
                                                                    Appfiledir = Libnameinapk;
                                                                    firstloadfilepath = Cookiefileinzip3;
                                                                    Cookiefileinzip = Cookiefilepath4;
                                                                }
                                                            } catch (Exception e62) {
                                                                zipFile = apkzf;
                                                                e = e62;
                                                                Cookiefilepath = Appfiledir4;
                                                                firstloadfilepath = Cookiefileinzip5;
                                                                backupfilepath = str4;
                                                                raf2 = raf;
                                                                file_channel3 = file_channel;
                                                                file_lock3 = file_lock;
                                                                Appfiledir = Libnameinapk;
                                                                Cookiefileinzip = Cookiefilepath4;
                                                            } catch (Throwable th22) {
                                                                zipFile = apkzf;
                                                                th = th22;
                                                                Cookiefilepath = Appfiledir4;
                                                                firstloadfilepath = Cookiefileinzip5;
                                                                backupfilepath = str4;
                                                                Appfiledir = Libnameinapk;
                                                                Cookiefileinzip = Cookiefilepath4;
                                                            }
                                                        } catch (Exception e63) {
                                                            zipFile = apkzf;
                                                            e = e63;
                                                            Cookiefilepath = Appfiledir4;
                                                            firstloadfilepath = Cookiefileinzip5;
                                                            backupfilepath = str4;
                                                            raf2 = raf;
                                                            file_channel3 = file_channel;
                                                            file_lock3 = file_lock;
                                                            Appfiledir = Libnameinapk;
                                                            Cookiefileinzip = Cookiefilepath6;
                                                        } catch (Throwable th23) {
                                                            zipFile = apkzf;
                                                            th = th23;
                                                            Cookiefilepath = Appfiledir4;
                                                            firstloadfilepath = Cookiefileinzip5;
                                                            backupfilepath = str4;
                                                            Appfiledir = Libnameinapk;
                                                            Cookiefileinzip = Cookiefilepath6;
                                                        }
                                                    } catch (Exception e64) {
                                                        zipFile = apkzf;
                                                        e = e64;
                                                        Cookiefilepath = Appfiledir4;
                                                        firstloadfilepath = Cookiefileinzip5;
                                                        backupfilepath = str4;
                                                        raf2 = raf;
                                                        file_channel3 = file_channel;
                                                        file_lock3 = file_lock;
                                                        Appfiledir = Libnameinapk;
                                                        Cookiefileinzip = Cookiefilepath6;
                                                    } catch (Throwable th24) {
                                                        zipFile = apkzf;
                                                        th = th24;
                                                        Cookiefilepath = Appfiledir4;
                                                        firstloadfilepath = Cookiefileinzip5;
                                                        backupfilepath = str4;
                                                        Appfiledir = Libnameinapk;
                                                        Cookiefileinzip = Cookiefilepath6;
                                                    }
                                                    e.printStackTrace();
                                                    fileUnzip = zipFile.getEntry(backupfilepath + Appfiledir);
                                                    if (fileUnzip != null) {
                                                        file_channel2 = file_channel3;
                                                        file_lock2 = file_lock3;
                                                        if (!isFileValid(Cookiefilepath + "/" + libname, fileUnzip.getSize())) {
                                                            UnzipFile(zipFile, backupfilepath + Appfiledir, new File(Cookiefilepath + "/" + libname));
                                                        }
                                                    } else {
                                                        file_channel2 = file_channel3;
                                                        file_lock2 = file_lock3;
                                                    }
                                                    fileUnzip2 = zipFile.getEntry(backupfilepath + Appfiledir);
                                                    if (fileUnzip2 != null) {
                                                        if (!isFileValid(Cookiefilepath + "/" + securename6, fileUnzip2.getSize())) {
                                                            UnzipFile(zipFile, backupfilepath + securename6, new File(Cookiefilepath + "/" + securename6));
                                                        }
                                                    }
                                                    fileUnzip3 = zipFile.getEntry(backupfilepath + Appfiledir);
                                                    if (fileUnzip3 != null) {
                                                        if (!isFileValid(Cookiefilepath + "/" + securename7, fileUnzip3.getSize())) {
                                                            UnzipFile(zipFile, backupfilepath + securename7, new File(Cookiefilepath + "/" + securename7));
                                                        }
                                                    }
                                                    fileUnzip4 = zipFile.getEntry(firstloadfilepath);
                                                    if (fileUnzip4 != null) {
                                                        UnzipFile(zipFile, firstloadfilepath, new File(Cookiefileinzip));
                                                    }
                                                    if (file_lock2 != null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    file_lock2.release();
                                                    if (file_channel2 != null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    file_channel2.close();
                                                    if (raf2 != null) {
                                                        return ERROR_FILE_NOT_FOUND;
                                                    }
                                                    raf2.close();
                                                    return ERROR_FILE_NOT_FOUND;
                                                }
                                                int file_count3 = ERROR_FALSE;
                                                while (file_count3 < file_count) {
                                                    try {
                                                        StringBuilder sb28 = new StringBuilder();
                                                        String firstloadfilepath4 = firstloadfilepath2;
                                                        try {
                                                            sb28.append(firstloadfilepath4);
                                                            sb28.append("/");
                                                            sb28.append(CreatenewFileName(securename0, ".", "_" + file_count3));
                                                            int deletedexresult5 = DeleteFile(sb28.toString());
                                                            StringBuilder sb29 = new StringBuilder();
                                                            sb29.append(firstloadfilepath4);
                                                            sb29.append("/");
                                                            sb29.append(CreatenewFileName(securename1, ".", "_" + file_count3));
                                                            int deletejarresult5 = DeleteFile(sb29.toString());
                                                            StringBuilder sb30 = new StringBuilder();
                                                            sb30.append(firstloadfilepath4);
                                                            sb30.append(str2);
                                                            sb30.append(CreatenewFileName(securename0, ".", "_" + file_count3));
                                                            deleteodexresult2 = DeleteFile(sb30.toString());
                                                            StringBuilder sb31 = new StringBuilder();
                                                            sb31.append(firstloadfilepath4);
                                                            sb31.append(str2);
                                                            String backupfilepath6 = backupfilepath3;
                                                            try {
                                                                sb31.append(CreatenewFileName(securename8, ".", "_" + file_count3));
                                                                DeleteFile(sb31.toString());
                                                                StringBuilder sb32 = new StringBuilder();
                                                                sb32.append(firstloadfilepath4);
                                                                sb32.append("/oat/arm/");
                                                                sb32.append(CreatenewFileName(securename11, ".", "_" + file_count3));
                                                                DeleteFile(sb32.toString());
                                                                StringBuilder sb33 = new StringBuilder();
                                                                sb33.append(firstloadfilepath4);
                                                                sb33.append("/oat/arm64/");
                                                                sb33.append(CreatenewFileName(securename11, ".", "_" + file_count3));
                                                                DeleteFile(sb33.toString());
                                                                StringBuilder sb34 = new StringBuilder();
                                                                sb34.append(firstloadfilepath4);
                                                                sb34.append("/oat/arm/");
                                                                sb34.append(CreatenewFileName(securename14, ".", "_" + file_count3));
                                                                DeleteFile(sb34.toString());
                                                                StringBuilder sb35 = new StringBuilder();
                                                                sb35.append(firstloadfilepath4);
                                                                sb35.append("/oat/arm/");
                                                                sb35.append(CreatenewFileName(securename15, ".", "_" + file_count3));
                                                                DeleteFile(sb35.toString());
                                                                StringBuilder sb36 = new StringBuilder();
                                                                sb36.append(firstloadfilepath4);
                                                                sb36.append("/oat/arm64/");
                                                                sb36.append(CreatenewFileName(securename14, ".", "_" + file_count3));
                                                                DeleteFile(sb36.toString());
                                                                StringBuilder sb37 = new StringBuilder();
                                                                sb37.append(firstloadfilepath4);
                                                                sb37.append("/oat/arm64/");
                                                                sb37.append(CreatenewFileName(securename15, ".", "_" + file_count3));
                                                                DeleteFile(sb37.toString());
                                                                if (ERROR_FILE_NOT_FOUND == deletedexresult5 && ERROR_FILE_NOT_FOUND == deletejarresult5 && ERROR_FILE_NOT_FOUND == deleteodexresult2) {
                                                                    break;
                                                                }
                                                                if (ERROR_EXCEPTION == deletedexresult5 || ERROR_EXCEPTION == deletejarresult5 || ERROR_EXCEPTION == deleteodexresult2) {
                                                                    Process.killProcess(Process.myPid());
                                                                    System.exit(ERROR_FALSE);
                                                                }
                                                                file_count3 += ERROR_SUCCESS;
                                                                firstloadfilepath2 = firstloadfilepath4;
                                                                backupfilepath3 = backupfilepath6;
                                                            } catch (Exception e65) {
                                                                zipFile = apkzf;
                                                                e = e65;
                                                                Cookiefilepath = Appfiledir2;
                                                                raf2 = raf;
                                                                file_channel3 = file_channel;
                                                                file_lock3 = file_lock;
                                                                Appfiledir = Libnameinapk;
                                                                firstloadfilepath = Cookiefileinzip3;
                                                                Cookiefileinzip = Cookiefilepath4;
                                                                backupfilepath = str3;
                                                            } catch (Throwable th25) {
                                                                zipFile = apkzf;
                                                                th = th25;
                                                                Cookiefilepath = Appfiledir2;
                                                                Appfiledir = Libnameinapk;
                                                                firstloadfilepath = Cookiefileinzip3;
                                                                Cookiefileinzip = Cookiefilepath4;
                                                                backupfilepath = str3;
                                                            }
                                                        } catch (Exception e66) {
                                                            zipFile = apkzf;
                                                            e = e66;
                                                            Cookiefilepath = Appfiledir2;
                                                            raf2 = raf;
                                                            file_channel3 = file_channel;
                                                            file_lock3 = file_lock;
                                                            Appfiledir = Libnameinapk;
                                                            firstloadfilepath = Cookiefileinzip3;
                                                            Cookiefileinzip = Cookiefilepath4;
                                                            backupfilepath = str3;
                                                        } catch (Throwable th26) {
                                                            zipFile = apkzf;
                                                            th = th26;
                                                            Cookiefilepath = Appfiledir2;
                                                            Appfiledir = Libnameinapk;
                                                            firstloadfilepath = Cookiefileinzip3;
                                                            Cookiefileinzip = Cookiefilepath4;
                                                            backupfilepath = str3;
                                                        }
                                                    } catch (Exception e67) {
                                                        zipFile = apkzf;
                                                        e = e67;
                                                        Cookiefilepath = Appfiledir2;
                                                        raf2 = raf;
                                                        file_channel3 = file_channel;
                                                        file_lock3 = file_lock;
                                                        Appfiledir = Libnameinapk;
                                                        firstloadfilepath = Cookiefileinzip3;
                                                        Cookiefileinzip = Cookiefilepath4;
                                                        backupfilepath = str3;
                                                    } catch (Throwable th27) {
                                                        zipFile = apkzf;
                                                        th = th27;
                                                        Cookiefilepath = Appfiledir2;
                                                        Appfiledir = Libnameinapk;
                                                        firstloadfilepath = Cookiefileinzip3;
                                                        Cookiefileinzip = Cookiefilepath4;
                                                        backupfilepath = str3;
                                                    }
                                                }
                                                StringBuilder sb38 = new StringBuilder();
                                                String str5 = str3;
                                                sb38.append(str5);
                                                String Libnameinapk3 = Libnameinapk;
                                                sb38.append(Libnameinapk3);
                                                ZipEntry fileUnzip13 = apkzf.getEntry(sb38.toString());
                                                if (fileUnzip13 != null) {
                                                    StringBuilder sb39 = new StringBuilder();
                                                    Appfiledir3 = Appfiledir2;
                                                    sb39.append(Appfiledir3);
                                                    sb39.append("/");
                                                    sb39.append(libname);
                                                    if (!isFileValid(sb39.toString(), fileUnzip13.getSize())) {
                                                        UnzipFile(apkzf, str5 + Libnameinapk3, new File(Appfiledir3 + "/" + libname));
                                                    }
                                                } else {
                                                    Appfiledir3 = Appfiledir2;
                                                }
                                                ZipEntry fileUnzip14 = apkzf.getEntry(str5 + Libnameinapk3);
                                                if (fileUnzip14 != null) {
                                                    if (!isFileValid(Appfiledir3 + "/" + securename6, fileUnzip14.getSize())) {
                                                        UnzipFile(apkzf, str5 + securename6, new File(Appfiledir3 + "/" + securename6));
                                                    }
                                                }
                                                ZipEntry fileUnzip15 = apkzf.getEntry(str5 + Libnameinapk3);
                                                if (fileUnzip15 != null) {
                                                    if (!isFileValid(Appfiledir3 + "/" + securename7, fileUnzip15.getSize())) {
                                                        UnzipFile(apkzf, str5 + securename7, new File(Appfiledir3 + "/" + securename7));
                                                    }
                                                }
                                                String Cookiefileinzip6 = Cookiefileinzip3;
                                                ZipEntry fileUnzip16 = apkzf.getEntry(Cookiefileinzip6);
                                                if (fileUnzip16 != null) {
                                                    String Cookiefilepath7 = Cookiefilepath4;
                                                    if (!isFileValid(Cookiefilepath7, fileUnzip16.getSize())) {
                                                        UnzipFile(apkzf, Cookiefileinzip6, new File(Cookiefilepath7));
                                                    }
                                                }
                                                if (file_lock == null) {
                                                    return ERROR_FALSE;
                                                }
                                                try {
                                                    try {
                                                        file_lock.release();
                                                        if (file_channel == null) {
                                                            return ERROR_FALSE;
                                                        }
                                                        try {
                                                            try {
                                                                file_channel.close();
                                                                try {
                                                                    raf.close();
                                                                    return ERROR_FALSE;
                                                                } catch (IOException e68) {
                                                                    e68.printStackTrace();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                }
                                                            } catch (IOException e69) {
                                                                e69.printStackTrace();
                                                                try {
                                                                    raf.close();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                } catch (IOException e70) {
                                                                    e70.printStackTrace();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                }
                                                            }
                                                        } catch (Throwable th28) {
                                                            try {
                                                                raf.close();
                                                                throw th28;
                                                            } catch (IOException e71) {
                                                                e71.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        }
                                                    } catch (IOException e72) {
                                                        e72.printStackTrace();
                                                        if (file_channel == null) {
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                        try {
                                                            try {
                                                                file_channel.close();
                                                                try {
                                                                    raf.close();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                } catch (IOException e73) {
                                                                    e73.printStackTrace();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                }
                                                            } catch (IOException e74) {
                                                                e74.printStackTrace();
                                                                try {
                                                                    raf.close();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                } catch (IOException e75) {
                                                                    e75.printStackTrace();
                                                                    return ERROR_FILE_NOT_FOUND;
                                                                }
                                                            }
                                                        } catch (Throwable th29) {
                                                            try {
                                                                raf.close();
                                                                throw th29;
                                                            } catch (IOException e76) {
                                                                e76.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        }
                                                    }
                                                } catch (Throwable e77) {
                                                    try {
                                                        if (file_channel == null) {
                                                            throw e77;
                                                        }
                                                        try {
                                                            file_channel.close();
                                                            try {
                                                                raf.close();
                                                                throw e77;
                                                            } catch (IOException e78) {
                                                                e78.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        } catch (IOException e79) {
                                                            e79.printStackTrace();
                                                            try {
                                                                raf.close();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            } catch (IOException e80) {
                                                                e80.printStackTrace();
                                                                return ERROR_FILE_NOT_FOUND;
                                                            }
                                                        }
                                                    } catch (Throwable th30) {
                                                        try {
                                                            raf.close();
                                                            throw th30;
                                                        } catch (IOException e81) {
                                                            e81.printStackTrace();
                                                            return ERROR_FILE_NOT_FOUND;
                                                        }
                                                    }
                                                }
                                            } catch (Exception e82) {
                                                zipFile = apkzf;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip5;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk;
                                                Cookiefileinzip = Cookiefilepath6;
                                                e = e82;
                                                raf2 = raf;
                                                file_channel3 = file_channel;
                                                file_lock3 = file_lock;
                                            } catch (Throwable th31) {
                                                zipFile = apkzf;
                                                Cookiefilepath = Appfiledir4;
                                                firstloadfilepath = Cookiefileinzip5;
                                                backupfilepath = "assets/";
                                                Appfiledir = Libnameinapk;
                                                Cookiefileinzip = Cookiefilepath6;
                                                th = th31;
                                            }
                                        } catch (Exception e83) {
                                            zipFile = apkzf;
                                            Cookiefilepath = Appfiledir4;
                                            Cookiefileinzip = Cookiefilepath6;
                                            backupfilepath = "assets/";
                                            Appfiledir = Libnameinapk;
                                            firstloadfilepath = Cookiefileinzip2;
                                            e = e83;
                                            raf2 = raf;
                                            file_channel3 = file_channel;
                                            file_lock3 = file_lock;
                                        } catch (Throwable th32) {
                                            zipFile = apkzf;
                                            Cookiefilepath = Appfiledir4;
                                            Cookiefileinzip = Cookiefilepath6;
                                            backupfilepath = "assets/";
                                            Appfiledir = Libnameinapk;
                                            firstloadfilepath = Cookiefileinzip2;
                                            th = th32;
                                        }
                                    } catch (Exception e84) {
                                        zipFile = apkzf;
                                        Cookiefilepath = Appfiledir4;
                                        backupfilepath = "assets/";
                                        Appfiledir = Libnameinapk;
                                        firstloadfilepath = Cookiefileinzip2;
                                        Cookiefileinzip = Cookiefilepath3;
                                        e = e84;
                                        raf2 = raf;
                                        file_channel3 = file_channel;
                                        file_lock3 = file_lock;
                                    } catch (Throwable th33) {
                                        zipFile = apkzf;
                                        Cookiefilepath = Appfiledir4;
                                        backupfilepath = "assets/";
                                        Appfiledir = Libnameinapk;
                                        firstloadfilepath = Cookiefileinzip2;
                                        Cookiefileinzip = Cookiefilepath3;
                                        th = th33;
                                    }
                                } catch (Exception e85) {
                                    zipFile = apkzf;
                                    Cookiefilepath = Appfiledir4;
                                    firstloadfilepath = Cookiefileinzip4;
                                    backupfilepath = "assets/";
                                    Appfiledir = Libnameinapk2;
                                    Cookiefileinzip = backupfilepath4;
                                    e = e85;
                                } catch (Throwable th34) {
                                    zipFile = apkzf;
                                    file_channel = file_channel3;
                                    file_lock = file_lock3;
                                    raf = raf2;
                                    Cookiefilepath = Appfiledir4;
                                    firstloadfilepath = Cookiefileinzip4;
                                    backupfilepath = "assets/";
                                    Appfiledir = Libnameinapk2;
                                    Cookiefileinzip = backupfilepath4;
                                    th = th34;
                                }
                            } catch (Exception e86) {
                                firstloadfilepath = Cookiefileinzip4;
                                backupfilepath = "assets/";
                                zipFile = apkzf;
                                Cookiefileinzip = backupfilepath4;
                                Cookiefilepath = Appfiledir4;
                                Appfiledir = Libnameinapk2;
                                e = e86;
                            } catch (Throwable th35) {
                                file_channel = file_channel3;
                                file_lock = file_lock3;
                                raf = raf2;
                                firstloadfilepath = Cookiefileinzip4;
                                backupfilepath = "assets/";
                                zipFile = apkzf;
                                Cookiefileinzip = backupfilepath4;
                                Cookiefilepath = Appfiledir4;
                                Appfiledir = Libnameinapk2;
                                th = th35;
                            }
                        } catch (Exception e87) {
                            firstloadfilepath = Cookiefileinzip4;
                            backupfilepath = "assets/";
                            zipFile = apkzf;
                            Cookiefileinzip = backupfilepath4;
                            Cookiefilepath = Appfiledir4;
                            Appfiledir = Libnameinapk2;
                            e = e87;
                        } catch (Throwable th36) {
                            file_channel = file_channel3;
                            file_lock = file_lock3;
                            raf = raf2;
                            firstloadfilepath = Cookiefileinzip4;
                            backupfilepath = "assets/";
                            zipFile = apkzf;
                            Cookiefileinzip = backupfilepath4;
                            Cookiefilepath = Appfiledir4;
                            Appfiledir = Libnameinapk2;
                            th = th36;
                        }
                    } catch (Exception e88) {
                        firstloadfilepath = Cookiefileinzip4;
                        backupfilepath = "assets/";
                        zipFile = apkzf;
                        Cookiefileinzip = backupfilepath4;
                        Cookiefilepath = Appfiledir4;
                        Appfiledir = Libnameinapk2;
                        e = e88;
                    } catch (Throwable th37) {
                        file_channel = file_channel3;
                        raf = raf2;
                        firstloadfilepath = Cookiefileinzip4;
                        backupfilepath = "assets/";
                        zipFile = apkzf;
                        Cookiefileinzip = backupfilepath4;
                        Cookiefilepath = Appfiledir4;
                        Appfiledir = Libnameinapk2;
                        th = th37;
                        file_lock = null;
                    }
                } catch (Exception e89) {
                    firstloadfilepath = Cookiefileinzip4;
                    backupfilepath = "assets/";
                    zipFile = apkzf;
                    Cookiefileinzip = backupfilepath4;
                    Cookiefilepath = Appfiledir4;
                    Appfiledir = Libnameinapk2;
                    e = e89;
                } catch (Throwable th38) {
                    raf = raf2;
                    firstloadfilepath = Cookiefileinzip4;
                    backupfilepath = "assets/";
                    zipFile = apkzf;
                    Cookiefileinzip = backupfilepath4;
                    Cookiefilepath = Appfiledir4;
                    Appfiledir = Libnameinapk2;
                    th = th38;
                    file_channel = null;
                    file_lock = null;
                }
            } catch (Exception e90) {
                firstloadfilepath = Cookiefileinzip4;
                backupfilepath = "assets/";
                zipFile = apkzf;
                Cookiefileinzip = backupfilepath4;
                Cookiefilepath = Appfiledir4;
                Appfiledir = Libnameinapk2;
                e = e90;
            } catch (Throwable th39) {
                firstloadfilepath = Cookiefileinzip4;
                backupfilepath = "assets/";
                zipFile = apkzf;
                Cookiefileinzip = backupfilepath4;
                Cookiefilepath = Appfiledir4;
                Appfiledir = Libnameinapk2;
                th = th39;
                file_channel = null;
                file_lock = null;
                raf = null;
            }
        } catch (Exception e91) {
            firstloadfilepath = Cookiefileinzip4;
            backupfilepath = "assets/";
            zipFile = apkzf;
            Cookiefileinzip = backupfilepath4;
            Cookiefilepath = Appfiledir4;
            Appfiledir = Libnameinapk2;
            e = e91;
        } catch (Throwable th40) {
            firstloadfilepath = Cookiefileinzip4;
            backupfilepath = "assets/";
            zipFile = apkzf;
            Cookiefileinzip = backupfilepath4;
            Cookiefilepath = Appfiledir4;
            Appfiledir = Libnameinapk2;
            th = th40;
            file_channel = null;
            file_lock = null;
            raf = null;
        }
    }

    private static boolean isFileValid(String path, long length) {
        File tmpfile = new File(path);
        if (tmpfile.exists() && tmpfile.length() == length) {
            return true;
        }
        return false;
    }

    public static long getCRC32(File fileUri) {
        CRC32 crc32 = new CRC32();
        long crc = 0;
        try {
            try {
                BufferedInputStream bufbr = new BufferedInputStream(new FileInputStream(fileUri));
                CheckedInputStream checkedinputstream = new CheckedInputStream(bufbr, crc32);
                byte[] buf = new byte[65536];
                while (checkedinputstream.read(buf) >= 0) {
                }
                crc = checkedinputstream.getChecksum().getValue();
                checkedinputstream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (FileNotFoundException e2) {
            e2.printStackTrace();
        }
        return crc;
    }

    public static String CreatenewFileName(String Oldfilename, String SplitString, String InsertString) {
        int index = Oldfilename.lastIndexOf(SplitString);
        if (index >= 0) {
            return Oldfilename.substring(ERROR_FALSE, index) + InsertString + Oldfilename.substring(index, Oldfilename.length());
        }
        return null;
    }

    public static boolean SafeUnzipFile(ZipFile zf, String filepathinzip, File fileinfiledir) {
        return SafeUnzipFile(zf, filepathinzip, fileinfiledir, 0L);
    }

    public static boolean SafeUnzipFile(ZipFile zf, String filepathinzip, File fileinfiledir, long crc) throws IOException {
        BufferedOutputStream Output_fos = null;
        BufferedInputStream bufbr = null;
        try {
            try {
                ZipEntry ze = zf.getEntry(filepathinzip);
                if (ze == null) {
                    if (ERROR_FALSE != 0) {
                        try {
                            try {
                                Output_fos.close();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                        return false;
                                    }
                                }
                            } catch (IOException e2) {
                                e2.printStackTrace();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e3) {
                                        e3.printStackTrace();
                                        return false;
                                    }
                                }
                                return false;
                            }
                        } catch (Throwable e4) {
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e5) {
                                    e5.printStackTrace();
                                    return false;
                                }
                            }
                            throw e4;
                        }
                    }
                    return false;
                }
                if (crc != 0 && ze.getCrc() == crc) {
                    if (ERROR_FALSE != 0) {
                        try {
                            try {
                                Output_fos.close();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e6) {
                                        e6.printStackTrace();
                                        return false;
                                    }
                                }
                            } catch (IOException e7) {
                                e7.printStackTrace();
                                if (ERROR_FALSE != 0) {
                                    try {
                                        bufbr.close();
                                    } catch (IOException e8) {
                                        e8.printStackTrace();
                                        return false;
                                    }
                                }
                                return false;
                            }
                        } catch (Throwable e9) {
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e10) {
                                    e10.printStackTrace();
                                    return false;
                                }
                            }
                            throw e9;
                        }
                    }
                    return true;
                }
                byte[] buf = UnzipFile(zf, ze);
                if (ERROR_SUCCESS != 0) {
                    Output_fos = new BufferedOutputStream(new FileOutputStream(fileinfiledir));
                    Output_fos.write(buf, ERROR_FALSE, buf.length);
                }
                try {
                    if (Output_fos != null) {
                        try {
                            Output_fos.close();
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e11) {
                                    e11.printStackTrace();
                                    return false;
                                }
                            }
                        } catch (IOException e12) {
                            e12.printStackTrace();
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e13) {
                                    e13.printStackTrace();
                                    return false;
                                }
                            }
                            return false;
                        }
                    }
                    return true;
                } catch (Throwable e14) {
                    if (ERROR_FALSE != 0) {
                        try {
                            bufbr.close();
                        } catch (IOException e15) {
                            e15.printStackTrace();
                            return false;
                        }
                    }
                    throw e14;
                }
            } catch (Throwable th) {
                if (Output_fos != null) {
                    try {
                        try {
                            Output_fos.close();
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e16) {
                                    e16.printStackTrace();
                                    return false;
                                }
                            }
                        } catch (IOException e17) {
                            e17.printStackTrace();
                            if (ERROR_FALSE != 0) {
                                try {
                                    bufbr.close();
                                } catch (IOException e18) {
                                    e18.printStackTrace();
                                    return false;
                                }
                            }
                            return false;
                        }
                    } catch (Throwable e19) {
                        if (ERROR_FALSE != 0) {
                            try {
                                bufbr.close();
                            } catch (IOException e20) {
                                e20.printStackTrace();
                                return false;
                            }
                        }
                        throw e19;
                    }
                }
                throw th;
            }
        } catch (Exception e21) {
            e21.printStackTrace();
            if (Output_fos != null) {
                try {
                    try {
                        Output_fos.close();
                        if (ERROR_FALSE != 0) {
                            try {
                                bufbr.close();
                            } catch (IOException e22) {
                                e22.printStackTrace();
                                return false;
                            }
                        }
                    } catch (IOException e23) {
                        e23.printStackTrace();
                        if (ERROR_FALSE != 0) {
                            try {
                                bufbr.close();
                            } catch (IOException e24) {
                                e24.printStackTrace();
                                return false;
                            }
                        }
                        return false;
                    }
                } catch (Throwable e25) {
                    if (ERROR_FALSE != 0) {
                        try {
                            bufbr.close();
                        } catch (IOException e26) {
                            e26.printStackTrace();
                            return false;
                        }
                    }
                    throw e25;
                }
            }
            return false;
        }
    }

    public static byte[] UnzipFile(ZipFile zf, ZipEntry ze) throws IOException {
        byte[] buf = new byte[(int) ze.getSize()];
        BufferedInputStream bufbr = new BufferedInputStream(zf.getInputStream(ze));
        int totallen = ERROR_FALSE;
        do {
            int readlen = bufbr.read(buf, totallen, ((int) ze.getSize()) - totallen);
            if (readlen < 0) {
                break;
            }
            totallen += readlen;
        } while (totallen != ze.getSize());
        if (totallen != ((int) ze.getSize())) {
            throw new IOException("incorrect zip file size");
        }
        return buf;
    }

    private static long getFileCRC32(File file) {
        long result = -1;
        byte[] filebuf = new byte[(int) file.length()];
        BufferedInputStream filebr = null;
        CRC32 crc32 = new CRC32();
        try {
            try {
                try {
                    filebr = new BufferedInputStream(new FileInputStream(file));
                    int totallen = ERROR_FALSE;
                    while (true) {
                        int readlen = filebr.read(filebuf);
                        if (readlen < 0) {
                            break;
                        }
                        crc32.update(filebuf);
                        totallen += readlen;
                    }
                    result = crc32.getValue();
                    filebr.close();
                } catch (Throwable th) {
                    if (filebr != null) {
                        try {
                            filebr.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    throw th;
                }
            } catch (FileNotFoundException e1) {
                e1.printStackTrace();
                if (filebr != null) {
                    filebr.close();
                }
                return result;
            } catch (IOException e2) {
                e2.printStackTrace();
                if (filebr != null) {
                    filebr.close();
                }
                return result;
            }
        } catch (IOException e3) {
            e3.printStackTrace();
        }
        return result;
    }

    private static boolean checkCopiedFileCrc(ZipFile zf, String filepathinzip, File file) {
        long crc = getFileCRC32(file);
        if (crc == -1) {
            return false;
        }
        try {
            ZipEntry ze = zf.getEntry(filepathinzip);
            if (ze == null || crc == 0 || ze.getCrc() != crc) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
