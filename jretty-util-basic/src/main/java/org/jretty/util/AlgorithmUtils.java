/*
 * Copyright (C) 2013-2015 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * Create by ZollTy on 2013-10-27 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * A Powerful Algorithmic utils.
 *
 * @author zollty
 * @since 2013-10-27
 */
public class AlgorithmUtils {
    /**
     * MessageDigest Algorithm: MD5
     */
    public static final String MD5 = "MD5";
    /**
     * MessageDigest Algorithm: SHA1
     */
    public static final String SHA1 = "SHA1";

    /**
     * Use the algorithm to encode a string (to hex string)
     *
     * @param str String to encode
     * @return Encoded String (use hex)
     */
    public static String crypt(String str, String algorithm) {
        if (StringUtils.isNullOrEmpty(str)) {
            throw new IllegalArgumentException("String to encrypt cannot be null or zero length");
        }
        try {
            MessageDigest msgdig = MessageDigest.getInstance(algorithm);
            msgdig.update(str.getBytes("UTF-8"));
            byte[] hash = msgdig.digest();

            return toHexStr(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new BasicRuntimeException(e.toString());
        } catch (UnsupportedEncodingException e) {
            throw new BasicRuntimeException(e.toString());
        }
    }

    /**
     * Use MD5 algorithm to encode a string (to hex string)
     *
     * @param str String to encode
     * @return Encoded String (use hex)
     */
    public static String md5Crypt(String str) {
        return crypt(str, MD5);
    }

    /**
     * Use SHA1 algorithm to encode a string (to hex string)
     *
     * @param str String to encode
     * @return Encoded String (use hex)
     */
    public static String sha1Crypt(String str) {
        return crypt(str, SHA1);
    }

    public static String toHexStr(byte[] data) {
        if (data == null) {
            return null;
        }
        if (data.length == 0) {
            return Const.STRING_LEN0;
        }
        StringBuilder hexString = new StringBuilder(33);
        String stmp;
        for (int i = 0; i < data.length; i++) {
            stmp = Integer.toHexString(0xFF & data[i]);
            if (stmp.length() == 1) {
                hexString.append('0').append(stmp);
            } else {
                hexString.append(stmp);
            }
        }
        return hexString.toString();
    }

    /**
     * Compute the MD5 digest of a file and return it as a 32-char hex string.
     * <p>The file is read in 8KB chunks, so very large files are safe to digest.
     *
     * @param file the file to digest
     * @return hex string of the MD5 digest
     * @throws IllegalArgumentException if the file is null
     * @throws NestedRuntimeException if an I/O error occurs
     */
    public static String getFileMD5(java.io.File file) {
        Assert.notNull(file, "file must not be null");
        FileInputStream in = null;
        try {
            MessageDigest md5 = MessageDigest.getInstance(MD5);
            in = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) != -1) {
                md5.update(buffer, 0, length);
            }
            return toHexStr(md5.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new BasicRuntimeException(e);
        } catch (IOException e) {
            throw new NestedRuntimeException(e);
        } finally {
            IOUtils.closeIO(in);
        }
    }

    /**
     * Compute the MD5 digest of a file (by path) and return it as a 32-char hex string.
     *
     * @param filePath the file path
     * @return hex string of the MD5 digest
     * @throws IllegalArgumentException if the filePath is null or empty
     */
    public static String getFileMD5(String filePath) {
        if (StringUtils.isNullOrEmpty(filePath)) {
            throw new IllegalArgumentException("filePath must not be null or empty");
        }
        return getFileMD5(new java.io.File(filePath));
    }

    private static final String[] CHARS = new String[]{"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l",
            "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "0", "1", "2", "3", "4", "5", "6",
            "7", "8", "9", "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R",
            "S", "T", "U", "V", "W", "X", "Y", "Z"};

    /**
     * Short URL Algorithm,
     * e.g. <a href="http://url.cn/WgGTqt">URL</a>,
     * short string "WgGTqt" can use this method to generate.
     */
    public static String shortMsg(String msg) {
        // MD5 加密
        String hex = AlgorithmUtils.md5Crypt(msg);

        // 把加密字符按照 8 位一组 16 进制与 0x3FFFFFFF 进行位与运算
        String tempStr = hex.substring(0, 8);
        // 这里需要使用 long 型来转换，因为 Inteper .parseInt() 只能处理 31 位 , 首位为符号位 , 如果不用
        // long ，则会越界
        // 与0x3FFFFFFF位与运算的目的是获得
        long lHexLong = 0x3FFFFFFF & Long.parseLong(tempStr, 16);
        StringBuilder sbu = new StringBuilder(7);
        for (int j = 0; j < 6; j++) {
            // 把得到的值与 0x0000003D (61)进行位与运算，取得字符数组 chars 索引
            long index = 0x0000003D & lHexLong;
            // 把取得的字符相加
            sbu.append(CHARS[(int) index]);
            // 每次循环按位右移 5 位
            lHexLong = lHexLong >> 5;
        }
        // 把字符串存入对应索引的输出数组
        return sbu.toString();
    }

}
