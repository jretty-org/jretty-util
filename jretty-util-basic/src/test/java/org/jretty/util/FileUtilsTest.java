/* 
 * Copyright (C) 2014-2019 the original author or authors.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * Create by ZollTy on 2014-2-15 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.junit.Assert;
import org.junit.Test;

import org.jretty.tesper.LoopExecute;
import org.jretty.tesper.TestTools;

/**
 * @author zollty
 * @since 2014-2-15
 */
public class FileUtilsTest {
    
    static long count=0;
    
    static void findFileTest() throws IOException {
        final String dir = "D:\\1sync\\article\\_posts";
        final String target = "2017-10-27-vpn-ping-problem.html";
        System.out.println(FileUtils.findFile(new File(dir), target));
    }
    
    static void cloneFileTest() throws IOException {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\a";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\a";
        System.out.println(new File(template).isFile());
        FileUtils.cloneFile(new File(template), new File(target));
    }
    
    static void copyFolderTest() throws IOException {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\pom.xml";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\pom.xml";
        FileUtils.copyFolder(template, target);
    }
    
    public static void main(String[] args) throws Exception {
        // testGetFileLength();
        
        
        getTextContentTest();
        
        
    }
    
    static void testPerf() throws Exception {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\pom.xml";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\aaa";
        
        TestTools.loopExecute(new LoopExecute() {
            
            @Override
            public int getLoopTimes() {
                return 100;
            }
            
            @Override
            public void execute() throws Exception {
                // 164.06 ms/n
                FileUtils.copyFolder(template, target);
            }
        });
    }
    
    static void testGetFileLength() throws Exception {
        final String srcUrl = "D:\\WindowsImageBackup\\LAPTOP-RI69UHU9\\Backup 2017-12-12 071326\\c4218075-9b41-4e42-bd4a-781f4cd2b1bb.vhdx";
        
        TestTools.loopExecute(new LoopExecute() {
            
            @Override
            public int getLoopTimes() {
                
                return 10000;
            }
            
            @Override
            public void execute() throws Exception {
                File src = new File(srcUrl);
                count = 100l + src.length(); // 19 GB
            }
        });
        
        System.out.println(count/1024/1024/1024);
    }

    static void getTextContentTest() throws IOException {
        final String path = "D:\\test1\\aa.txt";
        System.out.println(FileUtils.loopFiles(new File(path)));
        System.out.println("---------------");
        System.out.println(FileUtils.getTextContent(new FileInputStream(path), null));
        System.out.println("---------------");
    }

    @Test
    public void testDeleteAllListFilesNull() throws IOException {
        // 模拟listFiles()返回null（目录不可读）时不抛NPE，返回false
        java.io.File tmpDir = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-del-test-" + System.nanoTime());
        tmpDir.mkdirs();
        new java.io.File(tmpDir, "a.txt").createNewFile();
        java.io.File stub = new java.io.File(tmpDir.getAbsolutePath()) {
            @Override
            public File[] listFiles() {
                return null;
            }
        };
        try {
            Assert.assertFalse(FileUtils.deleteAll(stub));
        } finally {
            tmpDir.listFiles();
            for (File f : tmpDir.listFiles()) {
                f.delete();
            }
            tmpDir.delete();
        }
    }

    @Test
    public void testDeleteAllNormal() throws IOException {
        java.io.File tmpDir = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-del-test-" + System.nanoTime());
        java.io.File sub = new java.io.File(tmpDir, "sub");
        sub.mkdirs();
        new java.io.File(sub, "a.txt").createNewFile();
        new java.io.File(tmpDir, "b.txt").createNewFile();
        Assert.assertTrue(FileUtils.deleteAll(tmpDir));
        Assert.assertFalse(tmpDir.exists());
    }

    @Test
    public void testSizeOfAndDisplaySize() throws IOException {
        // 单文件
        java.io.File f = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-size-test-" + System.nanoTime() + ".txt");
        FileOutputStream fos = new FileOutputStream(f);
        try {
            fos.write(new byte[2048]);
        } finally {
            fos.close();
        }
        try {
            Assert.assertEquals(2048L, FileUtils.sizeOf(f));
            Assert.assertEquals(java.math.BigInteger.valueOf(2048L), FileUtils.sizeOfAsBigInteger(f));
            Assert.assertFalse(FileUtils.isSymlink(f));
            Assert.assertEquals("2 KB", FileUtils.byteCountToDisplaySize(2048L));
            Assert.assertEquals("0 bytes", FileUtils.byteCountToDisplaySize(0L));
            Assert.assertEquals("1 TB", FileUtils.byteCountToDisplaySize(FileUtils.ONE_TB));
        } finally {
            f.delete();
        }

        // 目录递归 + 符号链接跳过
        java.io.File dir = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-size-dir-" + System.nanoTime());
        dir.mkdirs();
        java.io.File sub = new java.io.File(dir, "sub");
        sub.mkdirs();
        java.io.File a = new java.io.File(dir, "a.txt");
        FileOutputStream fosA = new FileOutputStream(a);
        try {
            fosA.write(new byte[100]);
        } finally {
            fosA.close();
        }
        java.io.File b = new java.io.File(sub, "b.txt");
        FileOutputStream fosB = new FileOutputStream(b);
        try {
            fosB.write(new byte[300]);
        } finally {
            fosB.close();
        }
        java.io.File link = null;
        try {
            try {
                link = java.nio.file.Files.createSymbolicLink(
                        new java.io.File(dir, "link-to-a.txt").toPath(), a.toPath()).toFile();
            } catch (Exception e) {
                // 文件系统不支持符号链接时跳过该断言
            }
            Assert.assertEquals(400L, FileUtils.sizeOf(dir));
            Assert.assertEquals(java.math.BigInteger.valueOf(400L), FileUtils.sizeOfAsBigInteger(dir));
            if (link != null) {
                Assert.assertTrue(FileUtils.isSymlink(link));
            }
        } finally {
            FileUtils.deleteAll(dir);
        }

        // 参数校验
        try {
            FileUtils.sizeOf(null);
            Assert.fail("null file should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
